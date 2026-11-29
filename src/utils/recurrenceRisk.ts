import { PacienteRecord } from '../types/clinical';
import { calcularTamanoT } from './calculatedColumns';

export type CategoriaRiesgo =
  | 'Muy alto'
  | 'Alto'
  | 'Intermedio'
  | 'Bajo'
  | 'Datos insuficientes';

export interface FactorHr {
  nombre: string;
  detalle: string;
  hr: number;
}

export interface ResultadoRiesgo {
  pacienteId: number;
  nombreCompleto: string;
  categoria: CategoriaRiesgo;
  riesgoPorcentaje: number | null;
  riesgoBase10Anios: number | null;
  npi: number | null;
  grupoNpi: string | null;
  tamanoUsadoCm: number | null;
  tamanoDesdeUltrasonido: boolean;
  estadioGanglionar: number | null;
  gradoHistologicoUsado: number | null;
  gradoFueDerivado: boolean;
  subtipoUsado: string | null;
  subtipoFueDerivado: boolean;
  factoresHr: FactorHr[];
  multiplicadorSinTope: number;
  multiplicadorAplicado: number;
  advertencias: string[];
  datosFaltantes: string[];
  descargo: string;
}

export const DESCARGO_CLINICO =
  'Estimación de apoyo e investigación; no sustituye el juicio clínico.';

const ANCLAS_BASE: Array<{ npi: number; riesgo: number }> = [
  { npi: 2.2, riesgo: 0.04 },
  { npi: 2.9, riesgo: 0.07 },
  { npi: 3.9, riesgo: 0.19 },
  { npi: 4.9, riesgo: 0.26 },
  { npi: 5.9, riesgo: 0.5 },
  { npi: 6.65, riesgo: 0.62 },
];

function interpolarRiesgoBase(npi: number): number {
  if (npi <= ANCLAS_BASE[0].npi) return ANCLAS_BASE[0].riesgo;
  const ultimo = ANCLAS_BASE[ANCLAS_BASE.length - 1];
  if (npi >= ultimo.npi) return ultimo.riesgo;

  for (let i = 0; i < ANCLAS_BASE.length - 1; i++) {
    const a = ANCLAS_BASE[i];
    const b = ANCLAS_BASE[i + 1];
    if (npi >= a.npi && npi <= b.npi) {
      const t = (npi - a.npi) / (b.npi - a.npi);
      return a.riesgo + t * (b.riesgo - a.riesgo);
    }
  }
  return ultimo.riesgo;
}

function clasificarGrupoNpi(npi: number): string {
  if (npi <= 2.4) return 'Excelente';
  if (npi <= 3.4) return 'Bueno';
  if (npi <= 4.4) return 'Moderado I';
  if (npi <= 5.4) return 'Moderado II';
  if (npi <= 6.4) return 'Malo';
  return 'Muy malo';
}

function resolverEstadioGanglionar(p: PacienteRecord): number | null {
  if (p.total_ganglios_infiltrados !== null && p.total_ganglios_infiltrados !== undefined) {
    if (p.total_ganglios_infiltrados <= 0) return 1;
    if (p.total_ganglios_infiltrados <= 3) return 2;
    return 3;
  }
  if (p.bgc_n_positivos !== null && p.bgc_n_positivos !== undefined) {
    return p.bgc_n_positivos < 1 ? 1 : 2;
  }
  if (p.infiltracion_ganglionar_axilar === 'No') return 1;
  if (p.infiltracion_ganglionar_axilar === 'Sí') return 2;
  return null;
}

function resolverGradoHistologico(p: PacienteRecord): { grado: number | null; derivado: boolean } {
  if (p.grado_histologico === 'I') return { grado: 1, derivado: false };
  if (p.grado_histologico === 'II') return { grado: 2, derivado: false };
  if (p.grado_histologico === 'III') return { grado: 3, derivado: false };

  const gMap: Record<string, number> = { Alta: 1, Intermedia: 2, Baja: 3 };
  const pMap: Record<string, number> = { Leve: 1, Moderado: 2, Marcado: 3 };
  const mMap: Record<string, number> = { '1': 1, '2': 2, '3': 3 };

  const g = gMap[p.diferenciacion_glandular];
  const pleo = pMap[p.pleomorfismo];
  const mit = mMap[p.indice_mitotico];

  if (g && pleo && mit) {
    const suma = g + pleo + mit;
    return { grado: suma <= 5 ? 1 : suma <= 7 ? 2 : 3, derivado: true };
  }
  return { grado: null, derivado: false };
}

