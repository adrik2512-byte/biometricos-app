package com.example.biometricosapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.example.biometricosapp.activitys.HomeActivity
import com.example.biometricosapp.activitys.LoginActivity
import com.example.biometricosapp.ui.theme.BiometricosTheme

/**
 * Punto de entrada de la app.
 * FragmentActivity es requerida por BiometricPrompt.
 * Estado de autenticación controlado con remember/mutableStateOf.
 */
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // CORRECCIÓN: BiometricosTheme ahora es función @Composable (no annotation class)
            BiometricosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color    = MaterialTheme.colorScheme.background
                ) {
                    var estaAutenticado by remember { mutableStateOf(false) }

                    if (estaAutenticado) {
                        HomeActivity()
                    } else {
                        LoginActivity(
                            onAutenticacionExitosa = { estaAutenticado = true }
                        )
                    }
                }
            }
        }
    }
}