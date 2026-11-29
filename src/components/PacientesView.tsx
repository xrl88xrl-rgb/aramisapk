import React, { useMemo, useState } from 'react';
import { PacienteRecord, UserRole } from '../types/clinical';
import { calcularRiesgoRecidiva } from '../utils/recurrenceRisk';

interface PacientesViewProps {
  pacientes: PacienteRecord[];
  rol: UserRole;
  onVerDetalle: (id: number) => void;
  onNuevoPaciente: () => void;
  onEditarPaciente: (id: number) => void;
  onEliminarPaciente: (id: number) => void;
  onRefresh: () => void;
}

type FiltroStage = 'todos' | 'T1' | 'T2' | 'T3' | 'alto_riesgo';

export const PacientesView: React.FC<PacientesViewProps> = ({
  pacientes,
  rol,
  onVerDetalle,
  onNuevoPaciente,
  onEditarPaciente,
  onEliminarPaciente,
  onRefresh,
}) => {
  const [search, setSearch] = useState('');
  const [filtro, setFiltro] = useState<FiltroStage>('todos');
  const [refreshing, setRefreshing] = useState(false);
  const [confirmDelete, setConfirmDelete] = useState<PacienteRecord | null>(null);

  const esAdmin = rol === 'Administrador';

  const pacientesConRiesgo = useMemo(
    () =>
      pacientes.map((p) => ({
        paciente: p,
        riesgo: calcularRiesgoRecidiva(p),
      })),
    [pacientes]
  );

  const filtrados = useMemo(() => {
    const q = search.trim().toLowerCase();
    return pacientesConRiesgo.filter(({ paciente: p, riesgo }) => {
      if (filtro === 'T1' && p.estadio_t !== 'T1') return false;
      if (filtro === 'T2' && p.estadio_t !== 'T2') return false;
      if (filtro === 'T3' && p.estadio_t !== 'T3') return false;
      if (filtro === 'alto_riesgo' && riesgo.categoria !== 'Alto' && riesgo.categoria !== 'Muy alto') {
        return false;
      }
      if (!q) return true;
      const campos = [
        String(p.id),
        `${p.nombre} ${p.apellidos}`,
        p.edad ? String(p.edad) : '',
        p.edad_cat ?? '',
        p.mama_afectada,
        p.cuadrante_afectado,
        p.estadio_t ?? '',
        p.subtipo_molecular,
        p.estado_vital,
        p.recidiva_tumoral,
        p.cirujano,
      ];
      return campos.some((c) => c.toLowerCase().includes(q));
    });
  }, [pacientesConRiesgo, search, filtro]);

  const totalRecidiva = pacientes.filter((p) => p.recidiva_tumoral === 'Sí').length;
  const totalAltoRiesgo = pacientesConRiesgo.filter(
    ({ riesgo }) => riesgo.categoria === 'Alto' || riesgo.categoria === 'Muy alto'
  ).length;

  const triggerRefresh = () => {
    setRefreshing(true);
    onRefresh();
    window.setTimeout(() => setRefreshing(false), 450);
  };

  return (
    <div className="flex flex-col gap-6 pb-20">
      {/* KPI Bento Grid */}
      <section className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-[#192028] border border-[#41484c]/30 rounded-xl p-4 flex flex-col justify-between">
          <div className="flex items-center justify-between text-xs text-[#c1c7cc]">
            <span>Total Cohorte</span>
            <span className="material-symbols-outlined text-[18px] text-[#81d1f0]">groups</span>
          </div>
          <div className="mt-2 flex items-baseline gap-2">
            <span className="font-display text-3xl font-bold text-[#dce3ed] tabular-nums">
              {pacientes.length}
            </span>
            <span className="text-xs text-[#a7cce1]">registros</span>
          </div>
          <span className="text-xs text-[#8b9196] mt-1">Expedientes validados</span>
        </div>

        <div className="bg-[#192028] border border-[#41484c]/30 rounded-xl p-4 flex flex-col justify-between">
          <div className="flex items-center justify-between text-xs text-[#c1c7cc]">
            <span>Alto / Muy Alto Riesgo</span>
            <span className="material-symbols-outlined text-[18px] text-[#ffb1c3]">analytics</span>
          </div>
          <div className="mt-2 flex items-baseline gap-2">
            <span className="font-display text-3xl font-bold text-[#ffb1c3] tabular-nums">
              {totalAltoRiesgo}
            </span>
            <span className="text-xs text-[#c1c7cc]">NPI + HR</span>
          </div>
          <span className="text-xs text-[#8b9196] mt-1">Prioridad comité</span>
        </div>

        <div className="bg-[#192028] border border-[#41484c]/30 rounded-xl p-4 flex flex-col justify-between">
          <div className="flex items-center justify-between text-xs text-[#c1c7cc]">
            <span>Recidiva Documentada</span>
            <span className="material-symbols-outlined text-[18px] text-[#ffb4ab]">warning</span>
          </div>
          <div className="mt-2 flex items-baseline gap-2">
            <span className="font-display text-3xl font-bold text-[#ffb4ab] tabular-nums">
              {totalRecidiva}
            </span>
            <span className="text-xs text-[#ffb4ab]">casos</span>
          </div>
          <span className="text-xs text-[#8b9196] mt-1">Seguimiento activo</span>
        </div>
      </section>

      {/* Búsqueda y filtros */}
      <section className="flex flex-col gap-3">
        <div className="flex items-center gap-3">
          <div className="flex-1 flex items-center bg-[#242b32] border border-[#41484c]/40 rounded-xl px-4 h-12 focus-within:border-[#db2777] transition-colors">
            <span className="material-symbols-outlined text-[#8b9196] text-[20px] mr-2">
              search
            </span>
            <input
              type="search"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Buscar por nombre, edad, mama, estadio T, subtipo o estado vital..."
              className="w-full bg-transparent text-sm text-[#dce3ed] placeholder:text-[#8b9196] focus:outline-none"
            />
          </div>
          <button
            type="button"
            onClick={triggerRefresh}
            aria-label="Actualizar lista de pacientes"
            className="min-w-[48px] min-h-[48px] px-3 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-[#a7cce1] flex items-center justify-center gap-1.5 text-xs font-medium transition-colors shrink-0"
          >
            <span
              className={`material-symbols-outlined text-[20px] ${
                refreshing ? 'animate-spin' : ''
              }`}
            >
              refresh
            </span>
            <span className="hidden sm:inline">Actualizar</span>
          </button>
        </div>

        <div className="flex items-center gap-2 overflow-x-auto pb-1">
          {[
            { id: 'todos', label: 'Todos' },
            { id: 'T1', label: 'Estadio T1' },
            { id: 'T2', label: 'Estadio T2' },
            { id: 'T3', label: 'Estadio T3' },
            { id: 'alto_riesgo', label: 'Alto Riesgo' },
          ].map((tab) => {
            const active = filtro === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setFiltro(tab.id as FiltroStage)}
                className={`min-h-[40px] px-4 py-2 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap shrink-0 ${
                  active
                    ? 'bg-[#db2777] text-white'
                    : 'bg-[#192028] text-[#c1c7cc] hover:bg-[#242b32] hover:text-white'
                }`}
              >
                {tab.label}
              </button>
            );
          })}
        </div>
      </section>

      {/* Lista de pacientes */}
      {filtrados.length === 0 ? (
        <div className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-10 text-center flex flex-col items-center gap-3">
          <span className="material-symbols-outlined text-4xl text-[#8b9196]">folder_off</span>
          <h3 className="font-display text-lg font-semibold text-[#dce3ed]">
            No se encontraron expedientes
          </h3>
          <p className="text-sm text-[#8b9196] max-w-md">
            Ajuste el criterio de búsqueda o agregue un nuevo registro clínico de mama.
          </p>
        </div>
      ) : (
        <section className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {filtrados.map(({ paciente: p, riesgo }) => {
            const initials = `${p.nombre.charAt(0)}${p.apellidos.charAt(0)}`.toUpperCase();
            return (
              <article
                key={p.id}
                className="bg-[#192028] border border-[#41484c]/30 hover:border-[#81d1f0]/40 rounded-2xl p-5 flex flex-col gap-4 transition-colors"
              >
                <div className="flex items-start justify-between gap-3">
                  <div className="flex items-center gap-3 min-w-0">
                    <div className="w-11 h-11 rounded-xl bg-[#9d174d]/40 text-[#ffb1c3] flex items-center justify-center font-display font-bold text-sm shrink-0">
                      {initials}
                    </div>
                    <div className="min-w-0">
                      <button
                        type="button"
                        onClick={() => onVerDetalle(p.id)}
                        className="font-display text-base font-semibold text-[#dce3ed] hover:text-[#ffb1c3] text-left truncate block w-full"
                      >
                        {p.nombre} {p.apellidos}
                      </button>
                      <div className="flex flex-wrap items-center gap-1.5 text-xs text-[#8b9196] mt-0.5">
                        <span className="tabular-nums">ID #{p.id}</span>
                        <span aria-hidden="true">·</span>
                        <span className="tabular-nums">{p.edad ?? '-'} años</span>
                        <span aria-hidden="true">·</span>
                        <span>{p.cirujano || 'Sin cirujano'}</span>
                      </div>
                    </div>
                  </div>
                  <div className="text-right shrink-0">
                    <div className="text-xs font-semibold text-[#ffb1c3] tabular-nums">
                      {riesgo.riesgoPorcentaje !== null
                        ? `${riesgo.riesgoPorcentaje.toFixed(1)}%`
                        : 'N/D'}
                    </div>
                    <div className="text-[11px] text-[#8b9196]">{riesgo.categoria}</div>
                  </div>
                </div>

                {/* Datos clínicos resumidos */}
                <div className="bg-[#080f16] rounded-xl p-3 grid grid-cols-3 gap-2 text-center">
                  <div>
                    <div className="text-[11px] text-[#8b9196]">Mama / Cuadrante</div>
                    <div className="text-xs font-medium text-[#dce3ed] truncate mt-0.5">
                      {p.mama_afectada} · {p.cuadrante_afectado}
                    </div>
                  </div>
                  <div>
                    <div className="text-[11px] text-[#8b9196]">Estadio T / US</div>
                    <div className="text-xs font-mono font-semibold text-[#81d1f0] tabular-nums mt-0.5">
                      {p.estadio_t ?? '-'} {p.tamano_t ? `(${p.tamano_t} cm)` : ''}
                    </div>
                  </div>
                  <div>
                    <div className="text-[11px] text-[#8b9196]">Vital / Recidiva</div>
                    <div
                      className={`text-xs font-medium mt-0.5 ${
                        p.recidiva_tumoral === 'Sí' ? 'text-[#ffb4ab]' : 'text-[#a7cce1]'
                      }`}
                    >
                      {p.estado_vital || '-'} · {p.recidiva_tumoral || '-'}
                    </div>
                  </div>
                </div>

                {/* Metadatos IHQ sin cápsulas + acciones */}
                <div className="flex items-center justify-between gap-2 pt-1">
                  <div className="text-xs text-[#c1c7cc] truncate tabular-nums">
                    <span>{p.subtipo_molecular || 'Subtipo N/D'}</span>
                    <span aria-hidden="true"> · </span>
                    <span>HER2 {p.her2_score || '-'}</span>
                    <span aria-hidden="true"> · </span>
                    <span>Ki67 {p.ki67 ?? '-'}%</span>
                  </div>

                  <div className="flex items-center gap-1 shrink-0">
                    {esAdmin && (
                      <>
                        <button
                          type="button"
                          onClick={() => onEditarPaciente(p.id)}
                          aria-label={`Editar a ${p.nombre} ${p.apellidos}`}
                          className="min-w-[44px] min-h-[44px] rounded-lg hover:bg-[#242b32] text-[#81d1f0] flex items-center justify-center transition-colors"
                        >
                          <span className="material-symbols-outlined text-[19px]">edit</span>
                        </button>
                        <button
                          type="button"
                          onClick={() => setConfirmDelete(p)}
                          aria-label={`Eliminar a ${p.nombre} ${p.apellidos}`}
                          className="min-w-[44px] min-h-[44px] rounded-lg hover:bg-[#93000a]/40 text-[#ffb4ab] flex items-center justify-center transition-colors"
                        >
                          <span className="material-symbols-outlined text-[19px]">delete</span>
                        </button>
                      </>
                    )}
                    <button
                      type="button"
                      onClick={() => onVerDetalle(p.id)}
                      className="min-h-[44px] px-3 py-2 rounded-lg bg-[#242b32] hover:bg-[#2e353d] text-[#a7cce1] text-xs font-semibold flex items-center gap-1 transition-colors whitespace-nowrap shrink-0"
                    >
                      <span>Ficha</span>
                      <span className="material-symbols-outlined text-[16px]">chevron_right</span>
                    </button>
                  </div>
                </div>
              </article>
            );
          })}
        </section>
      )}

      {/* FAB Agregar paciente */}
      <div className="fixed bottom-20 lg:bottom-8 right-5 z-30 no-print">
        <button
          type="button"
          onClick={onNuevoPaciente}
          className="min-h-[52px] px-5 py-3 rounded-2xl bg-[#db2777] hover:bg-[#be185d] text-white font-display text-sm font-semibold shadow-xl flex items-center gap-2 transition-transform active:scale-95"
        >
          <span className="material-symbols-outlined text-[22px]">add</span>
          <span>Agregar paciente</span>
        </button>
      </div>

      {/* Modal de confirmación de eliminación (Solo Administrador) */}
      {confirmDelete && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4"
        >
          <div className="w-full max-w-md bg-[#192028] border border-[#41484c]/50 rounded-2xl p-6 flex flex-col gap-4 shadow-2xl">
            <h3 className="font-display text-lg font-bold text-[#dce3ed]">
              Confirmar eliminación
            </h3>
            <p className="text-sm text-[#c1c7cc]">
              ¿Desea eliminar permanentemente el expediente de{' '}
              <strong className="text-white">
                {confirmDelete.nombre} {confirmDelete.apellidos}
              </strong>
              ? Esta acción no se puede deshacer.
            </p>
            <div className="flex items-center justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => setConfirmDelete(null)}
                className="min-h-[44px] px-4 py-2 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-sm font-medium text-[#dce3ed]"
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={() => {
                  onEliminarPaciente(confirmDelete.id);
                  setConfirmDelete(null);
                }}
                className="min-h-[44px] px-4 py-2 rounded-xl bg-[#93000a] hover:bg-[#b91c1c] text-sm font-semibold text-white"
              >
                Eliminar registro
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
