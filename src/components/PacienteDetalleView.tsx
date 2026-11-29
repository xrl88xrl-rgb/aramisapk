import React, { useMemo, useState } from 'react';
import { PacienteRecord, UserRole } from '../types/clinical';
import { calcularRiesgoRecidiva, ResultadoRiesgo } from '../utils/recurrenceRisk';

interface PacienteDetalleViewProps {
  paciente: PacienteRecord;
  rol: UserRole;
  onVolver: () => void;
  onEditar: (id: number) => void;
  onVerCalculoRiesgo: (res: ResultadoRiesgo) => void;
}

const CollapsibleSection: React.FC<{
  title: string;
  defaultOpen?: boolean;
  children: React.ReactNode;
}> = ({ title, defaultOpen = false, children }) => {
  const [open, setOpen] = useState(defaultOpen);
  return (
    <section className="bg-[#192028] border border-[#41484c]/30 rounded-2xl overflow-hidden">
      <button
        type="button"
        onClick={() => setOpen((o) => !o)}
        className="w-full min-h-[52px] px-5 py-3 flex items-center justify-between text-left hover:bg-[#242b32]/60 transition-colors"
      >
        <span className="font-display text-sm font-semibold text-[#81d1f0]">{title}</span>
        <span className="material-symbols-outlined text-[#c1c7cc] text-[20px]">
          {open ? 'expand_less' : 'expand_more'}
        </span>
      </button>
      {open && (
        <div className="px-5 pb-5 pt-2 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 border-t border-[#41484c]/20">
          {children}
        </div>
      )}
    </section>
  );
};

const FieldItem: React.FC<{ label: string; value: string | number | null | undefined }> = ({
  label,
  value,
}) => (
  <div className="flex flex-col gap-0.5">
    <span className="text-xs text-[#8b9196]">{label}</span>
    <span className="text-sm text-[#dce3ed] tabular-nums">
      {value !== null && value !== undefined && String(value).trim() !== ''
        ? String(value)
        : 'No registrado'}
    </span>
  </div>
);

