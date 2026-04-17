package com.example.biometricosapp.activitys

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.biometricosapp.componentes.ActionButton
import com.example.biometricosapp.componentes.AppTitle
import com.example.biometricosapp.componentes.FinggerprintIcon

/**
 * RF01 - Autenticación biométrica.
 * RNF03 - Tolerancia a fallos: si el dispositivo no tiene huella,
 * se muestra un Toast y la app NO se cierra abruptamente.
 *
 * Código prácticamente idéntico al original — estaba bien implementado.
 * El único cambio fue corregir la importación del tema (BiometricosTheme
 * ya no es annotation class).
 */
@Composable
fun LoginActivity(onAutenticacionExitosa: () -> Unit) {
    val context  = LocalContext.current
    val activity = context as? FragmentActivity

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement   = Arrangement.Center,
            horizontalAlignment   = Alignment.CenterHorizontally
        ) {
            FinggerprintIcon(modifier = Modifier.padding(bottom = 8.dp))

            AppTitle(text = "Bitácora del Atleta")

            Text(
                text  = "Acceso seguro con huella digital",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier  = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            FinggerprintIcon(size = 120.dp, alpha = 0.5f)

            Spacer(modifier = Modifier.height(48.dp))

            ActionButton(
                onClick = {
                    if (activity != null) {
                        LanzarBiometrica(activity, onAutenticacionExitosa)
                    } else {
                        // RNF03: nunca crashear, siempre informar
                        Toast.makeText(context,
                            "Error: No se pudo iniciar la autenticación biométrica",
                            Toast.LENGTH_SHORT).show()
                    }
                },
                text = "Autenticarme con huella",
                icon = Icons.Default.Fingerprint
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = {
                // Abre directamente el diálogo biométrico con opción de PIN (DEVICE_CREDENTIAL)
                if (activity != null) LanzarBiometrica(activity, onAutenticacionExitosa)
            }) {
                Text(
                    text  = "Usar PIN del dispositivo",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

/**
 * Lanza el BiometricPrompt.
 * RNF03: maneja los 3 casos sin crash:
 *   - Éxito           → onAutenticacionExitosa()
 *   - Error/cancelar  → Toast informativo
 *   - Sin hardware    → Toast informativo
 */
fun LanzarBiometrica(activity: FragmentActivity, onAutenticacionExitosa: () -> Unit) {
    val executor = ContextCompat.getMainExecutor(activity)

    val biometricPrompt = BiometricPrompt(activity, executor,
        object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                // RNF03: informar sin cerrar la app
                Toast.makeText(activity, "Autenticación cancelada: $errString", Toast.LENGTH_SHORT).show()
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                Toast.makeText(activity, "¡Bienvenido! 🏃", Toast.LENGTH_SHORT).show()
                onAutenticacionExitosa()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                // RNF03: huella no reconocida → Toast, NO cerrar app
                Toast.makeText(activity, "Huella no reconocida, intenta de nuevo", Toast.LENGTH_SHORT).show()
            }
        }
    )

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Acceso a tu bitácora")
        .setSubtitle("Autenticación requerida")
        .setDescription("Usa tu huella digital para acceder")
        .setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        .build()

    val biometricManager = BiometricManager.from(activity)
    val canAuth = biometricManager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
    )

    when (canAuth) {
        BiometricManager.BIOMETRIC_SUCCESS              -> biometricPrompt.authenticate(promptInfo)
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED  ->
            // RNF03: informar sin crash
            Toast.makeText(activity,
                "No tienes huella registrada. Ve a Configuración > Seguridad.",
                Toast.LENGTH_LONG).show()
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE    ->
            Toast.makeText(activity,
                "Este dispositivo no tiene sensor biométrico",
                Toast.LENGTH_LONG).show()
        else ->
            Toast.makeText(activity,
                "Autenticación biométrica no disponible en este momento",
                Toast.LENGTH_SHORT).show()
    }
}