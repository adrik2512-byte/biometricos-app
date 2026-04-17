package com.example.biometricosapp.config

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * RNF04 - Disponibilidad (Manejo de Red):
 * Función utilitaria que verifica si el dispositivo tiene
 * conexión a internet activa antes de intentar operaciones de red.
 * Se llama antes de guardar una entrada o cargar la gráfica.
 */
object NetworkHelper {

    fun hayConexion(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}