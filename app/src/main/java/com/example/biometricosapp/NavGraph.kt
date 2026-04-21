package com.example.biometricosapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.biometricosapp.activitys.GraficaActivity
import com.example.biometricosapp.activitys.HomeActivity
import com.example.biometricosapp.activitys.RegistroVozActivity

object Rutas {
    const val HOME     = "home"
    const val REGISTRO = "registro"
    const val GRAFICA  = "grafica"
}

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController    = navController,
        startDestination = Rutas.HOME
    ) {
        composable(Rutas.HOME) {
            HomeActivity(
                onNuevaEntrada = { navController.navigate(Rutas.REGISTRO) },
                onVerGrafica   = { navController.navigate(Rutas.GRAFICA)  }
            )
        }
        composable(Rutas.REGISTRO) {
            RegistroVozActivity(
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.GRAFICA) {
            GraficaActivity(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
