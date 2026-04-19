package com.example.biometricosapp.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.biometricosapp.config.NetworkHelper
import com.example.biometricosapp.dominios.EntradaRequest
import com.example.biometricosapp.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val _textoTranscrito = MutableStateFlow("")
    val textoTranscrito: StateFlow<String> = _textoTranscrito.asStateFlow()

    private val _grabando = MutableStateFlow(false)
    val grabando: StateFlow<Boolean> = _grabando.asStateFlow()

    private val _kilometros = MutableStateFlow(0.0)
    val kilometros: StateFlow<Double> = _kilometros.asStateFlow()

    private val _minutos = MutableStateFlow(0)
    val minutos: StateFlow<Int> = _minutos.asStateFlow()

    private val _estadoGuardado = MutableStateFlow<EstadoGuardado>(EstadoGuardado.Inactivo)
    val estadoGuardado: StateFlow<EstadoGuardado> = _estadoGuardado.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun setGrabando(valor: Boolean) {
        _grabando.value = valor
    }


    fun extraerMetricas(texto: String) {
        val regexKm = Regex(
            """(\d+[\.,]?\d*)\s*(?:km|kms|kilómetro[s]?|kilometro[s]?)""",
            RegexOption.IGNORE_CASE
        )
        regexKm.find(texto)?.let {
            _kilometros.value = it.groupValues[1].replace(",", ".").toDoubleOrNull() ?: 0.0
        }

        val regexMin = Regex("""(\d+)\s*(?:minutos|min|minuto)""", RegexOption.IGNORE_CASE)
        val matchMin = regexMin.find(texto)
        matchMin?.let {
            _minutos.value = it.groupValues[1].toIntOrNull() ?: 0
        }

        if (matchMin == null) {
            val regexHoras = Regex("""(\d+[\.,]?\d*)\s*(?:horas?|hrs?)""", RegexOption.IGNORE_CASE)
            regexHoras.find(texto)?.let {
                val horas = it.groupValues[1].replace(",", ".").toDoubleOrNull() ?: 0.0
                _minutos.value = (horas * 60).toInt()
            }
        }
    }

    fun actualizarKilometros(valor: Double) { _kilometros.value = valor }
    fun actualizarMinutos(valor: Int)       { _minutos.value    = valor }
    fun actualizarTexto(texto: String)      { _textoTranscrito.value = texto }

    /**
     * RF04 — Guarda la entrada en MongoDB Atlas vía backend Node.js.
     * RNF04 — Verifica conexión antes de intentar.
     */
    fun guardarEntrada(onExito: () -> Unit) {
        val context = getApplication<Application>()

        if (!NetworkHelper.hayConexion(context)) {
            _mensaje.value = "Sin conexión a internet. Conéctate para guardar tu entrenamiento."
            return
        }

        if (_textoTranscrito.value.isBlank()) {
            _mensaje.value = "Primero dicta o escribe tu entrenamiento"
            return
        }

        _estadoGuardado.value = EstadoGuardado.Cargando

        val ahora    = Date()
        val fmtFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fmtHora  = SimpleDateFormat("HH:mm",     Locale.getDefault())

        val request = EntradaRequest(
            titulo     = _textoTranscrito.value.take(60),
            resumen    = _textoTranscrito.value,
            kilometros = _kilometros.value,
            minutos    = _minutos.value,
            fecha      = fmtFecha.format(ahora),
            hora       = fmtHora.format(ahora)
        )

        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.crearEntrada(request)
                if (response.isSuccessful && response.body()?.success == true) {
                    _estadoGuardado.value = EstadoGuardado.Exito
                    _mensaje.value = "¡Entrenamiento guardado exitosamente! "
                    onExito()
                } else {
                    _estadoGuardado.value = EstadoGuardado.Error
                    _mensaje.value = "Error del servidor: ${response.code()} - ${response.message()}"
                }
            } catch (e: Exception) {
                _estadoGuardado.value = EstadoGuardado.Error
                _mensaje.value = "Error de conexión: ${e.localizedMessage}"
            }
        }
    }

    fun limpiarMensaje()     { _mensaje.value = null }

    fun resetearFormulario() {
        _textoTranscrito.value = ""
        _kilometros.value      = 0.0
        _minutos.value         = 0
        _estadoGuardado.value  = EstadoGuardado.Inactivo
    }
}

sealed class EstadoGuardado {
    object Inactivo : EstadoGuardado()
    object Cargando : EstadoGuardado()
    object Exito    : EstadoGuardado()
    object Error    : EstadoGuardado()
}
