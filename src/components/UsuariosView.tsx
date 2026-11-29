import React, { useState } from 'react';
import { AppUser, CATALOGOS, UserRole } from '../types/clinical';

interface UsuariosViewProps {
  users: AppUser[];
  currentUserLogin: string;
  onSaveUser: (payload: {
    id?: number;
    usuario: string;
    nombre: string;
    password: string;
    rol: UserRole;
  }) => void;
  onDeleteUser: (id: number) => void;
}

const USERNAME_REGEX = /^[A-Za-z0-9._-]{3,50}$/;

export const UsuariosView: React.FC<UsuariosViewProps> = ({
  users,
  currentUserLogin,
  onSaveUser,
  onDeleteUser,
}) => {
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<AppUser | null>(null);
  const [usuario, setUsuario] = useState('');
  const [nombre, setNombre] = useState('');
  const [password, setPassword] = useState('');
  const [password2, setPassword2] = useState('');
  const [rol, setRol] = useState<UserRole>('Usuario');
  const [error, setError] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [confirmDelete, setConfirmDelete] = useState<AppUser | null>(null);

  const openCreate = () => {
    setEditing(null);
    setUsuario('');
    setNombre('');
    setPassword('');
    setPassword2('');
    setRol('Usuario');
    setError(null);
    setModalOpen(true);
  };

  const openEdit = (u: AppUser) => {
    setEditing(u);
    setUsuario(u.usuario);
    setNombre(u.nombre);
    setPassword('');
    setPassword2('');
    setRol(u.rol);
    setError(null);
    setModalOpen(true);
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    const uClean = usuario.trim();
    const nClean = nombre.trim();

    if (!USERNAME_REGEX.test(uClean)) {
      setError('El usuario debe tener entre 3 y 50 caracteres válidos [A-Za-z0-9._-].');
      return;
    }
    if (!nClean || nClean.length > 100) {
      setError('El nombre es obligatorio (máximo 100 caracteres).');
      return;
    }
    if (!editing) {
      if (password.length < 6 || password.length > 72) {
        setError('La contraseña debe tener entre 6 y 72 caracteres.');
        return;
      }
      if (password !== password2) {
        setError('Las contraseñas no coinciden.');
        return;
      }
    } else if (password || password2) {
      if (password.length < 6 || password.length > 72) {
        setError('La nueva contraseña debe tener entre 6 y 72 caracteres.');
        return;
      }
      if (password !== password2) {
        setError('Las contraseñas no coinciden.');
        return;
      }
    }

    if (
      editing &&
      editing.usuario.toLowerCase() === currentUserLogin.toLowerCase() &&
      rol !== 'Administrador'
    ) {
      setError('No puede quitarse el rol Administrador a sí mismo.');
      return;
    }

    if (editing && editing.rol !== rol) {
      const admins = users.filter((x) => x.rol === 'Administrador').length;
      const stdUsers = users.filter((x) => x.rol === 'Usuario').length;
      if (editing.rol === 'Administrador' && admins <= 1) {
        setError('Siempre debe permanecer al menos un Administrador.');
        return;
      }
      if (editing.rol === 'Usuario' && stdUsers <= 1) {
        setError('Siempre debe permanecer al menos un Usuario estándar.');
        return;
      }
    }

    onSaveUser({
      id: editing?.id,
      usuario: uClean,
      nombre: nClean,
      password,
      rol,
    });
    setModalOpen(false);
    setFeedback(editing ? 'Usuario actualizado correctamente.' : 'Usuario creado correctamente.');
    window.setTimeout(() => setFeedback(null), 3000);
  };

  const attemptDelete = (target: AppUser) => {
    if (target.usuario.toLowerCase() === currentUserLogin.toLowerCase()) {
      setFeedback('No puede eliminar su propia cuenta en sesión.');
      window.setTimeout(() => setFeedback(null), 3000);
      return;
    }
    const admins = users.filter((x) => x.rol === 'Administrador').length;
    const stdUsers = users.filter((x) => x.rol === 'Usuario').length;
    if (target.rol === 'Administrador' && admins <= 1) {
      setFeedback('Debe permanecer al menos un Administrador.');
      window.setTimeout(() => setFeedback(null), 3000);
      return;
    }
    if (target.rol === 'Usuario' && stdUsers <= 1) {
      setFeedback('Debe permanecer al menos un Usuario estándar.');
      window.setTimeout(() => setFeedback(null), 3000);
      return;
    }
    setConfirmDelete(target);
  };

  return (
    <div className="flex flex-col gap-5 pb-20">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="font-display text-xl font-bold text-[#dce3ed]">
            Administración de Usuarios
          </h2>
          <p className="text-xs text-[#8b9196]">
            Gestión exclusiva de cuentas clínicas (Administrador / Usuario)
          </p>
        </div>
        <button
          type="button"
          onClick={openCreate}
          className="min-h-[44px] px-4 py-2 rounded-xl bg-[#db2777] hover:bg-[#be185d] text-xs font-semibold text-white flex items-center gap-2"
        >
          <span className="material-symbols-outlined text-[18px]">person_add</span>
          <span>Nuevo Usuario</span>
        </button>
      </div>

      {feedback && (
        <div className="rounded-xl bg-[#083344] text-[#c2e8fe] px-4 py-2.5 text-xs font-medium">
          {feedback}
        </div>
      )}

      <section className="grid grid-cols-1 md:grid-cols-2 gap-3">
        {users.map((u) => (
          <article
            key={u.id}
            className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-4 flex items-center justify-between gap-3"
          >
            <div className="min-w-0">
              <div className="font-display text-base font-semibold text-[#dce3ed] truncate">
                {u.nombre}
              </div>
              <div className="text-xs text-[#81d1f0] mt-0.5">
                @{u.usuario} · {u.rol}
              </div>
              <div className="text-[11px] text-[#8b9196] mt-0.5 tabular-nums">
                Creado: {u.creado}
              </div>
            </div>

            <div className="flex items-center gap-1 shrink-0">
              <button
                type="button"
                onClick={() => openEdit(u)}
                aria-label={`Editar usuario ${u.usuario}`}
                className="min-w-[44px] min-h-[44px] rounded-lg hover:bg-[#242b32] text-[#81d1f0] flex items-center justify-center"
              >
                <span className="material-symbols-outlined text-[19px]">edit</span>
              </button>
              <button
                type="button"
                onClick={() => attemptDelete(u)}
                aria-label={`Eliminar usuario ${u.usuario}`}
                className="min-w-[44px] min-h-[44px] rounded-lg hover:bg-[#93000a]/40 text-[#ffb4ab] flex items-center justify-center"
              >
                <span className="material-symbols-outlined text-[19px]">delete</span>
              </button>
            </div>
          </article>
        ))}
      </section>

      {modalOpen && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4"
        >
          <form
            onSubmit={handleSave}
            className="w-full max-w-md bg-[#192028] border border-[#41484c]/50 rounded-2xl p-6 flex flex-col gap-4 shadow-2xl"
          >
            <h3 className="font-display text-lg font-bold text-[#dce3ed]">
              {editing ? `Editar @${editing.usuario}` : 'Nuevo Usuario Clínico'}
            </h3>

            <div className="flex flex-col gap-1">
              <label className="text-xs text-[#c1c7cc]">Usuario (3–50, A-Za-z0-9._-)</label>
              <input
                type="text"
                value={usuario}
                onChange={(e) => {
                  setUsuario(e.target.value);
                  setError(null);
                }}
                className="h-11 px-3 rounded-xl bg-[#080f16] border border-[#41484c]/40 text-sm text-[#dce3ed] focus:border-[#db2777] focus:outline-none"
              />
            </div>

            <div className="flex flex-col gap-1">
              <label className="text-xs text-[#c1c7cc]">Nombre completo (≤100)</label>
              <input
                type="text"
                maxLength={100}
                value={nombre}
                onChange={(e) => {
                  setNombre(e.target.value);
                  setError(null);
                }}
                className="h-11 px-3 rounded-xl bg-[#080f16] border border-[#41484c]/40 text-sm text-[#dce3ed] focus:border-[#db2777] focus:outline-none"
              />
            </div>

            <div className="flex flex-col gap-1">
              <label className="text-xs text-[#c1c7cc]">
                {editing ? 'Nueva contraseña (vacía = conservar)' : 'Contraseña (6–72)'}
              </label>
              <input
                type="password"
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  setError(null);
                }}
                className="h-11 px-3 rounded-xl bg-[#080f16] border border-[#41484c]/40 text-sm text-[#dce3ed] focus:border-[#db2777] focus:outline-none"
              />
            </div>

            <div className="flex flex-col gap-1">
              <label className="text-xs text-[#c1c7cc]">Confirmar contraseña</label>
              <input
                type="password"
                value={password2}
                onChange={(e) => {
                  setPassword2(e.target.value);
                  setError(null);
                }}
                className="h-11 px-3 rounded-xl bg-[#080f16] border border-[#41484c]/40 text-sm text-[#dce3ed] focus:border-[#db2777] focus:outline-none"
              />
            </div>

            <div className="flex flex-col gap-1.5">
              <span className="text-xs text-[#c1c7cc]">Rol</span>
              <div className="grid grid-cols-2 gap-2">
                {CATALOGOS.roles.map((r) => (
                  <button
                    key={r}
                    type="button"
                    onClick={() => setRol(r)}
                    className={`min-h-[44px] rounded-xl text-xs font-semibold ${
                      rol === r
                        ? 'bg-[#9d174d] text-white'
                        : 'bg-[#080f16] text-[#c1c7cc] hover:bg-[#242b32]'
                    }`}
                  >
                    {r}
                  </button>
                ))}
              </div>
            </div>

            {error && (
              <p className="text-xs text-[#ffb4ab] bg-[#93000a]/40 rounded-lg px-3 py-2">{error}</p>
            )}

            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setModalOpen(false)}
                className="min-h-[44px] px-4 py-2 rounded-xl bg-[#242b32] text-sm text-[#dce3ed]"
              >
                Cancelar
              </button>
              <button
                type="submit"
                className="min-h-[44px] px-4 py-2 rounded-xl bg-[#db2777] text-sm font-semibold text-white"
              >
                Guardar
              </button>
            </div>
          </form>
        </div>
      )}

      {confirmDelete && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4"
        >
          <div className="w-full max-w-md bg-[#192028] border border-[#41484c]/50 rounded-2xl p-6 flex flex-col gap-4">
            <h3 className="font-display text-lg font-bold text-[#dce3ed]">Eliminar usuario</h3>
            <p className="text-sm text-[#c1c7cc]">
              ¿Desea eliminar la cuenta @{confirmDelete.usuario} ({confirmDelete.nombre})?
            </p>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmDelete(null)}
                className="min-h-[44px] px-4 py-2 rounded-xl bg-[#242b32] text-sm text-[#dce3ed]"
              >
                Cancelar
              </button>
              <button
                type="button"
                onClick={() => {
                  onDeleteUser(confirmDelete.id);
                  setConfirmDelete(null);
                  setFeedback('Usuario eliminado.');
                }}
                className="min-h-[44px] px-4 py-2 rounded-xl bg-[#93000a] text-sm font-semibold text-white"
              >
                Eliminar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
