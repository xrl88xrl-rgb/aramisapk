import React, { useMemo, useState } from 'react';
import { PacienteRecord } from '../types/clinical';
import {
  calcularRiesgoRecidiva,
  CategoriaRiesgo,
  DESCARGO_CLINICO,
  ResultadoRiesgo,
} from '../utils/recurrenceRisk';

interface RiesgoRecidivaViewProps {
  pacientes: PacienteRecord[];
  onAbrirCalculo: (res: ResultadoRiesgo) => void;
}

const CATEGORIAS_ORDEN: CategoriaRiesgo[] = [
  'Muy alto',
  'Alto',
  'Intermedio',
  'Bajo',
  'Datos insuficientes',
];

const COLOR_MAP: Record<CategoriaRiesgo, { bar: string; text: string }> = {
  'Muy alto': { bar: 'bg-[#ff6b8b]', text: 'text-[#ff6b8b]' },
  Alto: { bar: 'bg-[#db2777]', text: 'text-[#ffb1c3]' },
  Intermedio: { bar: 'bg-[#f59e0b]', text: 'text-[#fbbf24]' },
  Bajo: { bar: 'bg-[#81d1f0]', text: 'text-[#81d1f0]' },
  'Datos insuficientes': { bar: 'bg-[#8b9196]', text: 'text-[#8b9196]' },
};

