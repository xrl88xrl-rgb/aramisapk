export type UserRole = 'Administrador' | 'Usuario';

export interface AppUser {
  id: number;
  usuario: string;
  nombre: string;
  rol: UserRole;
  passwordHashOrPlain?: string; // Solo para validación simulada en demo local
  creado: string;
}

export const CATALOGOS = {
  roles: ['Administrador', 'Usuario'] as const,
  menopausia: ['Premenopáusica', 'Posmenopáusica', 'No determinada'] as const,
  siNoNoEvaluado: ['Sí', 'No', 'No evaluado'] as const,
  siNoNoRealizado: ['Sí', 'No', 'No realizado'] as const,
  siNo: ['Sí', 'No'] as const,
  mamaAfectada: ['Derecha', 'Izquierda', 'Bilateral'] as const,
  cuadranteAfectado: [
    'Superior externo',
    'Superior interno',
    'Inferior externo',
    'Inferior interno',
    'Retroareolar',
    'Central',
    'Multicéntrico',
  ] as const,
  multifocalidad: ['Unifocal', 'Multifocal', 'Multicéntrico'] as const,
  estadoGanglionarClinico: ['cN0', 'cN1', 'cN2', 'cN3'] as const,
  invasionLocalClinica: ['Ninguna', 'Piel', 'Pezón', 'Pared torácica', 'Varias'] as const,
  usAxilar: ['Normal', 'Patológico', 'No realizado'] as const,
  usHilioGraso: ['Conservado', 'Perdido', 'No evaluado'] as const,
  usFormaGanglio: ['Ovalado', 'Redondeado', 'Irregular', 'No evaluado'] as const,
  gradoHistologico: ['I', 'II', 'III', 'No evaluado'] as const,
  indiceMitotico: ['1', '2', '3', 'No evaluado'] as const,
  pleomorfismo: ['Leve', 'Moderado', 'Marcado', 'No evaluado'] as const,
  diferenciacionGlandular: ['Alta', 'Intermedia', 'Baja', 'No evaluado'] as const,
  inflamacionLeucocitaria: ['Leve', 'Moderada', 'Marcada', 'Ausente'] as const,
  margenes: ['Libres', 'Comprometidos', 'Cercanos'] as const,
  her2Score: ['0', '1+', '2+', '3+', 'No evaluado'] as const,
  her2Fish: ['Positivo', 'Negativo', 'No realizado'] as const,
  subtipoMolecular: [
    'Luminal A',
    'Luminal B HER2-',
    'Luminal B HER2+',
    'HER2 enriquecido',
    'Triple negativo',
    'No determinado',
  ] as const,
  tipoCirugiaMama: ['Conservadora', 'Mastectomía'] as const,
  bgcRealizada: ['Sí', 'No', 'Fallida'] as const,
  bgcMetodo: ['Azul', 'Radiotrazador', 'Ambos'] as const,
  bgcIntraopResultado: ['Positivo', 'Negativo', 'No realizado'] as const,
  bgcTamanoMetastasis: [
    'Macrometástasis',
    'Micrometástasis',
    'Células aisladas',
    'Negativo',
    'No evaluado',
  ] as const,
  linfadenectomia: ['No', 'Nivel I-II', 'Nivel I-III'] as const,
  metodoConfirmacionGanglionar: ['Centinela', 'Linfadenectomía', 'Ambos'] as const,
  recidivaTumoral: ['Sí', 'No', 'En seguimiento'] as const,
  estadoVital: ['Viva', 'Fallecida', 'Perdida'] as const,
};

export interface PacienteRecord {
  id: number;
  // 1. Datos generales
  nombre: string;
  apellidos: string;
  cirujano: string;
  edad: number | null;
  peso_kg: number | null;
  talla_cm: number | null;
  menopausia: string;
  antecedentes: string;
  antecedente_familiar_ca: string;

  // 2. Clínica e imagen
  mama_afectada: string;
  cuadrante_afectado: string;
  multifocalidad: string;
  estado_ganglionar_clinico: string;
  invasion_local_clinica: string;
  neoadyuvancia: string;
  birads_us: string;
  birads_mx: string;
  calcificaciones_mx: string;

  // 3. Ultrasonido axilar y tumoral
  us_axilar: string;
  us_ganglios_sospechosos: number | null;
  us_grosor_cortical_mm: number | null;
  us_hilio_graso: string;
  us_diametro_corto_mm: number | null;
  us_diametro_largo_mm: number | null;
  us_forma_ganglio: string;
  descripcion_us: string;
  paaf: string;
  trucut: string;

  // 4. Patología
  tipo_histologico: string;
  grado_histologico: string;
  indice_mitotico: string;
  pleomorfismo: string;
  necrosis_tumoral: string;
  diferenciacion_glandular: string;
  inflamacion_leucocitaria: string;
  pt_tamano_mm: number | null;
  permeacion_linfatica: string;
  permeacion_vascular: string;
  invasion_perineural: string;
  extension_extracapsular: string;
  margenes: string;

  // 5. Inmunohistoquímica
  ihq: string;
  re: number | null;
  rp: number | null;
  her2_score: string;
  her2_fish: string;
  ki67: number | null;
  subtipo_molecular: string;

  // 6. Cirugía, ganglios y evolución
  fecha_cirugia: string;
  tec_q: string;
  tipo_cirugia_mama: string;
  bgc_realizada: string;
  bgc_metodo: string;
  bgc_n_extraidos: number | null;
  bgc_n_positivos: number | null;
  bgc_intraop_resultado: string;
  bgc_tamano_metastasis: string;
  ganglios_palpables_transop: string;
  linfadenectomia: string;
  metodo_confirmacion_ganglionar: string;
  infiltracion_ganglionar_axilar: string;
  total_ganglios_resecados: number | null;
  total_ganglios_infiltrados: number | null;
  tratamiento_oncologico: string;
  complicados: string;
  complicaciones: string;
  recidiva_tumoral: string;
  estado_vital: string;
  sobrevida: number | null;

  // Solo lectura (generadas por la BD)
  imc: number | null;
  edad_cat: string | null;
  tamano_t: number | null;
  estadio_t: string | null;
  pt_estadio: string | null;
  fecha_registro: string;
}
