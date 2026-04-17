package com.example.biometricosapp.data

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.biometricosapp.config.NetworkHelper
import com.example.biometricosapp.dominios.EntradaBitacora
import com.example.biometricosapp.dominios.EntradaRequest
import com.example.biometricosapp.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel para la pantalla de registro de entrenamiento.
 * Contiene toda la lógica de negocio: RF02 (voz), RF03 (métricas),
 * RF04 (persistencia) y RNF04 (verificación de red).
 * Usa AndroidViewModel para acceder al Context (SpeechRecognizer y red).
 */
class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    // ─── Estado de UI (StateFlow observable desde Compose) ───────────────────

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

    // ─── SpeechRecognizer ────────────────────────────────────────────────────
    private var speechRecognizer: SpeechRecognizer? = null

    /**
     * RF02 - Captura por Voz:
     * Inicia el reconocimiento de voz en español. Al terminar,
     * llama automáticamente a extraerMetricas() con el texto obtenido.
     */
    fun iniciarGrabacion() {
        val context = getApplication<Application>()
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _mensaje.value = "Reconocimiento de voz no disponible en este dispositivo"
            return
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                _grabando.value = true
            }

            override fun onResults(results: Bundle?) {
                _grabando.value = false
                val textos = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val textoFinal = textos?.firstOrNull() ?: ""
                _textoTranscrito.value = textoFinal
                extraerMetricas(textoFinal)   // RF03: extracción automática
            }

            override fun onError(error: Int) {
                _grabando.value = false
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH        -> "No se entendió el audio, intenta de nuevo"
                    SpeechRecognizer.ERROR_AUDIO           -> "Error de audio, verifica el micrófono"
                    SpeechRecognizer.ERROR_NETWORK         -> "Error de red para reconocimiento de voz"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permiso de micrófono denegado"
                    else                                   -> "Error de reconocimiento (código $error)"
                }
                _mensaje.value = msg
            }

            // Callbacks requeridos por la interfaz (no se usan activamente)
            override fun onBeginningOfSpeech()                          {}
            override fun onRmsChanged(rmsdB: Float)                     {}
            override fun onBufferReceived(buffer: ByteArray?)           {}
            override fun onEndOfSpeech()                                { _grabando.value = false }
            override fun onPartialResults(partialResults: Bundle?)      {}
            override fun onEvent(eventType: Int, params: Bundle?)       {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Dicta tu entrenamiento...")
        }
        speechRecognizer?.startListening(intent)
    }

    fun detenerGrabacion() {
        speechRecognizer?.stopListening()
        _grabando.value = false
    }

    /**
     * RF03 - Extracción de Métricas:
     * Parsea el texto transcrito buscando patrones numéricos comunes.
     * Ejemplos: "corrí 5.2 kilómetros en 35 minutos"
     *           "caminé 3 km y tardé 45 minutos"
     * El usuario puede confirmar o editar los valores antes de guardar.
     */
    fun extraerMetricas(texto: String) {
        // Busca kilómetros: "5.2 km", "5 kilómetros", "5.2 kms"
        val regexKm = Regex(
            """(\d+[\.,]?\d*)\s*(?:km|kms|kilómetro[s]?|kilometro[s]?)""",
            RegexOption.IGNORE_CASE
        )
        val matchKm = regexKm.find(texto)
        if (matchKm != null) {
            _kilometros.value = matchKm.groupValues[1].replace(",", ".").toDoubleOrNull() ?: 0.0
        }

        // Busca minutos: "35 minutos", "35 min"
        val regexMin = Regex(
            """(\d+)\s*(?:minutos|min|minuto)""",
            RegexOption.IGNORE_CASE
        )
        val matchMin = regexMin.find(texto)
        if (matchMin != null) {
            _minutos.value = matchMin.groupValues[1].toIntOrNull() ?: 0
        }

        // Si el texto menciona horas, convierte a minutos
        val regexHoras = Regex("""(\d+[\.,]?\d*)\s*(?:horas?|hrs?)""", RegexOption.IGNORE_CASE)
        val matchHoras = regexHoras.find(texto)
        if (matchHoras != null && matchMin == null) {
            val horas = matchHoras.groupValues[1].replace(",", ".").toDoubleOrNull() ?: 0.0
            _minutos.value = (horas * 60).toInt()
        }
    }

    // Permite editar manualmente los valores extraídos (RF03: confirmar/editar)
    fun actualizarKilometros(valor: Double) { _kilometros.value = valor }
    fun actualizarMinutos(valor: Int)       { _minutos.value    = valor }
    fun actualizarTexto(texto: String)      { _textoTranscrito.value = texto }

    /**
     * RF04 - Persistencia de Datos + RNF04 - Verificación de red:
     * Envía la entrada al backend Node.js/Express que la inserta en MongoDB Atlas.
     * Verifica conexión a internet antes de intentar guardar.
     */
    fun guardarEntrada(onExito: () -> Unit) {
        val context = getApplication<Application>()

        // RNF04: verificar conexión antes de guardar
        if (!NetworkHelper.hayConexion(context)) {
            _mensaje.value = "Sin conexión a internet. Conéctate para guardar tu entrenamiento."
            return
        }

        if (_textoTranscrito.value.isBlank()) {
            _mensaje.value = "Primero dicta o escribe tu entrenamiento"
            return
        }

        _estadoGuardado.value = EstadoGuardado.Cargando

        val ahora = Date()
        val fmtFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fmtHora  = SimpleDateFormat("HH:mm",     Locale.getDefault())

        val request = EntradaRequest(
            titulo     = _textoTranscrito.value.take(60),  // primeras 60 chars como título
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
                    _mensaje.value = "¡Entrenamiento guardado exitosamente! 🏆"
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

    fun limpiarMensaje() { _mensaje.value = null }

    fun resetearFormulario() {
        _textoTranscrito.value  = ""
        _kilometros.value       = 0.0
        _minutos.value          = 0
        _estadoGuardado.value   = EstadoGuardado.Inactivo
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
    }
}

/** Estados posibles del proceso de guardado. */
sealed class EstadoGuardado {
    object Inactivo : EstadoGuardado()
    object Cargando : EstadoGuardado()
    object Exito    : EstadoGuardado()
    object Error    : EstadoGuardado()
}