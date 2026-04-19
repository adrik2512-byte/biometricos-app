package com.example.biometricosapp.dominios

data class EntradaBitacora(
    val _id       : String? = null,   // ID generado por MongoDB Atlas
    val fecha     : String  = "",     // "2024-06-01"
    val hora      : String  = "",     // "08:30"
    val titulo    : String  = "",     // Texto libre dictado
    val resumen   : String  = "",     // Texto completo transcrito
    val kilometros: Double  = 0.0,    // RD01 - distancia en km
    val minutos   : Int     = 0       // RD01 - tiempo en minutos
)