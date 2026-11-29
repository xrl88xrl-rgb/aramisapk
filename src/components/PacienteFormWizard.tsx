import React, { useMemo, useState } from 'react';
import { CATALOGOS, PacienteRecord } from '../types/clinical';
import { calcularColumnasBd } from '../utils/calculatedColumns';

interface PacienteFormWizardProps {
  inicial?: PacienteRecord | null;
  onGuardar: (record: Omit<PacienteRecord, 'id' | 'fecha_registro'> & { id?: number }) => void;
  onCancelar: () => void;
}

type FormState = {
  nombre: string;
  apellidos: string;
  cirujano: string;
  edad: string;
  peso_kg: string;
  talla_cm: string;
  menopausia: string;
  antecedentes: string;
  antecedente_familiar_ca: string;

  mama_afectada: string;
  cuadrante_afectado: string;
  multifocalidad: string;
  estado_ganglionar_clinico: string;
  invasion_local_clinica: string;
  neoadyuvancia: string;
  birads_us: string;
  birads_mx: string;
  calcificaciones_mx: string;

  us_axilar: string;
  us_ganglios_sospechosos: string;
  us_grosor_cortical_mm: string;
  us_hilio_graso: string;
  us_diametro_corto_mm: string;
  us_diametro_largo_mm: string;
  us_forma_ganglio: string;
  descripcion_us: string;
  paaf: string;
  trucut: string;

  tipo_histologico: string;
  grado_histologico: string;
  indice_mitotico: string;
  pleomorfismo: string;
  necrosis_tumoral: string;
  diferenciacion_glandular: string;
  inflamacion_leucocitaria: string;
  pt_tamano_mm: string;
  permeacion_linfatica: string;
  permeacion_vascular: string;
  invasion_perineural: string;
  extension_extracapsular: string;
  margenes: string;

  ihq: string;
  re: string;
  rp: string;
  her2_score: string;
  her2_fish: string;
  ki67: string;
  subtipo_molecular: string;

  fecha_cirugia: string;
  tec_q: string;
  tipo_cirugia_mama: string;
  bgc_realizada: string;
  bgc_metodo: string;
  bgc_n_extraidos: string;
  bgc_n_positivos: string;
  bgc_intraop_resultado: string;
  bgc_tamano_metastasis: string;
  ganglios_palpables_transop: string;
  linfadenectomia: string;
  metodo_confirmacion_ganglionar: string;
  infiltracion_ganglionar_axilar: string;
  total_ganglios_resecados: string;
  total_ganglios_infiltrados: string;
  tratamiento_oncologico: string;
  complicados: string;
  complicaciones: string;
  recidiva_tumoral: string;
  estado_vital: string;
  sobrevida: string;
};

function toInitialForm(p?: PacienteRecord | null): FormState {
  const str = (v: string | number | null | undefined) =>
    v !== null && v !== undefined ? String(v) : '';
  return {
    nombre: p?.nombre ?? '',
    apellidos: p?.apellidos ?? '',
    cirujano: p?.cirujano ?? '',
    edad: str(p?.edad),
    peso_kg: str(p?.peso_kg),
    talla_cm: str(p?.talla_cm),
    menopausia: p?.menopausia ?? '',
    antecedentes: p?.antecedentes ?? '',
    antecedente_familiar_ca: p?.antecedente_familiar_ca ?? '',
    mama_afectada: p?.mama_afectada ?? '',
    cuadrante_afectado: p?.cuadrante_afectado ?? '',
    multifocalidad: p?.multifocalidad ?? '',
    estado_ganglionar_clinico: p?.estado_ganglionar_clinico ?? '',
    invasion_local_clinica: p?.invasion_local_clinica ?? '',
    neoadyuvancia: p?.neoadyuvancia ?? '',
    birads_us: p?.birads_us ?? '',
    birads_mx: p?.birads_mx ?? '',
    calcificaciones_mx: p?.calcificaciones_mx ?? '',
    us_axilar: p?.us_axilar ?? '',
    us_ganglios_sospechosos: str(p?.us_ganglios_sospechosos),
    us_grosor_cortical_mm: str(p?.us_grosor_cortical_mm),
    us_hilio_graso: p?.us_hilio_graso ?? '',
    us_diametro_corto_mm: str(p?.us_diametro_corto_mm),
    us_diametro_largo_mm: str(p?.us_diametro_largo_mm),
    us_forma_ganglio: p?.us_forma_ganglio ?? '',
    descripcion_us: p?.descripcion_us ?? '',
    paaf: p?.paaf ?? '',
    trucut: p?.trucut ?? '',
    tipo_histologico: p?.tipo_histologico ?? '',
    grado_histologico: p?.grado_histologico ?? '',
    indice_mitotico: p?.indice_mitotico ?? '',
    pleomorfismo: p?.pleomorfismo ?? '',
    necrosis_tumoral: p?.necrosis_tumoral ?? '',
    diferenciacion_glandular: p?.diferenciacion_glandular ?? '',
    inflamacion_leucocitaria: p?.inflamacion_leucocitaria ?? '',
    pt_tamano_mm: str(p?.pt_tamano_mm),
    permeacion_linfatica: p?.permeacion_linfatica ?? '',
    permeacion_vascular: p?.permeacion_vascular ?? '',
    invasion_perineural: p?.invasion_perineural ?? '',
    extension_extracapsular: p?.extension_extracapsular ?? '',
    margenes: p?.margenes ?? '',
    ihq: p?.ihq ?? '',
    re: str(p?.re),
    rp: str(p?.rp),
    her2_score: p?.her2_score ?? '',
    her2_fish: p?.her2_fish ?? '',
    ki67: str(p?.ki67),
    subtipo_molecular: p?.subtipo_molecular ?? '',
    fecha_cirugia: p?.fecha_cirugia ?? '',
    tec_q: p?.tec_q ?? '',
    tipo_cirugia_mama: p?.tipo_cirugia_mama ?? '',
    bgc_realizada: p?.bgc_realizada ?? '',
    bgc_metodo: p?.bgc_metodo ?? '',
    bgc_n_extraidos: str(p?.bgc_n_extraidos),
    bgc_n_positivos: str(p?.bgc_n_positivos),
    bgc_intraop_resultado: p?.bgc_intraop_resultado ?? '',
    bgc_tamano_metastasis: p?.bgc_tamano_metastasis ?? '',
    ganglios_palpables_transop: p?.ganglios_palpables_transop ?? '',
    linfadenectomia: p?.linfadenectomia ?? '',
    metodo_confirmacion_ganglionar: p?.metodo_confirmacion_ganglionar ?? '',
    infiltracion_ganglionar_axilar: p?.infiltracion_ganglionar_axilar ?? '',
    total_ganglios_resecados: str(p?.total_ganglios_resecados),
    total_ganglios_infiltrados: str(p?.total_ganglios_infiltrados),
    tratamiento_oncologico: p?.tratamiento_oncologico ?? '',
    complicados: p?.complicados ?? '',
    complicaciones: p?.complicaciones ?? '',
    recidiva_tumoral: p?.recidiva_tumoral ?? '',
    estado_vital: p?.estado_vital ?? '',
    sobrevida: str(p?.sobrevida),
  };
}