function resolverSubtipo(p: PacienteRecord): { subtipo: string | null; derivado: boolean } {
  if (p.subtipo_molecular && p.subtipo_molecular !== 'No determinado') {
    return { subtipo: p.subtipo_molecular, derivado: false };
  }

  const her2Pos = p.her2_score === '3+' || p.her2_fish === 'Positivo';
  const her2Neg = p.her2_score === '0' || p.her2_score === '1+' || p.her2_fish === 'Negativo';
  if (!her2Pos && !her2Neg) return { subtipo: null, derivado: false };

  if (p.re === null && p.rp === null) return { subtipo: null, derivado: false };
  const rhPos = (p.re !== null && p.re >= 1) || (p.rp !== null && p.rp >= 1);

  if (her2Pos) {
    return { subtipo: rhPos ? 'Luminal B HER2+' : 'HER2 enriquecido', derivado: true };
  }
  if (!rhPos) {
    return { subtipo: 'Triple negativo', derivado: true };
  }
  if (p.ki67 === null) return { subtipo: null, derivado: false };
  return { subtipo: p.ki67 >= 14 ? 'Luminal B HER2-' : 'Luminal A', derivado: true };
}

export function calcularRiesgoRecidiva(p: PacienteRecord): ResultadoRiesgo {
  const advertencias: string[] = [];
  const datosFaltantes: string[] = [];
  const nombreCompleto = `${p.nombre} ${p.apellidos}`.trim() || `Paciente #${p.id}`;

  const tamanoT = p.tamano_t ?? calcularTamanoT(p.us_diametro_corto_mm, p.us_diametro_largo_mm);
  let tamanoCm: number | null = null;
  let tamanoDesdeUltrasonido = false;

  if (p.pt_tamano_mm !== null && p.pt_tamano_mm > 0) {
    tamanoCm = p.pt_tamano_mm / 10;
  } else if (tamanoT !== null && tamanoT > 0) {
    tamanoCm = tamanoT;
    tamanoDesdeUltrasonido = true;
    advertencias.push('Tamaño tomado del ultrasonido; el NPI usa el tamaño patológico.');
  } else {
    datosFaltantes.push('Tamaño tumoral (pt_tamano_mm o diámetros de ultrasonido)');
  }

  const estadioGanglionar = resolverEstadioGanglionar(p);
  if (estadioGanglionar === null) {
    datosFaltantes.push(
      'Estado ganglionar (total_ganglios_infiltrados, bgc_n_positivos o infiltración axilar)'
    );
  }

  const { grado, derivado: gradoFueDerivado } = resolverGradoHistologico(p);
  if (grado === null) {
    datosFaltantes.push(
      'Grado histológico (grado_histologico o diferenciación + pleomorfismo + índice mitótico)'
    );
  }

  if (p.neoadyuvancia === 'Sí') {
    advertencias.push(
      'Paciente con neoadyuvancia; el NPI fue validado originalmente en cirugía primaria.'
    );
  }

  const { subtipo: subtipoUsado, derivado: subtipoFueDerivado } = resolverSubtipo(p);
  const esHer2Pos =
    p.her2_score === '3+' ||
    p.her2_fish === 'Positivo' ||
    subtipoUsado === 'Luminal B HER2+' ||
    subtipoUsado === 'HER2 enriquecido';

  if (esHer2Pos) {
    advertencias.push(
      'Tumor HER2+; la estimación no incorpora el beneficio específico de trastuzumab/terapia anti-HER2.'
    );
  }
  if (!subtipoUsado) {
    advertencias.push('Subtipo molecular no determinable; no se aplicó ajuste por subtipo.');
  }

  if (tamanoCm === null || estadioGanglionar === null || grado === null) {
    return {
      pacienteId: p.id,
      nombreCompleto,
      categoria: 'Datos insuficientes',
      riesgoPorcentaje: null,
      riesgoBase10Anios: null,
      npi: null,
      grupoNpi: null,
      tamanoUsadoCm: tamanoCm,
      tamanoDesdeUltrasonido,
      estadioGanglionar,
      gradoHistologicoUsado: grado,
      gradoFueDerivado,
      subtipoUsado,
      subtipoFueDerivado,
      factoresHr: [],
      multiplicadorSinTope: 1,
      multiplicadorAplicado: 1,
      advertencias,
      datosFaltantes,
      descargo: DESCARGO_CLINICO,
    };
  }

  const npi = 0.2 * tamanoCm + estadioGanglionar + grado;
  const grupoNpi = clasificarGrupoNpi(npi);
  const riesgoBase = interpolarRiesgoBase(npi);

  const factoresHr: FactorHr[] = [];
  const hrSubtipo: Record<string, number> = {
    'Luminal A': 1.0,
    'Luminal B HER2-': 1.3,
    'Luminal B HER2+': 1.4,
    'HER2 enriquecido': 1.4,
    'Triple negativo': 1.3,
  };
  if (subtipoUsado && hrSubtipo[subtipoUsado]) {
    factoresHr.push({
      nombre: 'Subtipo molecular',
      detalle: subtipoUsado,
      hr: hrSubtipo[subtipoUsado],
    });
  }
  if (p.ki67 !== null && p.ki67 > 30) {
    factoresHr.push({
      nombre: 'Índice Ki-67',
      detalle: `${p.ki67}% (> 30%)`,
      hr: 1.2,
    });
  }
  if (p.permeacion_linfatica === 'Sí' || p.permeacion_vascular === 'Sí') {
    factoresHr.push({
      nombre: 'Invasión linfovascular',
      detalle: 'Permeación linfática/vascular: Sí',
      hr: 1.35,
    });
  }
  if (p.extension_extracapsular === 'Sí') {
    factoresHr.push({
      nombre: 'Extensión extracapsular',
      detalle: 'Sí',
      hr: 1.3,
    });
  }
  if (p.margenes === 'Comprometidos') {
    factoresHr.push({ nombre: 'Márgenes quirúrgicos', detalle: 'Comprometidos', hr: 1.5 });
  } else if (p.margenes === 'Cercanos') {
    factoresHr.push({ nombre: 'Márgenes quirúrgicos', detalle: 'Cercanos', hr: 1.2 });
  }
  if (p.edad !== null) {
    if (p.edad < 35) {
      factoresHr.push({ nombre: 'Edad joven', detalle: `${p.edad} años (< 35)`, hr: 1.5 });
    } else if (p.edad <= 39) {
      factoresHr.push({ nombre: 'Edad joven', detalle: `${p.edad} años (35–39)`, hr: 1.25 });
    }
  }

  const multiplicadorSinTope = factoresHr.reduce((acc, f) => acc * f.hr, 1.0);
  const multiplicadorAplicado = Math.min(multiplicadorSinTope, 3.0);
  if (multiplicadorSinTope > 3.0) {
    advertencias.push(
      `El multiplicador combinado (${multiplicadorSinTope.toFixed(2)}x) se limitó al tope máximo de 3,0.`
    );
  }

  const h0 = -Math.log(1 - riesgoBase);
  const riesgoFinal = Math.min(1 - Math.exp(-h0 * multiplicadorAplicado), 0.95);
  const riesgoPorcentaje = riesgoFinal * 100;

  let categoria: CategoriaRiesgo;
  if (riesgoPorcentaje < 10) categoria = 'Bajo';
  else if (riesgoPorcentaje < 25) categoria = 'Intermedio';
  else if (riesgoPorcentaje < 40) categoria = 'Alto';
  else categoria = 'Muy alto';

  return {
    pacienteId: p.id,
    nombreCompleto,
    categoria,
    riesgoPorcentaje,
    riesgoBase10Anios: riesgoBase * 100,
    npi,
    grupoNpi,
    tamanoUsadoCm: tamanoCm,
    tamanoDesdeUltrasonido,
    estadioGanglionar,
    gradoHistologicoUsado: grado,
    gradoFueDerivado,
    subtipoUsado,
    subtipoFueDerivado,
    factoresHr,
    multiplicadorSinTope,
    multiplicadorAplicado,
    advertencias,
    datosFaltantes: [],
    descargo: DESCARGO_CLINICO,
  };
}
