package com.example.biometricosapp.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.biometricosapp.config.NetworkHelper
import com.example.biometricosapp.dominios.EntradaBitacora
import com.example.biometricosapp.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * RF05 - Visualización de Progreso:
 * Consulta el historial de entrenamientos desde MongoDB Atlas
 * para alimentar las gráficas de barras y líneas.
 * RNF04: verifica conexión antes de la consulta.
 */
class GraficaViewModel(application: Application) : AndroidViewModel(application) {

    private val _entradas = MutableStateFlow<List<EntradaBitacora>>(emptyList())
    val entradas: StateFlow<List<EntradaBitacora>> = _entradas.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargarEntradas() {
        val context = getApplication<Application>()

        // RNF04 - verificar red antes de consultar la gráfica
        if (!NetworkHelper.hayConexion(context)) {
            _error.value = "Sin conexión. Conéctate para ver tu progreso."
            return
        }

        _cargando.value = true
        _error.value    = null

        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.obtenerEntradas()
                if (response.isSuccessful && response.body()?.success == true) {
                    _entradas.value = response.body()!!.data
                        .sortedBy { it.fecha }   // orden cronológico para la gráfica
                        .takeLast(10)            // máximo últimas 10 entradas en pantalla
                } else {
                    _error.value = "No se pudo cargar el historial (${response.code()})"
                }
            } catch (e: Exception) {
                _error.value = "Error de red: ${e.localizedMessage}"
            } finally {
                _cargando.value = false
            }
        }
    }
}