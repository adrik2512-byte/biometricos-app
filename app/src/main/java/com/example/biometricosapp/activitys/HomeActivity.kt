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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.biometricosapp.componentes.HomeHeaders
import com.example.biometricosapp.componentes.LogEntryCard
import com.example.biometricosapp.componentes.NewEntryFAB
import com.example.biometricosapp.componentes.WelcomeCard
import com.example.biometricosapp.network.EntradaBitacora

@Composable
fun HomeActivity(
    onNuevaEntrada: () -> Unit,
    onVerGrafica  : () -> Unit
) {
    val context = LocalContext.current

    val entradasEjemplo = remember {
        listOf(
            EntradaBitacora(fecha = "2024-06-03", hora = "08:00",
                titulo = "Carrera matutina", resumen = "Corrí 5 km en 28 minutos",
                kilometros = 5.0, minutos = 28),
            EntradaBitacora(fecha = "2024-06-02", hora = "07:30",
                titulo = "Entrenamiento de fuerza", resumen = "Sesión de pesas, 45 minutos",
                kilometros = 0.0, minutos = 45),
            EntradaBitacora(fecha = "2024-06-01", hora = "09:00",
                titulo = "Rodaje largo", resumen = "Rodaje de 12 km en 65 minutos",
                kilometros = 12.0, minutos = 65)
        )
    }

    Scaffold(
        floatingActionButton = {
            NewEntryFAB(onClick = onNuevaEntrada, modifier = Modifier.padding(16.dp))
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
                onSearchClick = onVerGrafica,
                onProfile     = {
                    Toast.makeText(context, "Perfil del atleta", Toast.LENGTH_SHORT).show()
                }
            )
            LazyColumn(
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { WelcomeCard(nombreUsuario = "Atleta") }
                items(entradasEjemplo) { entrada ->
                    LogEntryCard(
                        entrada = entrada,
                        onClick = {
                            Toast.makeText(context,
                                "${entrada.kilometros} km · ${entrada.minutos} min",
                                Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}
