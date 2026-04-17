package com.example.biometricosapp.activitys

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.biometricosapp.componentes.HomeHeaders
import com.example.biometricosapp.componentes.LogEntryCard
import com.example.biometricosapp.componentes.NewEntryFAB
import com.example.biometricosapp.componentes.WelcomeCard
import com.example.biometricosapp.dominios.EntradaBitacora

/**
 * Pantalla principal.
 * CAMBIOS RESPECTO AL ORIGINAL:
 * - Se añadió estado de navegación: 'pantalla' controla qué screen mostrar
 *   sin usar un NavController completo (simplicidad para el proyecto).
 * - El FAB ahora navega a RegistroActivity (antes solo mostraba un Toast).
 * - El ícono de búsqueda en el header navega a GraficaActivity.
 * - La lista de entradas viene de datos de ejemplo (en producción vendría del ViewModel).
 */
@Composable
fun HomeActivity() {
    var pantalla by remember { mutableStateOf(Pantalla.Home) }

    when (pantalla) {
        Pantalla.Home     -> HomeScreen(
            onNuevaEntrada = { pantalla = Pantalla.Registro },
            onVerGrafica   = { pantalla = Pantalla.Grafica }
        )
        Pantalla.Registro -> RegistroActivity(
            onVolver = { pantalla = Pantalla.Home }
        )
        Pantalla.Grafica  -> GraficaActivity(
            onVolver = { pantalla = Pantalla.Home }
        )
    }
}

private enum class Pantalla { Home, Registro, Grafica }

@Composable
private fun HomeScreen(
    onNuevaEntrada: () -> Unit,
    onVerGrafica  : () -> Unit
) {
    val context = LocalContext.current

    // Entradas de ejemplo mientras no hay datos reales (la lista real viene de MongoDB)
    val entradasEjemplo = remember {
        listOf(
            EntradaBitacora(fecha = "2024-06-03", hora = "08:00",
                titulo  = "Carrera matutina",
                resumen = "Corrí 5 km en 28 minutos",
                kilometros = 5.0, minutos = 28),
            EntradaBitacora(fecha = "2024-06-02", hora = "07:30",
                titulo  = "Entrenamiento de fuerza",
                resumen = "Sesión de pesas, 45 minutos",
                kilometros = 0.0, minutos = 45),
            EntradaBitacora(fecha = "2024-06-01", hora = "09:00",
                titulo  = "Rodaje largo",
                resumen = "Rodaje de 12 km en 65 minutos",
                kilometros = 12.0, minutos = 65)
        )
    }

    Scaffold(
        floatingActionButton = {
            NewEntryFAB(
                onClick  = onNuevaEntrada,  // Ahora navega a RegistroActivity
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            HomeHeaders(
                title         = "Bitácora",
                onSearchClick = onVerGrafica,     // Ícono lupa → gráfica de progreso
                onProfile     = {
                    Toast.makeText(context, "Perfil del atleta", Toast.LENGTH_SHORT).show()
                }
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    WelcomeCard(nombreUsuario = "Atleta")
                }
                items(entradasEjemplo) { entrada ->
                    LogEntryCard(
                        entrada = entrada,
                        onClick = {
                            Toast.makeText(
                                context,
                                "${entrada.kilometros} km · ${entrada.minutos} min",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        }
    }
}