export const PacienteDetalleView: React.FC<PacienteDetalleViewProps> = ({
  paciente,
  rol,
  onVolver,
  onEditar,
  onVerCalculoRiesgo,
}) => {
  const [shareToast, setShareToast] = useState<string | null>(null);
  const riesgo = useMemo(() => calcularRiesgoRecidiva(paciente), [paciente]);

  const pct = riesgo.riesgoPorcentaje ?? 0;
  // Semicírculo SVG: longitud de arco aproximada pi*80 = 251.3
  const arcLen = 251.3;
  const activeLen = Math.max(0, Math.min(arcLen, (pct / 100) * arcLen));

  const handleCompartir = async () => {
    const resumen = [
      `REGISTRO DE TUMORES DE MAMA — FICHA CLÍNICA`,
      `Paciente: ${paciente.nombre} ${paciente.apellidos} (ID #${paciente.id})`,
      `Edad: ${paciente.edad ?? '-'} años (${paciente.edad_cat ?? '-'}) | Mama: ${paciente.mama_afectada} (${paciente.cuadrante_afectado})`,
      `Estadio US: ${paciente.estadio_t ?? '-'} (${paciente.tamano_t ?? '-'} cm) | Patológico: ${paciente.pt_estadio ?? '-'} (${paciente.pt_tamano_mm ?? '-'} mm)`,
      `IHQ: RE ${paciente.re ?? '-'}% · RP ${paciente.rp ?? '-'}% · HER2 ${paciente.her2_score || '-'} · Ki67 ${paciente.ki67 ?? '-'}% · ${paciente.subtipo_molecular || '-'}`,
      `Riesgo 10 años: ${riesgo.categoria} (${riesgo.riesgoPorcentaje !== null ? `${riesgo.riesgoPorcentaje.toFixed(1)}%` : 'N/D'})`,
      riesgo.descargo,
    ].join('\n');

    if (navigator.share) {
      try {
        await navigator.share({
          title: `Ficha Clínica - ${paciente.nombre} ${paciente.apellidos}`,
          text: resumen,
        });
        return;
      } catch {
        // Fallback a portapapeles
      }
    }
    await navigator.clipboard.writeText(resumen);
    setShareToast('Resumen clínico copiado al portapapeles.');
    window.setTimeout(() => setShareToast(null), 3000);
  };

  return (
    <div className="flex flex-col gap-5 pb-20">
      {/* Barra superior de acciones */}
      <div className="flex flex-wrap items-center justify-between gap-3 no-print">
        <button
          type="button"
          onClick={onVolver}
          className="min-h-[44px] px-3 py-2 rounded-xl bg-[#192028] hover:bg-[#242b32] text-sm text-[#dce3ed] flex items-center gap-1.5"
        >
          <span className="material-symbols-outlined text-[20px]">arrow_back</span>
          <span>Volver a Pacientes</span>
        </button>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => window.print()}
            className="min-h-[44px] px-4 py-2 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-xs font-semibold text-[#81d1f0] flex items-center gap-1.5"
          >
            <span className="material-symbols-outlined text-[18px]">picture_as_pdf</span>
            <span>Exportar PDF</span>
          </button>
          <button
            type="button"
            onClick={handleCompartir}
            className="min-h-[44px] px-4 py-2 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-xs font-semibold text-[#dce3ed] flex items-center gap-1.5"
          >
            <span className="material-symbols-outlined text-[18px]">share</span>
            <span>Compartir</span>
          </button>
          {rol === 'Administrador' && (
            <button
              type="button"
              onClick={() => onEditar(paciente.id)}
              className="min-h-[44px] px-4 py-2 rounded-xl bg-[#db2777] hover:bg-[#be185d] text-xs font-semibold text-white flex items-center gap-1.5"
            >
              <span className="material-symbols-outlined text-[18px]">edit</span>
              <span>Editar</span>
            </button>
          )}
        </div>
      </div>

      {shareToast && (
        <div className="rounded-xl bg-[#083344] text-[#c2e8fe] px-4 py-2.5 text-xs font-medium">
          {shareToast}
        </div>
      )}

      {/* Cabecera clínica + Medidor semicircular de riesgo */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        <section className="lg:col-span-2 bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col justify-between gap-4">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div>
              <h2 className="font-display text-2xl font-bold text-[#dce3ed]">
                {paciente.nombre} {paciente.apellidos}
              </h2>
              <p className="text-xs text-[#8b9196] mt-1 tabular-nums">
                ID #{paciente.id} · Registro: {paciente.fecha_registro} · Cirujano:{' '}
                {paciente.cirujano || 'No asignado'}
              </p>
            </div>
            <span className="text-xs font-semibold text-[#ffb1c3] tabular-nums">
              {paciente.estado_vital || 'Estado vital N/D'} · Recidiva:{' '}
              {paciente.recidiva_tumoral || 'N/D'}
            </span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            <div className="bg-[#080f16] rounded-xl p-3">
              <span className="text-[11px] text-[#8b9196]">Edad / Categoría</span>
              <div className="font-display text-base font-bold text-[#dce3ed] tabular-nums mt-0.5">
                {paciente.edad ?? '-'} años · {paciente.edad_cat ?? '-'}
              </div>
            </div>
            <div className="bg-[#080f16] rounded-xl p-3">
              <span className="text-[11px] text-[#8b9196]">IMC (Solo lectura)</span>
              <div className="font-display text-base font-bold text-[#81d1f0] tabular-nums mt-0.5">
                {paciente.imc !== null ? `${paciente.imc} kg/m²` : 'N/D'}
              </div>
            </div>
            <div className="bg-[#080f16] rounded-xl p-3">
              <span className="text-[11px] text-[#8b9196]">Estadio US / pT</span>
              <div className="font-display text-base font-bold text-[#ffb1c3] tabular-nums mt-0.5">
                {paciente.estadio_t ?? '-'} / {paciente.pt_estadio ?? '-'}
              </div>
            </div>
            <div className="bg-[#080f16] rounded-xl p-3">
              <span className="text-[11px] text-[#8b9196]">Ganglios infiltrados</span>
              <div className="font-display text-base font-bold text-[#dce3ed] tabular-nums mt-0.5">
                {paciente.total_ganglios_infiltrados ?? 'Desc.'} /{' '}
                {paciente.total_ganglios_resecados ?? '-'}
              </div>
            </div>
          </div>
        </section>

        {/* Semicircular Gauge de Riesgo a 10 Años */}
        <section className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col items-center justify-between">
          <div className="w-full flex items-center justify-between">
            <h3 className="font-display text-sm font-semibold text-[#dce3ed]">
              Riesgo de Recidiva (10 años)
            </h3>
            <span className="text-xs text-[#81d1f0] font-mono">NPI + HR</span>
          </div>

          <div className="relative w-52 h-28 flex items-end justify-center my-2">
            <svg className="w-full h-full overflow-visible" viewBox="0 0 200 100">
              <path
                d="M 20 100 A 80 80 0 0 1 180 100"
                fill="none"
                stroke="#242b32"
                strokeLinecap="round"
                strokeWidth="16"
              />
              {riesgo.riesgoPorcentaje !== null && (
                <path
                  d="M 20 100 A 80 80 0 0 1 180 100"
                  fill="none"
                  stroke="#db2777"
                  strokeLinecap="round"
                  strokeWidth="16"
                  strokeDasharray={`${activeLen} ${arcLen}`}
                />
              )}
            </svg>
            <div className="absolute bottom-0 text-center">
              <div className="font-display text-2xl font-bold text-[#dce3ed] tabular-nums">
                {riesgo.riesgoPorcentaje !== null ? `${riesgo.riesgoPorcentaje.toFixed(1)}%` : 'N/D'}
              </div>
              <div className="text-xs font-semibold text-[#ffb1c3]">{riesgo.categoria}</div>
            </div>
          </div>

          <button
            type="button"
            onClick={() => onVerCalculoRiesgo(riesgo)}
            className="w-full min-h-[44px] px-3 py-2 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-xs font-semibold text-[#81d1f0] transition-colors"
          >
            Ver detalle del cálculo NPI
          </button>
          <p className="text-[11px] text-[#8b9196] text-center mt-2">{riesgo.descargo}</p>
        </section>
      </div>

      {/* Columnas generadas por BD */}
      <CollapsibleSection title="Columnas Calculadas por la Base de Datos (Solo Lectura)" defaultOpen>
        <FieldItem label="imc" value={paciente.imc ? `${paciente.imc} kg/m²` : null} />
        <FieldItem label="edad_cat" value={paciente.edad_cat} />
        <FieldItem label="tamano_t (US)" value={paciente.tamano_t ? `${paciente.tamano_t} cm` : null} />
        <FieldItem label="estadio_t (US)" value={paciente.estadio_t} />
        <FieldItem label="pt_estadio (Patológico)" value={paciente.pt_estadio} />
        <FieldItem label="fecha_registro" value={paciente.fecha_registro} />
      </CollapsibleSection>

      <CollapsibleSection title="1. Datos Generales" defaultOpen>
        <FieldItem label="Nombre" value={paciente.nombre} />
        <FieldItem label="Apellidos" value={paciente.apellidos} />
        <FieldItem label="Cirujano" value={paciente.cirujano} />
        <FieldItem label="Edad" value={paciente.edad ? `${paciente.edad} años` : null} />
        <FieldItem label="Peso (kg)" value={paciente.peso_kg} />
        <FieldItem label="Talla (cm)" value={paciente.talla_cm} />
        <FieldItem label="Menopausia" value={paciente.menopausia} />
        <FieldItem label="Antecedente familiar de CA" value={paciente.antecedente_familiar_ca} />
        <FieldItem label="Antecedentes" value={paciente.antecedentes} />
      </CollapsibleSection>

      <CollapsibleSection title="2. Clínica e Imagen">
        <FieldItem label="Mama afectada" value={paciente.mama_afectada} />
        <FieldItem label="Cuadrante afectado" value={paciente.cuadrante_afectado} />
        <FieldItem label="Multifocalidad" value={paciente.multifocalidad} />
        <FieldItem label="Estado ganglionar clínico" value={paciente.estado_ganglionar_clinico} />
        <FieldItem label="Invasión local clínica" value={paciente.invasion_local_clinica} />
        <FieldItem label="Neoadyuvancia" value={paciente.neoadyuvancia} />
        <FieldItem label="BI-RADS US" value={paciente.birads_us} />
        <FieldItem label="BI-RADS MX" value={paciente.birads_mx} />
        <FieldItem label="Calcificaciones MX" value={paciente.calcificaciones_mx} />
      </CollapsibleSection>

      <CollapsibleSection title="3. Ultrasonido Axilar y Tumoral">
        <FieldItem label="US axilar" value={paciente.us_axilar} />
        <FieldItem label="Ganglios sospechosos" value={paciente.us_ganglios_sospechosos} />
        <FieldItem label="Grosor cortical (mm)" value={paciente.us_grosor_cortical_mm} />
        <FieldItem label="Hilio graso" value={paciente.us_hilio_graso} />
        <FieldItem label="Diámetro corto (mm)" value={paciente.us_diametro_corto_mm} />
        <FieldItem label="Diámetro largo (mm)" value={paciente.us_diametro_largo_mm} />
        <FieldItem label="Forma del ganglio" value={paciente.us_forma_ganglio} />
        <FieldItem label="PAAF" value={paciente.paaf} />
        <FieldItem label="Trucut" value={paciente.trucut} />
        <FieldItem label="Descripción US" value={paciente.descripcion_us} />
      </CollapsibleSection>

      <CollapsibleSection title="4. Patología">
        <FieldItem label="Tipo histológico" value={paciente.tipo_histologico} />
        <FieldItem label="Grado histológico" value={paciente.grado_histologico} />
        <FieldItem label="Índice mitótico" value={paciente.indice_mitotico} />
        <FieldItem label="Pleomorfismo" value={paciente.pleomorfismo} />
        <FieldItem label="Necrosis tumoral" value={paciente.necrosis_tumoral} />
        <FieldItem label="Diferenciación glandular" value={paciente.diferenciacion_glandular} />
        <FieldItem label="Inflamación leucocitaria" value={paciente.inflamacion_leucocitaria} />
        <FieldItem label="pt_tamano_mm" value={paciente.pt_tamano_mm ? `${paciente.pt_tamano_mm} mm` : null} />
        <FieldItem label="Permeación linfática" value={paciente.permeacion_linfatica} />
        <FieldItem label="Permeación vascular" value={paciente.permeacion_vascular} />
        <FieldItem label="Invasión perineural" value={paciente.invasion_perineural} />
        <FieldItem label="Extensión extracapsular" value={paciente.extension_extracapsular} />
        <FieldItem label="Márgenes" value={paciente.margenes} />
      </CollapsibleSection>

      <CollapsibleSection title="5. Inmunohistoquímica">
        <FieldItem label="IHQ" value={paciente.ihq} />
        <FieldItem label="RE (%)" value={paciente.re} />
        <FieldItem label="RP (%)" value={paciente.rp} />
        <FieldItem label="HER2 Score" value={paciente.her2_score} />
        <FieldItem label="HER2 FISH" value={paciente.her2_fish} />
        <FieldItem label="Ki-67 (%)" value={paciente.ki67} />
        <FieldItem label="Subtipo molecular" value={paciente.subtipo_molecular} />
      </CollapsibleSection>

      <CollapsibleSection title="6. Cirugía, Ganglios y Evolución">
        <FieldItem label="Fecha cirugía" value={paciente.fecha_cirugia} />
        <FieldItem label="Técnica quirúrgica (tec_q)" value={paciente.tec_q} />
        <FieldItem label="Tipo cirugía mama" value={paciente.tipo_cirugia_mama} />
        <FieldItem label="BGC realizada" value={paciente.bgc_realizada} />
        <FieldItem label="Método BGC" value={paciente.bgc_metodo} />
        <FieldItem label="BGC extraídos / positivos" value={`${paciente.bgc_n_extraidos ?? '-'} / ${paciente.bgc_n_positivos ?? '-'}`} />
        <FieldItem label="BGC resultado intraop." value={paciente.bgc_intraop_resultado} />
        <FieldItem label="BGC tamaño metástasis" value={paciente.bgc_tamano_metastasis} />
        <FieldItem label="Ganglios palpables transop." value={paciente.ganglios_palpables_transop} />
        <FieldItem label="Linfadenectomía" value={paciente.linfadenectomia} />
        <FieldItem label="Método confirmación ganglionar" value={paciente.metodo_confirmacion_ganglionar} />
        <FieldItem label="Infiltración ganglionar axilar" value={paciente.infiltracion_ganglionar_axilar} />
        <FieldItem label="Total resecados / infiltrados" value={`${paciente.total_ganglios_resecados ?? '-'} / ${paciente.total_ganglios_infiltrados ?? 'Desc.'}`} />
        <FieldItem label="Tratamiento oncológico" value={paciente.tratamiento_oncologico} />
        <FieldItem label="Complicados / Detalle" value={`${paciente.complicados || '-'} · ${paciente.complicaciones || '-'}`} />
        <FieldItem label="Recidiva tumoral" value={paciente.recidiva_tumoral} />
        <FieldItem label="Estado vital" value={paciente.estado_vital} />
        <FieldItem label="Sobrevida (meses)" value={paciente.sobrevida} />
      </CollapsibleSection>
    </div>
  );
};