const PASOS = [
  '1. Datos Generales',
  '2. Clínica e Imagen',
  '3. Ultrasonido',
  '4. Patología',
  '5. Inmunohistoquímica',
  '6. Cirugía y Evolución',
];

const SegmentedButtons: React.FC<{
  label: string;
  value: string;
  options: readonly string[];
  onChange: (val: string) => void;
  error?: string;
  allowDeselect?: boolean;
}> = ({ label, value, options, onChange, error, allowDeselect = true }) => (
  <div className="flex flex-col gap-1.5">
    <span className={`text-xs font-medium ${error ? 'text-[#ffb4ab]' : 'text-[#c1c7cc]'}`}>
      {label}
    </span>
    <div className="flex flex-wrap gap-2">
      {options.map((opt) => {
        const selected = value === opt;
        return (
          <button
            key={opt}
            type="button"
            onClick={() => onChange(selected && allowDeselect ? '' : opt)}
            className={`min-h-[44px] px-3.5 py-2 rounded-xl text-xs font-medium transition-colors whitespace-nowrap shrink-0 ${
              selected
                ? 'bg-[#9d174d] text-white border border-[#db2777]'
                : 'bg-[#080f16] text-[#c1c7cc] border border-[#41484c]/40 hover:bg-[#242b32]'
            }`}
          >
            {opt}
          </button>
        );
      })}
    </div>
    {error && <span className="text-xs text-[#ffb4ab]">{error}</span>}
  </div>
);

const SelectInput: React.FC<{
  label: string;
  value: string;
  options: readonly string[];
  onChange: (val: string) => void;
  error?: string;
  required?: boolean;
}> = ({ label, value, options, onChange, error, required }) => (
  <div className="flex flex-col gap-1.5">
    <label className={`text-xs font-medium ${error ? 'text-[#ffb4ab]' : 'text-[#c1c7cc]'}`}>
      {label}
    </label>
    <select
      value={value}
      onChange={(e) => onChange(e.target.value)}
      className="h-12 px-3 rounded-xl bg-[#080f16] border border-[#41484c]/40 text-sm text-[#dce3ed] focus:border-[#db2777] focus:outline-none"
    >
      {!required && <option value="">Sin especificar</option>}
      {required && <option value="">Seleccionar...</option>}
      {options.map((opt) => (
        <option key={opt} value={opt}>
          {opt}
        </option>
      ))}
    </select>
    {error && <span className="text-xs text-[#ffb4ab]">{error}</span>}
  </div>
);

const TextInput: React.FC<{
  label: string;
  value: string;
  onChange: (val: string) => void;
  maxLength?: number;
  type?: 'text' | 'number' | 'date';
  step?: string;
  placeholder?: string;
  error?: string;
  multiline?: boolean;
}> = ({
  label,
  value,
  onChange,
  maxLength,
  type = 'text',
  step,
  placeholder,
  error,
  multiline,
}) => (
  <div className="flex flex-col gap-1.5">
    <div className="flex items-center justify-between">
      <label className={`text-xs font-medium ${error ? 'text-[#ffb4ab]' : 'text-[#c1c7cc]'}`}>
        {label}
      </label>
      {maxLength && (
        <span className="text-[11px] text-[#8b9196] tabular-nums">
          {value.length}/{maxLength}
        </span>
      )}
    </div>
    {multiline ? (
      <textarea
        rows={3}
        value={value}
        maxLength={maxLength}
        placeholder={placeholder}
        onChange={(e) => onChange(e.target.value)}
        className="p-3 rounded-xl bg-[#080f16] border border-[#41484c]/40 text-sm text-[#dce3ed] placeholder:text-[#8b9196]/60 focus:border-[#db2777] focus:outline-none"
      />
    ) : (
      <input
        type={type}
        step={step}
        value={value}
        maxLength={maxLength}
        placeholder={placeholder}
        onChange={(e) => onChange(e.target.value)}
        className="h-12 px-3 rounded-xl bg-[#080f16] border border-[#41484c]/40 text-sm text-[#dce3ed] placeholder:text-[#8b9196]/60 focus:border-[#db2777] focus:outline-none"
      />
    )}
    {error && <span className="text-xs text-[#ffb4ab]">{error}</span>}
  </div>
);

