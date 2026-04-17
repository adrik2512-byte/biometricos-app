package com.example.biometricosapp.activitys

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.biometricosapp.data.GraficaViewModel
import com.example.biometricosapp.dominios.EntradaBitacora
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

/**
 * RF05 - Visualización de Progreso:
 * Muestra dos gráficas con datos REALES de MongoDB Atlas:
 *   1. Gráfica de BARRAS → Kilómetros por sesión
 *   2. Gráfica de LÍNEAS → Minutos por sesión
 * Usa MPAndroidChart integrado mediante AndroidView (bridge Compose↔View).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraficaActivity(
    onVolver: () -> Unit,
    viewModel: GraficaViewModel = viewModel()
) {
    val entradas by viewModel.entradas.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error    by viewModel.error.collectAsState()

    // Cargar datos al abrir la pantalla
    LaunchedEffect(Unit) { viewModel.cargarEntradas() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tu Progreso", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarEntradas() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor     = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))

            when {
                cargando -> {
                    Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                error != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f)),
                        shape    = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text     = error ?: "",
                            modifier = Modifier.padding(16.dp),
                            color    = MaterialTheme.colorScheme.error,
                            style    = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                entradas.isEmpty() -> {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Aún no hay entrenamientos registrados.\n¡Agrega el primero!",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                else -> {
                    // ── GRÁFICA DE BARRAS: Kilómetros ─────────────────────────
                    TituloSeccion("Kilómetros por sesión")
                    Spacer(Modifier.height(8.dp))
                    GraficaBarras(entradas = entradas)

                    Spacer(Modifier.height(32.dp))

                    // ── GRÁFICA DE LÍNEAS: Minutos ─────────────────────────────
                    TituloSeccion("Minutos por sesión")
                    Spacer(Modifier.height(8.dp))
                    GraficaLineas(entradas = entradas)

                    Spacer(Modifier.height(32.dp))

                    // ── RESUMEN ESTADÍSTICO ────────────────────────────────────
                    ResumenEstadistico(entradas = entradas)

                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(
        text  = texto,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
}

/**
 * Gráfica de barras usando MPAndroidChart via AndroidView.
 * Muestra kilómetros recorridos en cada sesión de entrenamiento.
 */
@Composable
private fun GraficaBarras(entradas: List<EntradaBitacora>) {
    val verde   = Color(0xFF00E676).toArgb()
    val blanco  = Color(0xFFE0E0E0).toArgb()
    val fondo   = Color(0xFF1E1E1E).toArgb()
    val labels  = entradas.map { it.fecha.takeLast(5) }   // "MM-dd"

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        factory  = { ctx ->
            BarChart(ctx).apply {
                setBackgroundColor(fondo)
                description.isEnabled = false
                legend.isEnabled      = false
                setTouchEnabled(true)
                setDrawGridBackground(false)

                // Eje X
                xAxis.apply {
                    position         = XAxis.XAxisPosition.BOTTOM
                    textColor        = blanco
                    gridColor        = Color(0xFF333333).toArgb()
                    valueFormatter   = IndexAxisValueFormatter(labels)
                    granularity      = 1f
                    setDrawGridLines(false)
                }
                // Eje Y izquierdo
                axisLeft.apply {
                    textColor  = blanco
                    gridColor  = Color(0xFF333333).toArgb()
                    axisMinimum = 0f
                }
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val barEntries = entradas.mapIndexed { i, e ->
                BarEntry(i.toFloat(), e.kilometros.toFloat())
            }
            val dataSet = BarDataSet(barEntries, "Kilómetros").apply {
                color      = verde
                valueTextColor = blanco
                valueTextSize  = 10f
            }
            chart.data = BarData(dataSet)
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            chart.invalidate()
        }
    )
}

@Composable
fun BarChart(x0: Context) {
    TODO("Not yet implemented")
}

/**
 * Gráfica de líneas usando MPAndroidChart via AndroidView.
 * Muestra la evolución del tiempo de entrenamiento en cada sesión.
 */
@Composable
private fun GraficaLineas(entradas: List<EntradaBitacora>) {
    val verde   = Color(0xFF00E676).toArgb()
    val blanco  = Color(0xFFE0E0E0).toArgb()
    val fondo   = Color(0xFF1E1E1E).toArgb()
    val labels  = entradas.map { it.fecha.takeLast(5) }

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        factory  = { ctx ->
            LineChart(ctx).apply {
                setBackgroundColor(fondo)
                description.isEnabled = false
                legend.isEnabled      = false
                setTouchEnabled(true)
                setDrawGridBackground(false)

                xAxis.apply {
                    position       = XAxis.XAxisPosition.BOTTOM
                    textColor      = blanco
                    granularity    = 1f
                    valueFormatter = IndexAxisValueFormatter(labels)
                    setDrawGridLines(false)
                }
                axisLeft.apply {
                    textColor   = blanco
                    axisMinimum = 0f
                }
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val lineEntries = entradas.mapIndexed { i, e ->
                Entry(i.toFloat(), e.minutos.toFloat())
            }
            val dataSet = LineDataSet(lineEntries, "Minutos").apply {
                color          = verde
                setCircleColor(verde)
                valueTextColor = blanco
                valueTextSize  = 10f
                lineWidth      = 2.5f
                circleRadius   = 4f
                mode           = LineDataSet.Mode.CUBIC_BEZIER
            }
            chart.data = LineData(dataSet)
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            chart.invalidate()
        }
    )
}

@Composable
fun LineChart(x0: Context) {
    TODO("Not yet implemented")
}

/** Tarjeta con totales y promedios calculados desde los datos reales. */
@Composable
private fun ResumenEstadistico(entradas: List<EntradaBitacora>) {
    val totalKm   = entradas.sumOf { it.kilometros }
    val totalMin  = entradas.sumOf { it.minutos }
    val promedioKm= if (entradas.isNotEmpty()) totalKm / entradas.size else 0.0
    val sesiones  = entradas.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape    = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Resumen estadístico", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            FilaEstadistica("Sesiones registradas", "$sesiones")
            FilaEstadistica("Kilómetros totales",   "%.1f km".format(totalKm))
            FilaEstadistica("Tiempo total",         "$totalMin min")
            FilaEstadistica("Promedio por sesión",  "%.1f km".format(promedioKm))
        }
    }
}

@Composable
private fun FilaEstadistica(etiqueta: String, valor: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
        Text(valor, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}