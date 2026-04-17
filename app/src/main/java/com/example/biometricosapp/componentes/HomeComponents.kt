package com.example.biometricosapp.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.biometricosapp.dominios.EntradaBitacora

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeHeaders(
    modifier      : Modifier = Modifier,
    title         : String   = "Bitácora",
    onSearchClick : () -> Unit = {},
    onProfile     : () -> Unit = {}
) {
    TopAppBar(
        title = {
            AppTitle(
                text      = title,
                modifier  = Modifier.padding(start = 8.dp),
                textAlign = TextAlign.Start
            )
        },
        actions = {
            // Ícono de gráfica → navega a progreso (más semántico que "buscar")
            IconButton(onClick = onSearchClick) {
                Icon(imageVector = Icons.Default.BarChart, contentDescription = "Ver progreso")
            }
            IconButton(onClick = onProfile) {
                Icon(imageVector = Icons.Default.Person, contentDescription = "Perfil")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor         = MaterialTheme.colorScheme.background,
            titleContentColor      = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun WelcomeCard(
    nombreUsuario      : String,
    modifier           : Modifier = Modifier,
    activityGraphContent: @Composable () -> Unit = {
        Text(
            text     = "Toca el ícono 📊 para ver tu progreso",
            style    = MaterialTheme.typography.bodySmall,
            color    = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape    = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text  = "Bienvenido, $nombreUsuario 🏃",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text  = "Registra tu entrenamiento de hoy",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            activityGraphContent()
        }
    }
}

@Composable
fun LogEntryCard(
    entrada  : EntradaBitacora,
    modifier : Modifier = Modifier,
    onClick  : () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape  = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            // Fecha / hora
            Column(modifier = Modifier.width(64.dp)) {
                Text(
                    text  = entrada.fecha.takeLast(5),   // "MM-dd"
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text  = entrada.hora,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            // Título, resumen y métricas
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = entrada.titulo,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entrada.resumen.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text  = entrada.resumen,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 2
                    )
                }
                // Muestra métricas si existen
                if (entrada.kilometros > 0 || entrada.minutos > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (entrada.kilometros > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DirectionsRun, null,
                                    modifier = Modifier.padding(end = 2.dp),
                                    tint = MaterialTheme.colorScheme.primary)
                                Text("%.1f km".format(entrada.kilometros),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        if (entrada.minutos > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, null,
                                    modifier = Modifier.padding(end = 2.dp),
                                    tint = MaterialTheme.colorScheme.secondary)
                                Text("${entrada.minutos} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewEntryFAB(
    onClick  : () -> Unit,
    modifier : Modifier = Modifier
) {
    FloatingActionButton(
        onClick        = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor   = MaterialTheme.colorScheme.onPrimary,
        shape          = RoundedCornerShape(16.dp),
        modifier       = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Nueva entrada")
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Nueva entrada", style = MaterialTheme.typography.labelMedium)
        }
    }
}