export const RiesgoRecidivaView: React.FC<RiesgoRecidivaViewProps> = ({
  pacientes,
  onAbrirCalculo,
}) => {
  const [filtroCat, setFiltroCat] = useState<CategoriaRiesgo | null>(null);
  const [exportMsg, setExportMsg] = useState<string | null>(null);

  const resultados = useMemo(() => {
    const ordenPrioridad: Record<CategoriaRiesgo, number> = {
      'Muy alto': 0,
      Alto: 1,
      Intermedio: 2,
      Bajo: 3,
      'Datos insuficientes': 4,
    };
    return pacientes
      .map(calcularRiesgoRecidiva)
      .sort((a, b) => {
        const diff = ordenPrioridad[a.categoria] - ordenPrioridad[b.categoria];
        if (diff !== 0) return diff;
        return (b.riesgoPorcentaje ?? -1) - (a.riesgoPorcentaje ?? -1);
      });
  }, [pacientes]);

  const conteos = useMemo(() => {
    const map: Record<CategoriaRiesgo, number> = {
      'Muy alto': 0,
      Alto: 0,
      Intermedio: 0,
      Bajo: 0,
      'Datos insuficientes': 0,
    };
    for (const r of resultados) map[r.categoria]++;
    return map;
  }, [resultados]);

  const filtrados = useMemo(
    () => (filtroCat ? resultados.filter((r) => r.categoria === filtroCat) : resultados),
    [resultados, filtroCat]
  );

  const subtipoBreakdown = useMemo(() => {
    const counts: Record<string, number> = {};
    for (const r of resultados) {
      const key = r.subtipoUsado ?? 'No determinado';
      counts[key] = (counts[key] ?? 0) + 1;
    }
    return Object.entries(counts).sort((a, b) => b[1] - a[1]);
  }, [resultados]);

  const handleExportCsv = () => {
    const headers = [
      'ID_Anonimo',
      'Edad_Cat',
      'Estadio_T',
      'Subtipo',
      'NPI',
      'Grupo_NPI',
      'Riesgo_10A_Pct',
      'Categoria_Riesgo',
    ];
    const rows = resultados.map((r) => {
      const p = pacientes.find((x) => x.id === r.pacienteId);
      return [
        `PAC-${r.pacienteId}`,
        p?.edad_cat ?? '',
        p?.estadio_t ?? '',
        r.subtipoUsado ?? 'No determinado',
        r.npi !== null ? r.npi.toFixed(2) : '',
        r.grupoNpi ?? '',
        r.riesgoPorcentaje !== null ? r.riesgoPorcentaje.toFixed(1) : '',
        r.categoria,
      ].join(',');
    });
    const csv = [headers.join(','), ...rows].join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'riesgo_recidiva_cohorte_anonimizado.csv';
    link.click();
    URL.revokeObjectURL(url);
    setExportMsg('Dataset anonimizado exportado en formato CSV.');
    window.setTimeout(() => setExportMsg(null), 3000);
  };

  return (
    <div className="flex flex-col gap-6 pb-20">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="font-display text-xl font-bold text-[#dce3ed]">
            Riesgo de Recidiva a 10 Años y Analítica
          </h2>
          <p className="text-xs text-[#8b9196]">{DESCARGO_CLINICO}</p>
        </div>
        <button
          type="button"
          onClick={handleExportCsv}
          className="min-h-[44px] px-4 py-2 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-xs font-semibold text-[#81d1f0] flex items-center gap-2"
        >
          <span className="material-symbols-outlined text-[18px]">table_view</span>
          <span>Exportar CSV Anonimizado</span>
        </button>
      </div>

      {exportMsg && (
        <div className="rounded-xl bg-[#083344] text-[#c2e8fe] px-4 py-2.5 text-xs font-medium">
          {exportMsg}
        </div>
      )}

      {/* Gráfico por categorías + Subtipos moleculares */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        <section className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-4">
          <div className="flex items-center justify-between">
            <h3 className="font-display text-base font-semibold text-[#dce3ed]">
              Estratificación por Categoría (N={resultados.length})
            </h3>
            {filtroCat && (
              <button
                type="button"
                onClick={() => setFiltroCat(null)}
                className="text-xs text-[#81d1f0] hover:underline"
              >
                Limpiar filtro
              </button>
            )}
          </div>

          <div className="flex flex-col gap-2.5">
            {CATEGORIAS_ORDEN.map((cat) => {
              const count = conteos[cat];
              const pct = resultados.length > 0 ? (count / resultados.length) * 100 : 0;
              const active = filtroCat === cat;
              const style = COLOR_MAP[cat];
              return (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setFiltroCat((prev) => (prev === cat ? null : cat))}
                  className={`w-full text-left p-2.5 rounded-xl transition-colors ${
                    active ? 'bg-[#242b32]' : 'hover:bg-[#151c24]'
                  }`}
                >
                  <div className="flex items-center justify-between text-xs mb-1.5">
                    <span className="font-medium text-[#dce3ed]">{cat}</span>
                    <span className={`font-semibold tabular-nums ${style.text}`}>
                      {count} casos ({pct.toFixed(0)}%)
                    </span>
                  </div>
                  <div className="w-full h-2.5 rounded-full bg-[#080f16] overflow-hidden">
                    <div
                      className={`h-full rounded-full transition-all duration-300 ${style.bar}`}
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                </button>
              );
            })}
          </div>
        </section>

        <section className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-4">
          <h3 className="font-display text-base font-semibold text-[#dce3ed]">
            Distribución por Subtipo Molecular
          </h3>
          <div className="flex flex-col gap-2">
            {subtipoBreakdown.map(([subtipo, count]) => {
              const pct = resultados.length > 0 ? (count / resultados.length) * 100 : 0;
              return (
                <div
                  key={subtipo}
                  className="bg-[#080f16] rounded-xl px-4 py-3 flex items-center justify-between"
                >
                  <span className="text-sm text-[#dce3ed]">{subtipo}</span>
                  <span className="text-xs font-mono text-[#81d1f0] tabular-nums">
                    {count} ptes · {pct.toFixed(0)}%
                  </span>
                </div>
              );
            })}
          </div>
        </section>
      </div>

      {/* Lista ordenada por riesgo */}
      <section className="flex flex-col gap-3">
        <h3 className="font-display text-base font-semibold text-[#dce3ed]">
          Cohorte Ordenada por Riesgo Estimado
        </h3>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
          {filtrados.map((r) => {
            const style = COLOR_MAP[r.categoria];
            return (
              <button
                key={r.pacienteId}
                type="button"
                onClick={() => onAbrirCalculo(r)}
                className="text-left bg-[#192028] hover:bg-[#242b32] border border-[#41484c]/30 rounded-2xl p-4 flex items-center justify-between gap-4 transition-colors"
              >
                <div className="min-w-0">
                  <div className="font-display text-base font-semibold text-[#dce3ed] truncate">
                    {r.nombreCompleto}
                  </div>
                  <div className="text-xs text-[#8b9196] mt-0.5 tabular-nums">
                    {r.npi !== null
                      ? `NPI ${r.npi.toFixed(2)} (${r.grupoNpi}) · ${r.subtipoUsado ?? 'Subtipo N/D'}`
                      : `Faltan ${r.datosFaltantes.length} parámetros clínicos`}
                  </div>
                </div>
                <div className="text-right shrink-0">
                  <div className={`font-display text-xl font-bold tabular-nums ${style.text}`}>
                    {r.riesgoPorcentaje !== null ? `${r.riesgoPorcentaje.toFixed(1)}%` : 'N/D'}
                  </div>
                  <div className="text-xs text-[#c1c7cc]">{r.categoria}</div>
                </div>
              </button>
            );
          })}
        </div>
      </section>
    </div>
  );
};

