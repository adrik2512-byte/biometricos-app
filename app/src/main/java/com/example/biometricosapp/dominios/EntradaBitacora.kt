package com.example.biometricosapp.dominios

/**
 * Modelo de dominio de una entrada de bitácora de entrenamiento.
 * Se añadieron los campos numéricos (kilometros, minutos) que son
 * requeridos por RF03 (extracción de métricas) y RF05 (gráficas).
 * El campo _id es opcional porque MongoDB lo genera al insertar.
 */
data class EntradaBitacora(
    val _id       : String? = null,   // ID generado por MongoDB Atlas
    val fecha     : String  = "",     // "2024-06-01"
    val hora      : String  = "",     // "08:30"
    val titulo    : String  = "",     // Texto libre dictado
    val resumen   : String  = "",     // Texto completo transcrito
    val kilometros: Double  = 0.0,    // RD01 - distancia en km
    val minutos   : Int     = 0       // RD01 - tiempo en minutos
)