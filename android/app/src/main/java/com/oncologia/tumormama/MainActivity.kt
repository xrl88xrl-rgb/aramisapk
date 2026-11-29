package com.oncologia.tumormama

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.oncologia.tumormama.data.local.SessionManager
import com.oncologia.tumormama.data.repository.AuthRepository
import com.oncologia.tumormama.ui.navigation.TumorMamaRoot
import com.oncologia.tumormama.ui.theme.TumorMamaTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var authRepository: AuthRepository

    private var bloqueadoPorInactividad by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Privacidad clínica: evita capturas de pantalla y oculta contenido en apps recientes
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        }

        setContent {
            TumorMamaTheme {
                TumorMamaRoot(
                    sessionManager = sessionManager,
                    authRepository = authRepository,
                    bloqueadoPorInactividad = bloqueadoPorInactividad,
                    onDesbloquearConBiometria = { lanzarBiometricPrompt() },
                    onSolicitarCerrarSesion = {
                        bloqueadoPorInactividad = false
                        lifecycleScope.launch { authRepository.logout() }
                    }
                )
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        if (!bloqueadoPorInactividad) {
            sessionManager.registrarActividad()
        }
    }

    override fun onResume() {
        super.onResume()
        if (sessionManager.haExpiradoInactividad()) {
            bloqueadoPorInactividad = true
            if (sessionManager.isBiometricEnabled()) {
                lanzarBiometricPrompt()
            }
        }
    }

    private fun lanzarBiometricPrompt() {
        val biometricManager = BiometricManager.from(this)
        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            bloqueadoPorInactividad = false
            sessionManager.registrarActividad()
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    bloqueadoPorInactividad = false
                    sessionManager.registrarActividad()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.biometric_prompt_title))
            .setSubtitle(getString(R.string.biometric_prompt_subtitle))
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        prompt.authenticate(promptInfo)
    }
}
