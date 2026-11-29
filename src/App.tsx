import React, { useEffect, useState } from 'react';
import { AyudaDocView } from './components/AyudaDocView';
import { LoginView } from './components/LoginView';
import { PacienteDetalleView } from './components/PacienteDetalleView';
import { PacienteFormWizard } from './components/PacienteFormWizard';
import { PacientesView } from './components/PacientesView';
import { DetalleCalculoModal, RiesgoRecidivaView } from './components/RiesgoRecidivaView';
import { UsuariosView } from './components/UsuariosView';
import { INITIAL_PATIENTS, INITIAL_USERS } from './data/initialCohort';
import { AppUser, PacienteRecord, UserRole } from './types/clinical';
import { ResultadoRiesgo } from './utils/recurrenceRisk';

type RouteView =
  | { name: 'pacientes' }
  | { name: 'riesgo' }
  | { name: 'usuarios' }
  | { name: 'documentacion' }
  | { name: 'ayuda' }
  | { name: 'detalle'; id: number }
  | { name: 'form'; id?: number };

const INACTIVITY_TIMEOUT_MS = 5 * 60 * 1000;

export default function App() {
  const [users, setUsers] = useState<AppUser[]>(() => {
    try {
      const saved = localStorage.getItem('rtm_users_v1');
      return saved ? (JSON.parse(saved) as AppUser[]) : INITIAL_USERS;
    } catch {
      return INITIAL_USERS;
    }
  });

  const [pacientes, setPacientes] = useState<PacienteRecord[]>(() => {
    try {
      const saved = localStorage.getItem('rtm_patients_v1');
      return saved ? (JSON.parse(saved) as PacienteRecord[]) : INITIAL_PATIENTS;
    } catch {
      return INITIAL_PATIENTS;
    }
  });

  const [sessionUser, setSessionUser] = useState<AppUser | null>(() => {
    try {
      const saved = sessionStorage.getItem('rtm_session_v1');
      return saved ? (JSON.parse(saved) as AppUser) : null;
    } catch {
      return null;
    }
  });

  const [route, setRoute] = useState<RouteView>({ name: 'pacientes' });
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [calculoModal, setCalculoModal] = useState<ResultadoRiesgo | null>(null);
  const [lockedByInactivity, setLockedByInactivity] = useState(false);
  const [loginNotice, setLoginNotice] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);

  useEffect(() => {
    try {
      localStorage.setItem('rtm_users_v1', JSON.stringify(users));
    } catch {
      // Ignore storage quota errors
    }
  }, [users]);

  useEffect(() => {
    try {
      localStorage.setItem('rtm_patients_v1', JSON.stringify(pacientes));
    } catch {
      // Ignore storage quota errors
    }
  }, [pacientes]);

  // Monitor de inactividad de 5 minutos (datos clínicos sensibles)
  useEffect(() => {
    if (!sessionUser) return;
    let timer = window.setTimeout(() => setLockedByInactivity(true), INACTIVITY_TIMEOUT_MS);

    const resetTimer = () => {
      window.clearTimeout(timer);
      timer = window.setTimeout(() => setLockedByInactivity(true), INACTIVITY_TIMEOUT_MS);
    };

    const events = ['pointerdown', 'keydown', 'scroll'];
    events.forEach((ev) => window.addEventListener(ev, resetTimer, { passive: true }));
    return () => {
      window.clearTimeout(timer);
      events.forEach((ev) => window.removeEventListener(ev, resetTimer));
    };
  }, [sessionUser, lockedByInactivity]);

  const showToast = (msg: string) => {
    setToast(msg);
    window.setTimeout(() => setToast(null), 3200);
  };

  const handleLoginSuccess = (u: AppUser) => {
    const safeSession: AppUser = {
      id: u.id,
      usuario: u.usuario,
      nombre: u.nombre,
      rol: u.rol,
      creado: u.creado,
    };
    setSessionUser(safeSession);
    sessionStorage.setItem('rtm_session_v1', JSON.stringify(safeSession));
    setLockedByInactivity(false);
    setLoginNotice(null);
    setRoute({ name: 'pacientes' });
  };

  const handleLogout = (notice?: string) => {
    setSessionUser(null);
    sessionStorage.removeItem('rtm_session_v1');
    setLockedByInactivity(false);
    setDrawerOpen(false);
    if (notice) setLoginNotice(notice);
  };

  if (!sessionUser) {
    return (
      <LoginView
        users={users}
        noticeMessage={loginNotice}
        onLoginSuccess={handleLoginSuccess}
      />
    );
  }

  if (lockedByInactivity) {
    return (
      <div className="min-h-screen bg-[#0d141b] text-[#dce3ed] flex items-center justify-center p-6">
        <div className="w-full max-w-md bg-[#192028] border border-[#41484c]/40 rounded-2xl p-6 text-center flex flex-col items-center gap-4 shadow-2xl">
          <span className="material-symbols-outlined text-5xl text-[#db2777]">lock</span>
          <h1 className="font-display text-xl font-bold">Sesión bloqueada por inactividad</h1>
          <p className="text-sm text-[#c1c7cc]">
            La sesión de <strong>{sessionUser.nombre}</strong> se protegió tras 5 minutos sin
            actividad.
          </p>
          <button
            type="button"
            onClick={() => setLockedByInactivity(false)}
            className="w-full min-h-[48px] rounded-xl bg-[#db2777] hover:bg-[#be185d] text-white font-semibold text-sm flex items-center justify-center gap-2"
          >
            <span className="material-symbols-outlined text-[20px]">fingerprint</span>
            <span>Desbloquear sesión clínica</span>
          </button>
          <button
            type="button"
            onClick={() => handleLogout()}
            className="w-full min-h-[44px] rounded-xl bg-[#242b32] text-[#dce3ed] text-xs font-medium"
          >
            Cerrar sesión y volver al acceso
          </button>
        </div>
      </div>
    );
  }

  const esAdmin = sessionUser.rol === 'Administrador';

  const handleSavePaciente = (
    payload: Omit<PacienteRecord, 'id' | 'fecha_registro'> & { id?: number }
  ) => {
    if (payload.id) {
      if (!esAdmin) {
        showToast('Solo un Administrador puede editar registros existentes.');
        return;
      }
      setPacientes((prev) =>
        prev.map((p) =>
          p.id === payload.id
            ? {
                ...p,
                ...payload,
                id: p.id,
                fecha_registro: p.fecha_registro,
              }
            : p
        )
      );
      showToast('Expediente clínico actualizado correctamente.');
    } else {
      const nextId = Math.max(10000, ...pacientes.map((p) => p.id)) + 1;
      const nowStr = new Date().toISOString().slice(0, 19).replace('T', ' ');
      const nuevo: PacienteRecord = {
        ...payload,
        id: nextId,
        fecha_registro: nowStr,
      };
      setPacientes((prev) => [nuevo, ...prev]);
      showToast(`Paciente #${nextId} registrado en la base tumoral.`);
    }
    setRoute({ name: 'pacientes' });
  };

  const handleDeletePaciente = (id: number) => {
    if (!esAdmin) return;
    setPacientes((prev) => prev.filter((p) => p.id !== id));
    showToast('Registro eliminado de la cohorte.');
  };

  const handleSaveUser = (payload: {
    id?: number;
    usuario: string;
    nombre: string;
    password: string;
    rol: UserRole;
  }) => {
    if (payload.id) {
      setUsers((prev) =>
        prev.map((u) =>
          u.id === payload.id
            ? {
                ...u,
                usuario: payload.usuario,
                nombre: payload.nombre,
                rol: payload.rol,
                passwordHashOrPlain: payload.password
                  ? payload.password
                  : u.passwordHashOrPlain,
              }
            : u
        )
      );
    } else {
      const nextId = Math.max(0, ...users.map((u) => u.id)) + 1;
      const created: AppUser = {
        id: nextId,
        usuario: payload.usuario,
        nombre: payload.nombre,
        rol: payload.rol,
        passwordHashOrPlain: payload.password,
        creado: new Date().toISOString().slice(0, 19).replace('T', ' '),
      };
      setUsers((prev) => [...prev, created]);
    }
  };

  const handleDeleteUser = (id: number) => {
    setUsers((prev) => prev.filter((u) => u.id !== id));
  };

  type MainTabId = 'pacientes' | 'riesgo' | 'usuarios' | 'documentacion' | 'ayuda' | 'form';

  const navigateToTab = (tab: MainTabId) => {
    switch (tab) {
      case 'pacientes':
        setRoute({ name: 'pacientes' });
        break;
      case 'riesgo':
        setRoute({ name: 'riesgo' });
        break;
      case 'usuarios':
        setRoute({ name: 'usuarios' });
        break;
      case 'documentacion':
        setRoute({ name: 'documentacion' });
        break;
      case 'ayuda':
        setRoute({ name: 'ayuda' });
        break;
      case 'form':
        setRoute({ name: 'form' });
        break;
    }
  };

  const navItems: Array<{
    id: 'pacientes' | 'riesgo' | 'usuarios' | 'documentacion' | 'ayuda';
    label: string;
    icon: string;
    adminOnly?: boolean;
  }> = [
    { id: 'pacientes', label: 'Pacientes', icon: 'format_list_bulleted' },
    { id: 'riesgo', label: 'Riesgo de recidiva', icon: 'analytics' },
    { id: 'usuarios', label: 'Usuarios', icon: 'group', adminOnly: true },
    { id: 'documentacion', label: 'Documentación', icon: 'description' },
    { id: 'ayuda', label: 'Ayuda', icon: 'help' },
  ];

  const mobileTabs: Array<{
    id: 'pacientes' | 'form' | 'riesgo' | 'documentacion';
    label: string;
    icon: string;
  }> = [
    { id: 'pacientes', label: 'Pacientes', icon: 'format_list_bulleted' },
    { id: 'form', label: 'Nuevo', icon: 'add_circle' },
    { id: 'riesgo', label: 'Riesgo', icon: 'analytics' },
    { id: 'documentacion', label: 'Docs', icon: 'description' },
  ];

  const visibleNavItems = navItems.filter((item) => !item.adminOnly || esAdmin);

  const selectedPaciente =
    route.name === 'detalle' || (route.name === 'form' && route.id)
      ? pacientes.find((p) => p.id === route.id) ?? null
      : null;

  return (
    <div className="min-h-screen bg-[#0d141b] text-[#dce3ed] flex">
      {/* Sidebar Drawer en Escritorio (lg+) */}
      <aside className="hidden lg:flex lg:flex-col lg:w-64 lg:shrink-0 bg-[#151c24] border-r border-[#41484c]/30 p-4 justify-between sticky top-0 h-screen no-print">
        <div className="flex flex-col gap-6">
          <div className="flex items-center gap-3 px-2 pt-1">
            <img
              src="/src/assets/images/clinical_ribbon_emblem_1795975582668.jpg"
              alt="Logo Registro de Tumores"
              referrerPolicy="no-referrer"
              className="w-10 h-10 rounded-xl object-cover shrink-0"
            />
            <div className="min-w-0">
              <div className="font-display text-sm font-bold text-[#dce3ed] truncate">
                Tumores de Mama
              </div>
              <div className="text-xs text-[#ffb1c3] truncate">
                {sessionUser.nombre} · {sessionUser.rol}
              </div>
            </div>
          </div>

          <nav className="flex flex-col gap-1" aria-label="Navegación clínica principal">
            {visibleNavItems.map((item) => {
              const active = route.name === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => navigateToTab(item.id)}
                  className={`min-h-[48px] px-3.5 py-2.5 rounded-xl flex items-center gap-3 text-sm font-medium transition-colors whitespace-nowrap shrink-0 ${
                    active
                      ? 'bg-[#9d174d]/40 text-[#ffb1c3]'
                      : 'text-[#c1c7cc] hover:bg-[#192028] hover:text-white'
                  }`}
                >
                  <span className="material-symbols-outlined text-[20px]">{item.icon}</span>
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>
        </div>

        <button
          type="button"
          onClick={() => handleLogout()}
          className="min-h-[48px] px-3.5 py-2.5 rounded-xl flex items-center gap-3 text-sm font-medium text-[#ffb4ab] hover:bg-[#93000a]/30 transition-colors"
        >
          <span className="material-symbols-outlined text-[20px]">logout</span>
          <span>Cerrar sesión</span>
        </button>
      </aside>

      {/* Drawer móvil */}
      {drawerOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          <div
            className="fixed inset-0 bg-black/60 backdrop-blur-sm"
            onClick={() => setDrawerOpen(false)}
          />
          <aside className="relative w-72 max-w-[85vw] bg-[#151c24] h-full p-4 flex flex-col justify-between z-10 shadow-2xl">
            <div className="flex flex-col gap-5">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-3 min-w-0">
                  <img
                    src="/src/assets/images/clinical_ribbon_emblem_1795975582668.jpg"
                    alt="Emblema"
                    referrerPolicy="no-referrer"
                    className="w-10 h-10 rounded-xl object-cover shrink-0"
                  />
                  <div className="min-w-0">
                    <div className="font-display text-sm font-bold truncate">
                      Registro Oncológico
                    </div>
                    <div className="text-xs text-[#ffb1c3] truncate">
                      {sessionUser.nombre} ({sessionUser.rol})
                    </div>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => setDrawerOpen(false)}
                  aria-label="Cerrar menú"
                  className="min-w-[44px] min-h-[44px] flex items-center justify-center text-[#c1c7cc]"
                >
                  <span className="material-symbols-outlined">close</span>
                </button>
              </div>

              <nav className="flex flex-col gap-1">
                {visibleNavItems.map((item) => {
                  const active = route.name === item.id;
                  return (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => {
                        navigateToTab(item.id);
                        setDrawerOpen(false);
                      }}
                      className={`min-h-[48px] px-3.5 py-2.5 rounded-xl flex items-center gap-3 text-sm font-medium ${
                        active
                          ? 'bg-[#9d174d]/40 text-[#ffb1c3]'
                          : 'text-[#c1c7cc] hover:bg-[#192028]'
                      }`}
                    >
                      <span className="material-symbols-outlined text-[20px]">{item.icon}</span>
                      <span>{item.label}</span>
                    </button>
                  );
                })}
              </nav>
            </div>

            <button
              type="button"
              onClick={() => handleLogout()}
              className="min-h-[48px] px-3.5 py-2.5 rounded-xl flex items-center gap-3 text-sm font-medium text-[#ffb4ab] hover:bg-[#93000a]/30"
            >
              <span className="material-symbols-outlined text-[20px]">logout</span>
              <span>Cerrar sesión</span>
            </button>
          </aside>
        </div>
      )}

      {/* Contenido Principal */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Top Bar Contract: 3 zonas limpias */}
        <header className="sticky top-0 z-30 h-16 px-4 sm:px-6 bg-[#0d141b]/90 backdrop-blur-xl border-b border-[#41484c]/30 flex items-center justify-between gap-8 no-print">
          <div className="flex items-center gap-3 min-w-0">
            <button
              type="button"
              onClick={() => setDrawerOpen(true)}
              aria-label="Abrir menú de navegación"
              className="lg:hidden min-w-[44px] min-h-[44px] rounded-xl hover:bg-[#192028] flex items-center justify-center text-[#dce3ed]"
            >
              <span className="material-symbols-outlined">menu</span>
            </button>
            <span className="font-display text-base sm:text-lg font-bold tracking-tight text-[#dce3ed] whitespace-nowrap shrink-0">
              Registro de Tumores de Mama
            </span>
          </div>

          <nav className="hidden md:flex lg:hidden items-center gap-5 text-sm font-medium text-[#c1c7cc]">
            {visibleNavItems.slice(0, 4).map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => navigateToTab(item.id)}
                className={`whitespace-nowrap shrink-0 hover:text-white ${
                  route.name === item.id ? 'text-[#ffb1c3]' : ''
                }`}
              >
                {item.label}
              </button>
            ))}
          </nav>

          <button
            type="button"
            onClick={() => setRoute({ name: 'form' })}
            className="min-h-[40px] px-4 py-2 rounded-xl bg-[#db2777] hover:bg-[#be185d] text-white text-xs font-semibold whitespace-nowrap shrink-0"
          >
            Nuevo Registro
          </button>
        </header>

        <main className="flex-1 w-full max-w-6xl mx-auto px-4 sm:px-6 py-6">
          {route.name === 'pacientes' && (
            <PacientesView
              pacientes={pacientes}
              rol={sessionUser.rol}
              onVerDetalle={(id) => setRoute({ name: 'detalle', id })}
              onNuevoPaciente={() => setRoute({ name: 'form' })}
              onEditarPaciente={(id) => setRoute({ name: 'form', id })}
              onEliminarPaciente={handleDeletePaciente}
              onRefresh={() => showToast('Cohorte clínica sincronizada.')}
            />
          )}

          {route.name === 'detalle' && selectedPaciente && (
            <PacienteDetalleView
              paciente={selectedPaciente}
              rol={sessionUser.rol}
              onVolver={() => setRoute({ name: 'pacientes' })}
              onEditar={(id) => setRoute({ name: 'form', id })}
              onVerCalculoRiesgo={(res) => setCalculoModal(res)}
            />
          )}

          {route.name === 'form' && (
            <PacienteFormWizard
              inicial={selectedPaciente}
              onGuardar={handleSavePaciente}
              onCancelar={() => setRoute({ name: 'pacientes' })}
            />
          )}

          {route.name === 'riesgo' && (
            <RiesgoRecidivaView
              pacientes={pacientes}
              onAbrirCalculo={(res) => setCalculoModal(res)}
            />
          )}

          {route.name === 'usuarios' && esAdmin && (
            <UsuariosView
              users={users}
              currentUserLogin={sessionUser.usuario}
              onSaveUser={handleSaveUser}
              onDeleteUser={handleDeleteUser}
            />
          )}

          {route.name === 'documentacion' && <AyudaDocView mode="documentacion" />}
          {route.name === 'ayuda' && <AyudaDocView mode="ayuda" />}
        </main>

        {/* Bottom Navigation móvil (Stitch mobile_tab) */}
        <nav
          aria-label="Navegación inferior móvil"
          className="fixed bottom-0 left-0 right-0 z-30 lg:hidden bg-[#192028]/95 backdrop-blur-xl border-t border-[#41484c]/30 h-16 px-2 grid grid-cols-4 items-center no-print"
        >
          {mobileTabs.map((tab) => {
            const active = route.name === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => navigateToTab(tab.id)}
                className={`min-h-[48px] flex flex-col items-center justify-center gap-0.5 rounded-xl text-[11px] font-medium transition-colors ${
                  active ? 'text-[#ffb1c3]' : 'text-[#c1c7cc]'
                }`}
              >
                <span className="material-symbols-outlined text-[22px]">{tab.icon}</span>
                <span>{tab.label}</span>
              </button>
            );
          })}
        </nav>
      </div>

      {calculoModal && (
        <DetalleCalculoModal
          resultado={calculoModal}
          onClose={() => setCalculoModal(null)}
        />
      )}

      {toast && (
        <div
          role="status"
          className="fixed bottom-20 lg:bottom-6 left-1/2 -translate-x-1/2 z-50 bg-[#2e353d] text-[#dce3ed] px-4 py-2.5 rounded-xl shadow-2xl text-xs font-medium flex items-center gap-2"
        >
          <span className="material-symbols-outlined text-[#81d1f0] text-[18px]">check_circle</span>
          <span>{toast}</span>
        </div>
      )}
    </div>
  );
}