export const DetalleCalculoModal: React.FC<{
  resultado: ResultadoRiesgo;
  onClose: () => void;
}> = ({ resultado, onClose }) => (
  <div
    role="dialog"
    aria-modal="true"
    className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4"
  >
    <div className="w-full max-w-lg max-h-[88vh] overflow-y-auto bg-[#192028] border border-[#41484c]/50 rounded-2xl p-6 flex flex-col gap-4 shadow-2xl">
      <div className="flex items-start justify-between gap-3">
        <div>
          <h3 className="font-display text-lg font-bold text-[#dce3ed]">
            Detalle del Cálculo NPI + HR
          </h3>
          <p className="text-xs text-[#8b9196]">{resultado.nombreCompleto}</p>
        </div>
        <button
          type="button"
          onClick={onClose}
          aria-label="Cerrar detalle de cálculo"
          className="min-w-[44px] min-h-[44px] rounded-lg hover:bg-[#242b32] text-[#c1c7cc] flex items-center justify-center"
        >
          <span className="material-symbols-outlined">close</span>
        </button>
      </div>

      <div className="bg-[#080f16] rounded-xl p-4 grid grid-cols-2 gap-3 text-sm tabular-nums">
        <div>
          <span className="text-xs text-[#8b9196] block">Categoría</span>
          <span className="font-display font-bold text-[#ffb1c3]">{resultado.categoria}</span>
        </div>
        <div>
          <span className="text-xs text-[#8b9196] block">Riesgo 10 años</span>
          <span className="font-display font-bold text-[#dce3ed]">
            {resultado.riesgoPorcentaje !== null
              ? `${resultado.riesgoPorcentaje.toFixed(1)}%`
              : 'Datos insuficientes'}
          </span>
        </div>
        <div>
          <span className="text-xs text-[#8b9196] block">NPI / Grupo</span>
          <span className="text-[#81d1f0] font-mono">
            {resultado.npi !== null
              ? `${resultado.npi.toFixed(2)} (${resultado.grupoNpi})`
              : 'No calculable'}
          </span>
        </div>
        <div>
          <span className="text-xs text-[#8b9196] block">Riesgo base NPI</span>
          <span className="text-[#dce3ed] font-mono">
            {resultado.riesgoBase10Anios !== null
              ? `${resultado.riesgoBase10Anios.toFixed(1)}%`
              : '—'}
          </span>
        </div>
        <div>
          <span className="text-xs text-[#8b9196] block">Componentes NPI</span>
          <span className="text-xs text-[#c1c7cc]">
            T={resultado.tamanoUsadoCm?.toFixed(2) ?? '-'}cm · N={resultado.estadioGanglionar ?? '-'} · G=
            {resultado.gradoHistologicoUsado ?? '-'}
            {resultado.gradoFueDerivado ? ' (deriv.)' : ''}
          </span>
        </div>
        <div>
          <span className="text-xs text-[#8b9196] block">Multiplicador HR</span>
          <span className="text-[#dce3ed] font-mono">
            {resultado.multiplicadorAplicado.toFixed(2)}x (sin tope:{' '}
            {resultado.multiplicadorSinTope.toFixed(2)}x)
          </span>
        </div>
      </div>

      {resultado.factoresHr.length > 0 && (
        <div className="flex flex-col gap-1.5">
          <h4 className="text-xs font-semibold text-[#81d1f0]">Factores con Hazard Ratio</h4>
          {resultado.factoresHr.map((f) => (
            <div
              key={f.nombre}
              className="flex items-center justify-between text-xs bg-[#151c24] rounded-lg px-3 py-2"
            >
              <span className="text-[#dce3ed]">
                {f.nombre} ({f.detalle})
              </span>
              <span className="font-mono font-semibold text-[#ffb1c3] tabular-nums">
                HR {f.hr}
              </span>
            </div>
          ))}
        </div>
      )}

      {resultado.datosFaltantes.length > 0 && (
        <div className="rounded-xl bg-[#93000a]/40 p-3 flex flex-col gap-1">
          <h4 className="text-xs font-semibold text-[#ffb4ab]">Datos faltantes requeridos</h4>
          {resultado.datosFaltantes.map((item) => (
            <span key={item} className="text-xs text-[#ffdad6]">
              • {item}
            </span>
          ))}
        </div>
      )}

      {resultado.advertencias.length > 0 && (
        <div className="rounded-xl bg-[#083344]/60 p-3 flex flex-col gap-1">
          <h4 className="text-xs font-semibold text-[#81d1f0]">Advertencias clínicas</h4>
          {resultado.advertencias.map((adv) => (
            <span key={adv} className="text-xs text-[#c2e8fe]">
              • {adv}
            </span>
          ))}
        </div>
      )}

      <p className="text-xs text-[#8b9196]">{resultado.descargo}</p>
    </div>
  </div>
);
