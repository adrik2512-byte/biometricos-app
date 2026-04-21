package com.example.biometricosapp.activitys

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.biometricosapp.viewModels.EstadoGuardado
import com.example.biometricosapp.viewModels.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroVozActivity(
    onVolver: () -> Unit,
    viewModel: RegistroViewModel = viewModel()
) {
    val context       = LocalContext.current
    val textoDict     by viewModel.textoTranscrito.collectAsState()
    val grabando      by viewModel.grabando.collectAsState()
    val km            by viewModel.kilometros.collectAsState()
    val min           by viewModel.minutos.collectAsState()
    val estadoGuardar by viewModel.estadoGuardado.collectAsState()
    val mensaje       by viewModel.mensaje.collectAsState()


    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.setGrabando(false)
        if (result.resultCode == Activity.RESULT_OK) {
            val texto = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull() ?: ""
            if (texto.isNotBlank()) {
                viewModel.actualizarTexto(texto)
                viewModel.extraerMetricas(texto)
            } else {
                Toast.makeText(context, "No se detectó texto, intenta de nuevo", Toast.LENGTH_SHORT).show()
            }
        }
    }


    fun lanzarVoz() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Dicta tu entrenamiento...")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        viewModel.setGrabando(true)
        speechLauncher.launch(intent)
    }


    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            lanzarVoz()
        } else {
            viewModel.setGrabando(false)
            Toast.makeText(
                context,
                "Activa el micrófono en Ajustes → Aplicaciones → BiometricosApp → Permisos",
                Toast.LENGTH_LONG
            ).show()
        }
    }


    fun onMicClick() {
        val tienePermiso = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) lanzarVoz()
        else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }


    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.limpiarMensaje()
        }
    }
    LaunchedEffect(estadoGuardar) {
        if (estadoGuardar is EstadoGuardado.Exito) {
            viewModel.resetearFormulario()
            onVolver()
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Entrenamiento", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = MaterialTheme.colorScheme.background,
                    titleContentColor          = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                text  = if (grabando) "Escuchando… habla ahora" else "Presiona el micrófono y dicta tu entrenamiento",
                style = MaterialTheme.typography.bodyLarge,
                color = if (grabando) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Spacer(Modifier.height(32.dp))

            BotonMicrofono(grabando = grabando, onClick = { onMicClick() })

            Spacer(Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape    = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Texto transcrito", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value         = textoDict,
                        onValueChange = { viewModel.actualizarTexto(it) },
                        placeholder   = { Text("El texto de tu dictado aparecerá aquí…") },
                        modifier      = Modifier.fillMaxWidth().height(120.dp),
                        maxLines      = 5
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape    = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Métricas detectadas (confirma o edita)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value         = if (km == 0.0) "" else km.toString(),
                            onValueChange = { v -> v.toDoubleOrNull()?.let { viewModel.actualizarKilometros(it) } },
                            label         = { Text("Kilómetros") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier      = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value         = if (min == 0) "" else min.toString(),
                            onValueChange = { v -> v.toIntOrNull()?.let { viewModel.actualizarMinutos(it) } },
                            label         = { Text("Minutos") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier      = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick  = { viewModel.guardarEntrada(onVolver) },
                enabled  = estadoGuardar !is EstadoGuardado.Cargando && textoDict.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape    = RoundedCornerShape(16.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (estadoGuardar is EstadoGuardado.Cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardando en MongoDB Atlas…")
                } else {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar entrenamiento", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun BotonMicrofono(grabando: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = if (grabando) 1.12f else 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label         = "scale"
    )
    val colorFondo by animateColorAsState(
        targetValue = if (grabando) Color(0xFF00E676) else Color(0xFF2C2C2C),
        label       = "color"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(130.dp).scale(scale).background(colorFondo, CircleShape)
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(130.dp)) {
            Icon(
                imageVector        = if (grabando) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = if (grabando) "Grabando…" else "Iniciar grabación",
                tint               = if (grabando) Color.Black else Color(0xFF00E676),
                modifier           = Modifier.size(56.dp)
            )
        }
    }
}
