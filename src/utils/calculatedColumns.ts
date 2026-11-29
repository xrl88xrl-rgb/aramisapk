export interface CalculatedDbColumns {
  imc: number | null;
  edad_cat: string | null;
  tamano_t: number | null;
  estadio_t: string | null;
  pt_estadio: string | null;
}

export function calcularImc(pesoKg: number | null, tallaCm: number | null): number | null {
  if (!pesoKg || !tallaCm || pesoKg <= 0 || tallaCm <= 0) return null;
  const tallaM = tallaCm / 100;
  return Math.round((pesoKg / (tallaM * tallaM)) * 10) / 10;
}

export function calcularEdadCat(edad: number | null): string | null {
  if (!edad || edad <= 0) return null;
  if (edad < 40) return '<40';
  if (edad <= 49) return '40-49';
  if (edad <= 59) return '50-59';
  if (edad <= 69) return '60-69';
  if (edad <= 79) return '70-79';
  return '>=80';
}

export function calcularTamanoT(
  diametroCortoMm: number | null,
  diametroLargoMm: number | null
): number | null {
  if (diametroCortoMm == null && diametroLargoMm == null) return null;
  const maxMm = Math.max(diametroCortoMm ?? 0, diametroLargoMm ?? 0);
  if (maxMm <= 0) return null;
  return Math.round((maxMm / 10) * 100) / 100;
}

export function calcularEstadioT(tamanoTCm: number | null): string | null {
  if (!tamanoTCm || tamanoTCm <= 0) return null;
  if (tamanoTCm < 2.0) return 'T1';
  if (tamanoTCm <= 5.0) return 'T2';
  return 'T3';
}

export function calcularPtEstadio(ptTamanoMm: number | null): string | null {
  if (!ptTamanoMm || ptTamanoMm <= 0) return null;
  if (ptTamanoMm <= 20) return 'pT1';
  if (ptTamanoMm <= 50) return 'pT2';
  return 'pT3';
}

export function calcularColumnasBd(input: {
  peso_kg: number | null;
  talla_cm: number | null;
  edad: number | null;
  us_diametro_corto_mm: number | null;
  us_diametro_largo_mm: number | null;
  pt_tamano_mm: number | null;
}): CalculatedDbColumns {
  const tamano_t = calcularTamanoT(input.us_diametro_corto_mm, input.us_diametro_largo_mm);
  return {
    imc: calcularImc(input.peso_kg, input.talla_cm),
    edad_cat: calcularEdadCat(input.edad),
    tamano_t,
    estadio_t: calcularEstadioT(tamano_t),
    pt_estadio: calcularPtEstadio(input.pt_tamano_mm),
  };
}