export const PacienteFormWizard: React.FC<PacienteFormWizardProps> = ({
  inicial,
  onGuardar,
  onCancelar,
}) => {
  const [paso, setPaso] = useState(0);
  const [f, setF] = useState<FormState>(() => toInitialForm(inicial));
  const [errores, setErrores] = useState<Record<string, string>>({});
  const [imgErrors, setImgErrors] = useState<Record<string, boolean>>({});

  const parseNum = (v: string): number | null => {
    const t = v.trim().replace(',', '.');
    if (!t) return null;
    const n = Number(t);
    return Number.isFinite(n) ? n : null;
  };

  const preview = useMemo(
    () =>
      calcularColumnasBd({
        peso_kg: parseNum(f.peso_kg),
        talla_cm: parseNum(f.talla_cm),
        edad: parseNum(f.edad),
        us_diametro_corto_mm: parseNum(f.us_diametro_corto_mm),
        us_diametro_largo_mm: parseNum(f.us_diametro_largo_mm),
        pt_tamano_mm: parseNum(f.pt_tamano_mm),
      }),
    [f.peso_kg, f.talla_cm, f.edad, f.us_diametro_corto_mm, f.us_diametro_largo_mm, f.pt_tamano_mm]
  );

  const setField = <K extends keyof FormState>(key: K, val: FormState[K]) => {
    setF((prev) => ({ ...prev, [key]: val }));
    setErrores((prev) => {
      if (!prev[key]) return prev;
      const copy = { ...prev };
      delete copy[key];
      return copy;
    });
  };

  const validateAll = (): Record<string, string> => {
    const errs: Record<string, string> = {};
    if (!f.nombre.trim()) errs.nombre = 'El nombre es obligatorio';
    if (!f.apellidos.trim()) errs.apellidos = 'Los apellidos son obligatorios';
    const edadN = parseNum(f.edad);
    if (edadN === null || !Number.isInteger(edadN) || edadN < 1 || edadN > 120) {
      errs.edad = 'Edad válida entre 1 y 120 años';
    }
    if (!f.mama_afectada) errs.mama_afectada = 'Seleccione la mama afectada';
    if (!f.cuadrante_afectado) errs.cuadrante_afectado = 'Seleccione el cuadrante afectado';

    for (const pctKey of ['re', 'rp', 'ki67'] as const) {
      if (f[pctKey].trim()) {
        const val = parseNum(f[pctKey]);
        if (val === null || val < 0 || val > 100) errs[pctKey] = 'Porcentaje entre 0 y 100';
      }
    }
    return errs;
  };

  const handleNext = () => {
    if (paso === 0) {
      const e: Record<string, string> = {};
      if (!f.nombre.trim()) e.nombre = 'El nombre es obligatorio';
      if (!f.apellidos.trim()) e.apellidos = 'Los apellidos son obligatorios';
      const edadN = parseNum(f.edad);
      if (edadN === null || !Number.isInteger(edadN) || edadN < 1 || edadN > 120) {
        e.edad = 'Edad válida entre 1 y 120 años';
      }
      if (Object.keys(e).length > 0) {
        setErrores((prev) => ({ ...prev, ...e }));
        return;
      }
    }
    if (paso === 1) {
      const e: Record<string, string> = {};
      if (!f.mama_afectada) e.mama_afectada = 'Seleccione la mama afectada';
      if (!f.cuadrante_afectado) e.cuadrante_afectado = 'Seleccione el cuadrante afectado';
      if (Object.keys(e).length > 0) {
        setErrores((prev) => ({ ...prev, ...e }));
        return;
      }
    }
    setPaso((p) => Math.min(5, p + 1));
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const errs = validateAll();
    if (Object.keys(errs).length > 0) {
      setErrores(errs);
      if (errs.nombre || errs.apellidos || errs.edad) setPaso(0);
      else if (errs.mama_afectada || errs.cuadrante_afectado) setPaso(1);
      else setPaso(4);
      return;
    }

    onGuardar({
      id: inicial?.id,
      nombre: f.nombre.trim(),
      apellidos: f.apellidos.trim(),
      cirujano: f.cirujano.trim(),
      edad: parseNum(f.edad),
      peso_kg: parseNum(f.peso_kg),
      talla_cm: parseNum(f.talla_cm),
      menopausia: f.menopausia,
      antecedentes: f.antecedentes.trim(),
      antecedente_familiar_ca: f.antecedente_familiar_ca,

      mama_afectada: f.mama_afectada,
      cuadrante_afectado: f.cuadrante_afectado,
      multifocalidad: f.multifocalidad,
      estado_ganglionar_clinico: f.estado_ganglionar_clinico,
      invasion_local_clinica: f.invasion_local_clinica,
      neoadyuvancia: f.neoadyuvancia,
      birads_us: f.birads_us.trim(),
      birads_mx: f.birads_mx.trim(),
      calcificaciones_mx: f.calcificaciones_mx,

      us_axilar: f.us_axilar,
      us_ganglios_sospechosos: parseNum(f.us_ganglios_sospechosos),
      us_grosor_cortical_mm: parseNum(f.us_grosor_cortical_mm),
      us_hilio_graso: f.us_hilio_graso,
      us_diametro_corto_mm: parseNum(f.us_diametro_corto_mm),
      us_diametro_largo_mm: parseNum(f.us_diametro_largo_mm),
      us_forma_ganglio: f.us_forma_ganglio,
      descripcion_us: f.descripcion_us.trim(),
      paaf: f.paaf,
      trucut: f.trucut,

      tipo_histologico: f.tipo_histologico.trim(),
      grado_histologico: f.grado_histologico,
      indice_mitotico: f.indice_mitotico,
      pleomorfismo: f.pleomorfismo,
      necrosis_tumoral: f.necrosis_tumoral,
      diferenciacion_glandular: f.diferenciacion_glandular,
      inflamacion_leucocitaria: f.inflamacion_leucocitaria,
      pt_tamano_mm: parseNum(f.pt_tamano_mm),
      permeacion_linfatica: f.permeacion_linfatica,
      permeacion_vascular: f.permeacion_vascular,
      invasion_perineural: f.invasion_perineural,
      extension_extracapsular: f.extension_extracapsular,
      margenes: f.margenes,

      ihq: f.ihq.trim(),
      re: parseNum(f.re),
      rp: parseNum(f.rp),
      her2_score: f.her2_score,
      her2_fish: f.her2_fish,
      ki67: parseNum(f.ki67),
      subtipo_molecular: f.subtipo_molecular,

      fecha_cirugia: f.fecha_cirugia,
      tec_q: f.tec_q.trim(),
      tipo_cirugia_mama: f.tipo_cirugia_mama,
      bgc_realizada: f.bgc_realizada,
      bgc_metodo: f.bgc_metodo,
      bgc_n_extraidos: parseNum(f.bgc_n_extraidos),
      bgc_n_positivos: parseNum(f.bgc_n_positivos),
      bgc_intraop_resultado: f.bgc_intraop_resultado,
      bgc_tamano_metastasis: f.bgc_tamano_metastasis,
      ganglios_palpables_transop: f.ganglios_palpables_transop,
      linfadenectomia: f.linfadenectomia,
      metodo_confirmacion_ganglionar: f.metodo_confirmacion_ganglionar,
      infiltracion_ganglionar_axilar: f.infiltracion_ganglionar_axilar,
      total_ganglios_resecados: parseNum(f.total_ganglios_resecados),
      total_ganglios_infiltrados: parseNum(f.total_ganglios_infiltrados),
      tratamiento_oncologico: f.tratamiento_oncologico.trim(),
      complicados: f.complicados,
      complicaciones: f.complicaciones.trim(),
      recidiva_tumoral: f.recidiva_tumoral,
      estado_vital: f.estado_vital,
      sobrevida: parseNum(f.sobrevida),

      imc: preview.imc,
      edad_cat: preview.edad_cat,
      tamano_t: preview.tamano_t,
      estadio_t: preview.estadio_t,
      pt_estadio: preview.pt_estadio,
    });
  };

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-5 pb-20">
      {/* Stepper Header */}
      <section className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-3">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="font-display text-lg font-bold text-[#dce3ed]">
              {inicial ? `Editar Expediente #${inicial.id}` : 'Nuevo Registro Oncológico'}
            </h2>
            <p className="text-xs text-[#8b9196]">
              Campos obligatorios marcados con *. Las columnas calculadas se muestran en solo lectura.
            </p>
          </div>
          <span className="text-xs font-semibold text-[#ffb1c3] tabular-nums">
            Paso {paso + 1} de 6
          </span>
        </div>

        <div className="w-full h-1.5 bg-[#080f16] rounded-full overflow-hidden">
          <div
            className="h-full bg-[#db2777] transition-all duration-300"
            style={{ width: `${((paso + 1) / 6) * 100}%` }}
          />
        </div>

        <div className="flex items-center gap-2 overflow-x-auto pt-1">
          {PASOS.map((label, idx) => (
            <button
              key={label}
              type="button"
              onClick={() => setPaso(idx)}
              className={`min-h-[40px] px-3 py-1.5 rounded-lg text-xs font-semibold whitespace-nowrap shrink-0 transition-colors ${
                paso === idx
                  ? 'bg-[#db2777] text-white'
                  : 'bg-[#080f16] text-[#c1c7cc] hover:bg-[#242b32]'
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </section>

      {/* Banner de Columnas Calculadas por la BD (Solo lectura) */}
      <section className="bg-[#080f16] border border-[#41484c]/40 rounded-2xl p-4 grid grid-cols-2 sm:grid-cols-5 gap-3">
        <div>
          <span className="text-[11px] text-[#8b9196] block">imc (BD)</span>
          <span className="font-mono text-sm font-bold text-[#81d1f0] tabular-nums">
            {preview.imc !== null ? `${preview.imc} kg/m²` : '—'}
          </span>
        </div>
        <div>
          <span className="text-[11px] text-[#8b9196] block">edad_cat (BD)</span>
          <span className="font-mono text-sm font-bold text-[#dce3ed] tabular-nums">
            {preview.edad_cat ?? '—'}
          </span>
        </div>
        <div>
          <span className="text-[11px] text-[#8b9196] block">tamano_t (US)</span>
          <span className="font-mono text-sm font-bold text-[#dce3ed] tabular-nums">
            {preview.tamano_t !== null ? `${preview.tamano_t} cm` : '—'}
          </span>
        </div>
        <div>
          <span className="text-[11px] text-[#8b9196] block">estadio_t (US)</span>
          <span className="font-mono text-sm font-bold text-[#ffb1c3] tabular-nums">
            {preview.estadio_t ?? '—'}
          </span>
        </div>
        <div>
          <span className="text-[11px] text-[#8b9196] block">pt_estadio (Pat.)</span>
          <span className="font-mono text-sm font-bold text-[#ffb1c3] tabular-nums">
            {preview.pt_estadio ?? '—'}
          </span>
        </div>
      </section>

      {/* Contenido del paso */}
      <section className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-5">
        {paso === 0 && (
          <>
            <h3 className="font-display text-base font-semibold text-[#81d1f0]">
              Sección 1 · Datos Generales
            </h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <TextInput
                label="Nombre*"
                value={f.nombre}
                onChange={(v) => setField('nombre', v)}
                maxLength={100}
                error={errores.nombre}
              />
              <TextInput
                label="Apellidos*"
                value={f.apellidos}
                onChange={(v) => setField('apellidos', v)}
                maxLength={150}
                error={errores.apellidos}
              />
              <TextInput
                label="Cirujano"
                value={f.cirujano}
                onChange={(v) => setField('cirujano', v)}
                maxLength={100}
              />
              <TextInput
                label="Edad* (1–120 años)"
                type="number"
                value={f.edad}
                onChange={(v) => setField('edad', v)}
                error={errores.edad}
              />
              <TextInput
                label="Peso (peso_kg)"
                type="number"
                step="0.1"
                value={f.peso_kg}
                onChange={(v) => setField('peso_kg', v)}
              />
              <TextInput
                label="Talla (talla_cm)"
                type="number"
                step="0.1"
                value={f.talla_cm}
                onChange={(v) => setField('talla_cm', v)}
              />
            </div>
            <SegmentedButtons
              label="Menopausia"
              value={f.menopausia}
              options={CATALOGOS.menopausia}
              onChange={(v) => setField('menopausia', v)}
            />
            <SegmentedButtons
              label="Antecedente familiar de cáncer"
              value={f.antecedente_familiar_ca}
              options={CATALOGOS.siNoNoEvaluado}
              onChange={(v) => setField('antecedente_familiar_ca', v)}
            />
            <TextInput
              label="Antecedentes clínicos"
              value={f.antecedentes}
              onChange={(v) => setField('antecedentes', v)}
              maxLength={500}
              multiline
            />
          </>
        )}

        {paso === 1 && (
          <>
            <h3 className="font-display text-base font-semibold text-[#81d1f0]">
              Sección 2 · Clínica e Imagen
            </h3>
            <SegmentedButtons
              label="Mama afectada*"
              value={f.mama_afectada}
              options={CATALOGOS.mamaAfectada}
              onChange={(v) => setField('mama_afectada', v)}
              error={errores.mama_afectada}
              allowDeselect={false}
            />
            <SelectInput
              label="Cuadrante afectado*"
              value={f.cuadrante_afectado}
              options={CATALOGOS.cuadranteAfectado}
              onChange={(v) => setField('cuadrante_afectado', v)}
              error={errores.cuadrante_afectado}
              required
            />
            <SegmentedButtons
              label="Multifocalidad"
              value={f.multifocalidad}
              options={CATALOGOS.multifocalidad}
              onChange={(v) => setField('multifocalidad', v)}
            />
            <SegmentedButtons
              label="Estado ganglionar clínico"
              value={f.estado_ganglionar_clinico}
              options={CATALOGOS.estadoGanglionarClinico}
              onChange={(v) => setField('estado_ganglionar_clinico', v)}
            />
            <SelectInput
              label="Invasión local clínica"
              value={f.invasion_local_clinica}
              options={CATALOGOS.invasionLocalClinica}
              onChange={(v) => setField('invasion_local_clinica', v)}
            />
            <SegmentedButtons
              label="Neoadyuvancia"
              value={f.neoadyuvancia}
              options={CATALOGOS.siNo}
              onChange={(v) => setField('neoadyuvancia', v)}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <TextInput
                label="BI-RADS US"
                value={f.birads_us}
                onChange={(v) => setField('birads_us', v)}
                maxLength={10}
              />
              <TextInput
                label="BI-RADS MX"
                value={f.birads_mx}
                onChange={(v) => setField('birads_mx', v)}
                maxLength={10}
              />
            </div>
            <SegmentedButtons
              label="Calcificaciones MX"
              value={f.calcificaciones_mx}
              options={CATALOGOS.siNoNoEvaluado}
              onChange={(v) => setField('calcificaciones_mx', v)}
            />
          </>
        )}

        {paso === 2 && (
          <>
            <h3 className="font-display text-base font-semibold text-[#81d1f0]">
              Sección 3 · Ultrasonido Axilar y Tumoral
            </h3>
            <SegmentedButtons
              label="Ultrasonido axilar"
              value={f.us_axilar}
              options={CATALOGOS.usAxilar}
              onChange={(v) => setField('us_axilar', v)}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <TextInput
                label="Ganglios sospechosos"
                type="number"
                value={f.us_ganglios_sospechosos}
                onChange={(v) => setField('us_ganglios_sospechosos', v)}
              />
              <TextInput
                label="Grosor cortical (mm)"
                type="number"
                step="0.1"
                value={f.us_grosor_cortical_mm}
                onChange={(v) => setField('us_grosor_cortical_mm', v)}
              />
              <TextInput
                label="Diámetro corto tumoral US (mm)"
                type="number"
                step="0.1"
                value={f.us_diametro_corto_mm}
                onChange={(v) => setField('us_diametro_corto_mm', v)}
              />
              <TextInput
                label="Diámetro largo tumoral US (mm)"
                type="number"
                step="0.1"
                value={f.us_diametro_largo_mm}
                onChange={(v) => setField('us_diametro_largo_mm', v)}
              />
            </div>
            <SegmentedButtons
              label="Hilio graso"
              value={f.us_hilio_graso}
              options={CATALOGOS.usHilioGraso}
              onChange={(v) => setField('us_hilio_graso', v)}
            />
            <SegmentedButtons
              label="Forma del ganglio"
              value={f.us_forma_ganglio}
              options={CATALOGOS.usFormaGanglio}
              onChange={(v) => setField('us_forma_ganglio', v)}
            />
            <TextInput
              label="Descripción US"
              value={f.descripcion_us}
              onChange={(v) => setField('descripcion_us', v)}
              multiline
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <SegmentedButtons
                label="PAAF"
                value={f.paaf}
                options={CATALOGOS.siNoNoRealizado}
                onChange={(v) => setField('paaf', v)}
              />
              <SegmentedButtons
                label="Trucut"
                value={f.trucut}
                options={CATALOGOS.siNoNoRealizado}
                onChange={(v) => setField('trucut', v)}
              />
            </div>
          </>
        )}

        {paso === 3 && (
          <>
            <div className="flex flex-wrap items-center justify-between gap-4">
              <h3 className="font-display text-base font-semibold text-[#81d1f0]">
                Sección 4 · Patología
              </h3>
              <div className="flex items-center gap-3 bg-[#080f16] rounded-xl p-2">
                {!imgErrors.hist ? (
                  <img
                    src="/src/assets/images/histology_lumpectomy_slide_1795975584029.jpg"
                    alt="Corte histológico H&E de mama"
                    referrerPolicy="no-referrer"
                    onError={() => setImgErrors((p) => ({ ...p, hist: true }))}
                    className="w-12 h-12 rounded-lg object-cover shrink-0"
                  />
                ) : (
                  <div className="w-12 h-12 rounded-lg bg-[#242b32] flex items-center justify-center text-[#81d1f0]">
                    <span className="material-symbols-outlined">biotech</span>
                  </div>
                )}
                <div className="text-xs">
                  <div className="font-semibold text-[#dce3ed]">Referencia Histológica</div>
                  <div className="text-[#8b9196]">Graduación Nottingham (SBR)</div>
                </div>
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <TextInput
                label="Tipo histológico"
                value={f.tipo_histologico}
                onChange={(v) => setField('tipo_histologico', v)}
                maxLength={100}
              />
              <TextInput
                label="Tamaño patológico (pt_tamano_mm)"
                type="number"
                step="0.1"
                value={f.pt_tamano_mm}
                onChange={(v) => setField('pt_tamano_mm', v)}
              />
            </div>
            <SegmentedButtons
              label="Grado histológico"
              value={f.grado_histologico}
              options={CATALOGOS.gradoHistologico}
              onChange={(v) => setField('grado_histologico', v)}
            />
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <SegmentedButtons
                label="Índice mitótico"
                value={f.indice_mitotico}
                options={CATALOGOS.indiceMitotico}
                onChange={(v) => setField('indice_mitotico', v)}
              />
              <SegmentedButtons
                label="Pleomorfismo"
                value={f.pleomorfismo}
                options={CATALOGOS.pleomorfismo}
                onChange={(v) => setField('pleomorfismo', v)}
              />
              <SegmentedButtons
                label="Diferenciación glandular"
                value={f.diferenciacion_glandular}
                options={CATALOGOS.diferenciacionGlandular}
                onChange={(v) => setField('diferenciacion_glandular', v)}
              />
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <SegmentedButtons
                label="Necrosis tumoral"
                value={f.necrosis_tumoral}
                options={CATALOGOS.siNoNoEvaluado}
                onChange={(v) => setField('necrosis_tumoral', v)}
              />
              <SegmentedButtons
                label="Inflamación leucocitaria"
                value={f.inflamacion_leucocitaria}
                options={CATALOGOS.inflamacionLeucocitaria}
                onChange={(v) => setField('inflamacion_leucocitaria', v)}
              />
              <SegmentedButtons
                label="Permeación linfática"
                value={f.permeacion_linfatica}
                options={CATALOGOS.siNoNoEvaluado}
                onChange={(v) => setField('permeacion_linfatica', v)}
              />
              <SegmentedButtons
                label="Permeación vascular"
                value={f.permeacion_vascular}
                options={CATALOGOS.siNoNoEvaluado}
                onChange={(v) => setField('permeacion_vascular', v)}
              />
              <SegmentedButtons
                label="Invasión perineural"
                value={f.invasion_perineural}
                options={CATALOGOS.siNoNoEvaluado}
                onChange={(v) => setField('invasion_perineural', v)}
              />
              <SegmentedButtons
                label="Extensión extracapsular"
                value={f.extension_extracapsular}
                options={CATALOGOS.siNoNoEvaluado}
                onChange={(v) => setField('extension_extracapsular', v)}
              />
            </div>
            <SegmentedButtons
              label="Márgenes quirúrgicos"
              value={f.margenes}
              options={CATALOGOS.margenes}
              onChange={(v) => setField('margenes', v)}
            />
          </>
        )}

        {paso === 4 && (
          <>
            <h3 className="font-display text-base font-semibold text-[#81d1f0]">
              Sección 5 · Inmunohistoquímica
            </h3>

            {/* Referencias visuales de IHQ y FISH del diseño Stitch */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="bg-[#080f16] rounded-xl p-3 flex items-center gap-3">
                {!imgErrors.ihc ? (
                  <img
                    src="/src/assets/images/ihc_receptor_staining_1795975583789.jpg"
                    alt="Tinción inmunohistoquímica de receptores de estrógeno"
                    referrerPolicy="no-referrer"
                    onError={() => setImgErrors((p) => ({ ...p, ihc: true }))}
                    className="w-20 h-16 rounded-lg object-cover shrink-0"
                  />
                ) : (
                  <div className="w-20 h-16 rounded-lg bg-[#242b32] flex items-center justify-center text-[#ffb1c3]">
                    <span className="material-symbols-outlined">bubble_chart</span>
                  </div>
                )}
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#dce3ed]">Tinción IHQ RE/RP</div>
                  <div className="text-xs text-[#8b9196] truncate">
                    Positivo ≥1% según guías ASCO/CAP
                  </div>
                </div>
              </div>

              <div className="bg-[#080f16] rounded-xl p-3 flex items-center gap-3">
                {!imgErrors.fish ? (
                  <img
                    src="/src/assets/images/fish_her2_display_1795975583684.jpg"
                    alt="Hibridación in situ fluorescente FISH HER2"
                    referrerPolicy="no-referrer"
                    onError={() => setImgErrors((p) => ({ ...p, fish: true }))}
                    className="w-20 h-16 rounded-lg object-cover shrink-0"
                  />
                ) : (
                  <div className="w-20 h-16 rounded-lg bg-[#242b32] flex items-center justify-center text-[#81d1f0]">
                    <span className="material-symbols-outlined">genetics</span>
                  </div>
                )}
                <div className="min-w-0">
                  <div className="text-xs font-semibold text-[#dce3ed]">Análisis FISH HER2</div>
                  <div className="text-xs text-[#8b9196] truncate">
                    Indicado en HER2 score 2+ equívoco
                  </div>
                </div>
              </div>
            </div>

            <TextInput
              label="IHQ (texto resumen)"
              value={f.ihq}
              onChange={(v) => setField('ihq', v)}
              maxLength={200}
            />
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <TextInput
                label="RE (% 0–100)"
                type="number"
                step="0.1"
                value={f.re}
                onChange={(v) => setField('re', v)}
                error={errores.re}
              />
              <TextInput
                label="RP (% 0–100)"
                type="number"
                step="0.1"
                value={f.rp}
                onChange={(v) => setField('rp', v)}
                error={errores.rp}
              />
              <TextInput
                label="Ki-67 (% 0–100)"
                type="number"
                step="0.1"
                value={f.ki67}
                onChange={(v) => setField('ki67', v)}
                error={errores.ki67}
              />
            </div>
            <SegmentedButtons
              label="HER2 Score"
              value={f.her2_score}
              options={CATALOGOS.her2Score}
              onChange={(v) => setField('her2_score', v)}
            />
            <SegmentedButtons
              label="HER2 FISH"
              value={f.her2_fish}
              options={CATALOGOS.her2Fish}
              onChange={(v) => setField('her2_fish', v)}
            />
            <SelectInput
              label="Subtipo molecular"
              value={f.subtipo_molecular}
              options={CATALOGOS.subtipoMolecular}
              onChange={(v) => setField('subtipo_molecular', v)}
            />
          </>
        )}

        {paso === 5 && (
          <>
            <h3 className="font-display text-base font-semibold text-[#81d1f0]">
              Sección 6 · Cirugía, Ganglios y Evolución
            </h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <TextInput
                label="Fecha de cirugía"
                type="date"
                value={f.fecha_cirugia}
                onChange={(v) => setField('fecha_cirugia', v)}
              />
              <TextInput
                label="Técnica quirúrgica (tec_q)"
                value={f.tec_q}
                onChange={(v) => setField('tec_q', v)}
                maxLength={200}
              />
            </div>
            <SegmentedButtons
              label="Tipo cirugía de mama"
              value={f.tipo_cirugia_mama}
              options={CATALOGOS.tipoCirugiaMama}
              onChange={(v) => setField('tipo_cirugia_mama', v)}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <SegmentedButtons
                label="BGC realizada"
                value={f.bgc_realizada}
                options={CATALOGOS.bgcRealizada}
                onChange={(v) => setField('bgc_realizada', v)}
              />
              <SegmentedButtons
                label="Método BGC"
                value={f.bgc_metodo}
                options={CATALOGOS.bgcMetodo}
                onChange={(v) => setField('bgc_metodo', v)}
              />
              <TextInput
                label="BGC extraídos"
                type="number"
                value={f.bgc_n_extraidos}
                onChange={(v) => setField('bgc_n_extraidos', v)}
              />
              <TextInput
                label="BGC positivos"
                type="number"
                value={f.bgc_n_positivos}
                onChange={(v) => setField('bgc_n_positivos', v)}
              />
            </div>
            <SegmentedButtons
              label="BGC resultado intraoperatorio"
              value={f.bgc_intraop_resultado}
              options={CATALOGOS.bgcIntraopResultado}
              onChange={(v) => setField('bgc_intraop_resultado', v)}
            />
            <SelectInput
              label="BGC tamaño metástasis"
              value={f.bgc_tamano_metastasis}
              options={CATALOGOS.bgcTamanoMetastasis}
              onChange={(v) => setField('bgc_tamano_metastasis', v)}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <SegmentedButtons
                label="Ganglios palpables transop."
                value={f.ganglios_palpables_transop}
                options={CATALOGOS.siNo}
                onChange={(v) => setField('ganglios_palpables_transop', v)}
              />
              <SegmentedButtons
                label="Linfadenectomía"
                value={f.linfadenectomia}
                options={CATALOGOS.linfadenectomia}
                onChange={(v) => setField('linfadenectomia', v)}
              />
              <SegmentedButtons
                label="Método confirmación ganglionar"
                value={f.metodo_confirmacion_ganglionar}
                options={CATALOGOS.metodoConfirmacionGanglionar}
                onChange={(v) => setField('metodo_confirmacion_ganglionar', v)}
              />
              <SegmentedButtons
                label="Infiltración ganglionar axilar"
                value={f.infiltracion_ganglionar_axilar}
                options={CATALOGOS.siNoNoEvaluado}
                onChange={(v) => setField('infiltracion_ganglionar_axilar', v)}
              />
              <TextInput
                label="Total ganglios resecados"
                type="number"
                value={f.total_ganglios_resecados}
                onChange={(v) => setField('total_ganglios_resecados', v)}
              />
              <TextInput
                label="Total ganglios infiltrados (vacío si desc.)"
                type="number"
                value={f.total_ganglios_infiltrados}
                onChange={(v) => setField('total_ganglios_infiltrados', v)}
              />
            </div>

            <TextInput
              label="Tratamiento oncológico"
              value={f.tratamiento_oncologico}
              onChange={(v) => setField('tratamiento_oncologico', v)}
              maxLength={300}
              multiline
            />
            <SegmentedButtons
              label="Complicados"
              value={f.complicados}
              options={CATALOGOS.siNo}
              onChange={(v) => setField('complicados', v)}
            />
            <TextInput
              label="Complicaciones"
              value={f.complicaciones}
              onChange={(v) => setField('complicaciones', v)}
              maxLength={500}
              multiline
            />
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <SegmentedButtons
                label="Recidiva tumoral"
                value={f.recidiva_tumoral}
                options={CATALOGOS.recidivaTumoral}
                onChange={(v) => setField('recidiva_tumoral', v)}
              />
              <SegmentedButtons
                label="Estado vital"
                value={f.estado_vital}
                options={CATALOGOS.estadoVital}
                onChange={(v) => setField('estado_vital', v)}
              />
              <TextInput
                label="Sobrevida (meses)"
                type="number"
                value={f.sobrevida}
                onChange={(v) => setField('sobrevida', v)}
              />
            </div>
          </>
        )}
      </section>

      {/* Botonera inferior */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <button
          type="button"
          onClick={onCancelar}
          className="min-h-[48px] px-5 py-2.5 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-sm font-medium text-[#dce3ed]"
        >
          Cancelar
        </button>

        <div className="flex items-center gap-3">
          {paso > 0 && (
            <button
              type="button"
              onClick={() => setPaso((p) => p - 1)}
              className="min-h-[48px] px-5 py-2.5 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-sm font-semibold text-[#dce3ed]"
            >
              Anterior
            </button>
          )}
          {paso < 5 && (
            <button
              type="button"
              onClick={handleNext}
              className="min-h-[48px] px-5 py-2.5 rounded-xl bg-[#083344] hover:bg-[#0c4a6e] text-sm font-semibold text-[#c2e8fe]"
            >
              Siguiente
            </button>
          )}
          <button
            type="submit"
            className="min-h-[48px] px-6 py-2.5 rounded-xl bg-[#db2777] hover:bg-[#be185d] text-sm font-semibold text-white flex items-center gap-2 shadow-lg"
          >
            <span className="material-symbols-outlined text-[18px]">save</span>
            <span>Guardar Expediente</span>
          </button>
        </div>
      </div>
    </form>
  );
};
