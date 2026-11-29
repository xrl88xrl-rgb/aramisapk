import React from 'react';

interface AyudaDocViewProps {
  mode: 'documentacion' | 'ayuda';
}

export const AyudaDocView: React.FC<AyudaDocViewProps> = ({ mode }) => {
  if (mode === 'documentacion') {
    return (
      <div className="flex flex-col gap-5 pb-20">
        <div>
          <h2 className="font-display text-xl font-bold text-[#dce3ed]">
            Documentación Técnica y Clínica
          </h2>
          <p className="text-xs text-[#8b9196]">
            Arquitectura Android nativa (Kotlin + Jetpack Compose) y modelo de riesgo NPI + HR
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
          <article className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-2">
            <h3 className="font-display text-base font-semibold text-[#81d1f0]">
              1. Inicio de Sesión y Seguridad
            </h3>
            <p className="text-sm text-[#c1c7cc] leading-relaxed">
              La aplicación consume el backend PHP existente mediante sesiones <code>PHPSESSID</code>{' '}
              almacenadas en <code>EncryptedSharedPreferences</code> a través de un{' '}
              <code>PersistentEncryptedCookieJar</code>. En compilaciones <code>release</code> solo se
              permite tráfico HTTPS, se activa <code>FLAG_SECURE</code>, se oculta la vista previa en
              aplicaciones recientes y se bloquea la sesión tras 5 minutos de inactividad con soporte
              opcional de <code>BiometricPrompt</code>.
            </p>
          </article>

          <article className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-2">
            <h3 className="font-display text-base font-semibold text-[#81d1f0]">
              2. Gestión de Pacientes y Columnas BD
            </h3>
            <p className="text-sm text-[#c1c7cc] leading-relaxed">
              Todos los usuarios autenticados pueden listar, buscar, inspeccionar fichas, exportar a
              PDF y crear nuevos registros mediante el asistente de 6 secciones. Solo el rol{' '}
              <strong>Administrador</strong> puede editar o eliminar pacientes. Las columnas{' '}
              <code>imc</code>, <code>edad_cat</code>, <code>tamano_t</code>, <code>estadio_t</code>,{' '}
              <code>pt_estadio</code> y <code>fecha_registro</code> son de solo lectura y nunca se
              envían a <code>guardar.php</code>.
            </p>
          </article>

          <article className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-2">
            <h3 className="font-display text-base font-semibold text-[#ffb1c3]">
              3. Escala de Riesgo de Recidiva (NPI + HR)
            </h3>
            <p className="text-sm text-[#c1c7cc] leading-relaxed">
              Calcula <code>NPI = 0,2 × tamaño(cm) + estadio ganglionar (1/2/3) + grado (1–3)</code>,
              interpola linealmente el riesgo base a 10 años entre las anclas clínicas (2.2 a 6.65) y
              aplica Hazard Ratios por subtipo molecular, Ki-67 &gt; 30%, invasión linfovascular,
              extensión extracapsular, márgenes y edad joven mediante{' '}
              <code>1 − exp(−H0 × min(∏HR, 3.0))</code> con tope de 95%.
            </p>
          </article>

          <article className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-2">
            <h3 className="font-display text-base font-semibold text-[#ffb1c3]">
              4. Proyecto Android Studio y Cambios Backend
            </h3>
            <p className="text-sm text-[#c1c7cc] leading-relaxed">
              El proyecto nativo completo en Kotlin + Jetpack Compose + Hilt + Retrofit se encuentra en{' '}
              <code>/android/</code>, incluyendo pruebas unitarias en{' '}
              <code>RecurrenceRiskCalculatorTest.kt</code>, instrucciones para generar el APK firmado
              (<code>./gradlew assembleRelease</code>) en <code>/android/README.md</code> y los
              cambios PHP recomendados (<code>login_api.php</code> en JSON, cookies{' '}
              <code>Secure/SameSite</code> y endpoint consolidado) en{' '}
              <code>/android/BACKEND_CHANGES.md</code>.
            </p>
          </article>
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-5 pb-20">
      <div>
        <h2 className="font-display text-xl font-bold text-[#dce3ed]">
          Ayuda y Recomendaciones Clínicas
        </h2>
        <p className="text-xs text-[#8b9196]">
          Guía operativa rápida para el personal del Comité Multidisciplinar
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <article className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-2">
          <h3 className="font-display text-base font-semibold text-[#81d1f0]">
            Captura de Ganglios y Tamaño Tumoral
          </h3>
          <ul className="text-sm text-[#c1c7cc] space-y-2 list-disc list-inside">
            <li>
              En <strong>total_ganglios_infiltrados</strong>, deje el campo vacío si el dato es
              desconocido; ingrese <code>0</code> únicamente si se confirmó negatividad ganglionar.
            </li>
            <li>
              Si falta <code>pt_tamano_mm</code>, la escala NPI utilizará el diámetro mayor derivado
              del ultrasonido (<code>tamano_t</code>) emitiendo una advertencia clínica.
            </li>
          </ul>
        </article>

        <article className="bg-[#192028] border border-[#41484c]/30 rounded-2xl p-5 flex flex-col gap-2">
          <h3 className="font-display text-base font-semibold text-[#ffb1c3]">
            Reglas de Administración de Usuarios
          </h3>
          <ul className="text-sm text-[#c1c7cc] space-y-2 list-disc list-inside">
            <li>
              Los nombres de usuario admiten de 3 a 50 caracteres <code>[A-Za-z0-9._-]</code>.
            </li>
            <li>
              Al editar un usuario, deje la contraseña vacía para conservar la actual.
            </li>
            <li>
              El sistema impide eliminar o cambiar el rol al último Administrador o al último Usuario
              activo, así como eliminarse a sí mismo.
            </li>
          </ul>
        </article>
      </div>

      <div className="bg-[#080f16] border border-[#41484c]/40 rounded-2xl p-5 text-xs text-[#8b9196]">
        Estimación de apoyo e investigación; no sustituye el juicio clínico ni la decisión del
        Comité de Tumores de Mama.
      </div>
    </div>
  );
};
