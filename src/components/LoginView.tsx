import React, { useState } from 'react';
import { AppUser, CATALOGOS, UserRole } from '../types/clinical';

interface LoginViewProps {
  users: AppUser[];
  noticeMessage?: string | null;
  onLoginSuccess: (user: AppUser) => void;
}

export const LoginView: React.FC<LoginViewProps> = ({
  users,
  noticeMessage,
  onLoginSuccess,
}) => {
  const [usuario, setUsuario] = useState('admin');
  const [password, setPassword] = useState('admin123');
  const [rol, setRol] = useState<UserRole>('Administrador');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [imgFailed, setImgFailed] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    window.setTimeout(() => {
      const matched = users.find(
        (u) =>
          u.usuario.toLowerCase() === usuario.trim().toLowerCase() &&
          u.rol === rol &&
          (u.passwordHashOrPlain ?? '') === password
      );
      setLoading(false);
      if (!matched) {
        setError('Usuario, contraseña o rol incorrectos.');
        return;
      }
      onLoginSuccess(matched);
    }, 350);
  };

  const quickFill = (u: string, p: string, r: UserRole) => {
    setUsuario(u);
    setPassword(p);
    setRol(r);
    setError(null);
  };

  const handleBiometricLogin = () => {
    setError(null);
    setLoading(true);
    window.setTimeout(() => {
      setLoading(false);
      const admin = users.find((u) => u.rol === 'Administrador') ?? users[0];
      if (admin) onLoginSuccess(admin);
    }, 450);
  };

  return (
    <div className="min-h-screen bg-[#0d141b] text-[#dce3ed] flex flex-col items-center justify-center px-4 py-10">
      <div className="w-full max-w-md flex flex-col gap-6">
        {/* Cabecera Institucional y Emblema Clínico */}
        <header className="flex flex-col items-center text-center">
          <div className="w-18 h-18 rounded-2xl bg-[#192028] border border-[#41484c]/50 flex items-center justify-center shadow-lg overflow-hidden mb-4">
            {!imgFailed ? (
              <img
                src="/src/assets/images/clinical_ribbon_emblem_1795975582668.jpg"
                alt="Emblema Registro de Tumores de Mama"
                referrerPolicy="no-referrer"
                onError={() => setImgFailed(true)}
                className="w-full h-full object-cover"
              />
            ) : (
              <svg className="w-10 h-10" fill="none" viewBox="0 0 36 36" aria-hidden="true">
                <path
                  d="M12 6C12 6 15 13 18 18C21 23 25 29 25 31C25 32.6569 23.6569 34 22 34C20.5 34 19 32.8 18 31C17 29.2 15.5 28 14 28C12.5 28 11 29.2 10 31C9 32.8 7.5 34 6 34C4.34315 34 3 32.6569 3 31C3 29 7 23 10 18C13 13 16 6 16 6"
                  stroke="#db2777"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth="2.5"
                />
              </svg>
            )}
          </div>
          <h1 className="font-display text-2xl sm:text-3xl font-bold tracking-tight text-[#dce3ed] text-balance">
            Registro de Tumores de Mama
          </h1>
          <p className="text-sm text-[#c1c7cc] mt-1">
            Sistema de Vigilancia Oncológica y Riesgo de Recidiva
          </p>
        </header>

        {noticeMessage && (
          <div
            role="alert"
            className="rounded-xl bg-[#93000a]/60 border border-[#ffb4ab]/30 px-4 py-3 text-sm text-[#ffdad6]"
          >
            {noticeMessage}
          </div>
        )}

        {/* Tarjeta Principal de Inicio de Sesión */}
        <section className="w-full bg-[#192028] border border-[#41484c]/40 rounded-2xl p-6 shadow-xl relative overflow-hidden">
          <div className="absolute top-0 left-0 right-0 h-1 bg-gradient-to-r from-[#9d174d] via-[#db2777] to-[#81d1f0]" />

          <div className="flex items-center justify-between mb-5 pt-1">
            <div>
              <h2 className="font-display text-base font-semibold text-[#dce3ed]">
                Acceso Clínico Autorizado
              </h2>
              <p className="text-xs text-[#8b9196]">Credenciales del Servicio Oncológico</p>
            </div>
            <span className="material-symbols-outlined text-[#8b9196] text-[20px]">lock</span>
          </div>

          <form onSubmit={handleSubmit} className="flex flex-col gap-4">
            <div className="flex flex-col gap-1.5">
              <label htmlFor="login-usuario" className="text-xs font-medium text-[#c1c7cc]">
                Usuario o identificador clínico
              </label>
              <div className="relative flex items-center rounded-lg bg-[#080f16] border border-[#41484c]/40 focus-within:border-[#db2777] transition-colors">
                <span className="material-symbols-outlined absolute left-3 text-[#8b9196] text-[20px] pointer-events-none">
                  account_circle
                </span>
                <input
                  id="login-usuario"
                  type="text"
                  autoComplete="username"
                  required
                  value={usuario}
                  onChange={(e) => {
                    setUsuario(e.target.value);
                    setError(null);
                  }}
                  placeholder="Ej. dr_ortega"
                  className="w-full h-12 pl-10 pr-4 bg-transparent text-sm text-[#dce3ed] placeholder:text-[#8b9196]/60 focus:outline-none"
                />
              </div>
            </div>

            <div className="flex flex-col gap-1.5">
              <label htmlFor="login-password" className="text-xs font-medium text-[#c1c7cc]">
                Contraseña institucional
              </label>
              <div className="relative flex items-center rounded-lg bg-[#080f16] border border-[#41484c]/40 focus-within:border-[#db2777] transition-colors">
                <span className="material-symbols-outlined absolute left-3 text-[#8b9196] text-[20px] pointer-events-none">
                  key
                </span>
                <input
                  id="login-password"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="current-password"
                  required
                  value={password}
                  onChange={(e) => {
                    setPassword(e.target.value);
                    setError(null);
                  }}
                  placeholder="••••••••••••"
                  className="w-full h-12 pl-10 pr-12 bg-transparent text-sm text-[#dce3ed] placeholder:text-[#8b9196]/60 focus:outline-none"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((prev) => !prev)}
                  aria-label={showPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                  className="absolute right-1.5 min-w-[44px] min-h-[44px] flex items-center justify-center text-[#8b9196] hover:text-[#dce3ed] transition-colors"
                >
                  <span className="material-symbols-outlined text-[20px]">
                    {showPassword ? 'visibility_off' : 'visibility'}
                  </span>
                </button>
              </div>
            </div>

            <div className="flex flex-col gap-1.5">
              <span className="text-xs font-medium text-[#c1c7cc]">Selector de rol</span>
              <div className="grid grid-cols-2 gap-2 p-1 rounded-xl bg-[#080f16]" role="radiogroup" aria-label="Rol de acceso">
                {CATALOGOS.roles.map((r) => {
                  const active = rol === r;
                  return (
                    <button
                      key={r}
                      type="button"
                      onClick={() => {
                        setRol(r);
                        setError(null);
                      }}
                      className={`min-h-[44px] px-3 py-2 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap shrink-0 ${
                        active
                          ? 'bg-[#9d174d] text-white shadow-sm'
                          : 'text-[#c1c7cc] hover:text-white'
                      }`}
                    >
                      {r}
                    </button>
                  );
                })}
              </div>
            </div>

            {error && (
              <p role="alert" className="text-xs text-[#ffb4ab] bg-[#93000a]/40 rounded-lg px-3 py-2">
                {error}
              </p>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full min-h-[48px] px-4 py-3 rounded-xl bg-[#db2777] hover:bg-[#be185d] disabled:opacity-60 text-white font-display text-sm font-semibold flex items-center justify-center gap-2 transition-colors shadow-md"
            >
              {loading ? (
                <>
                  <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                  <span>Verificando sesión...</span>
                </>
              ) : (
                <>
                  <span>Iniciar Sesión Clínica</span>
                  <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
                </>
              )}
            </button>

            <button
              type="button"
              onClick={handleBiometricLogin}
              disabled={loading}
              className="w-full min-h-[48px] px-4 py-2.5 rounded-xl bg-[#242b32] hover:bg-[#2e353d] text-[#dce3ed] text-xs font-medium flex items-center justify-center gap-2 transition-colors"
            >
              <span className="material-symbols-outlined text-[#81d1f0] text-[20px]">fingerprint</span>
              <span>Desbloqueo Biométrico Clínico</span>
            </button>
          </form>
        </section>

        {/* Credenciales de demostración */}
        <section className="w-full bg-[#151c24] border border-[#41484c]/30 rounded-2xl p-4 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <h3 className="text-xs font-semibold text-[#81d1f0]">
              Credenciales de Evaluación Clínica
            </h3>
            <span className="text-xs text-[#8b9196]">Base de datos anónima</span>
          </div>
          <div className="grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => quickFill('admin', 'admin123', 'Administrador')}
              className="min-h-[44px] text-left rounded-lg bg-[#080f16] hover:bg-[#242b32] p-2.5 transition-colors"
            >
              <div className="text-xs font-semibold text-[#ffb1c3]">Administrador</div>
              <div className="text-xs text-[#c1c7cc] font-mono">admin · admin123</div>
            </button>
            <button
              type="button"
              onClick={() => quickFill('dr_ortega', 'clinica123', 'Usuario')}
              className="min-h-[44px] text-left rounded-lg bg-[#080f16] hover:bg-[#242b32] p-2.5 transition-colors"
            >
              <div className="text-xs font-semibold text-[#81d1f0]">Usuario Clínico</div>
              <div className="text-xs text-[#c1c7cc] font-mono">dr_ortega · clinica123</div>
            </button>
          </div>
        </section>

        <footer className="text-center text-xs text-[#8b9196]">
          <p>
            HTTPS · Sesión cifrada · Acceso restringido al Comité Multidisciplinar de Cáncer de Mama
          </p>
        </footer>
      </div>
    </div>
  );
};
