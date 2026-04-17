package com.example.biometricosapp.dominios

import com.google.gson.annotations.SerializedName

/**
 * DTO para enviar una nueva entrada al backend Node.js/Express.
 * Los nombres con @SerializedName coinciden exactamente con el
 * esquema JSON que espera la API REST.
 */
data class EntradaRequest(
    @SerializedName("titulo")     val titulo    : String,
    @SerializedName("resumen")    val resumen   : String,
    @SerializedName("kilometros") val kilometros: Double,
    @SerializedName("minutos")    val minutos   : Int,
    @SerializedName("fecha")      val fecha     : String,
    @SerializedName("hora")       val hora      : String
)

/**
 * DTO de respuesta al crear una entrada. El backend devuelve
 * el objeto insertado con su _id de MongoDB.
 */
data class EntradaResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data   : EntradaBitacora?
)

/**
 * DTO de respuesta para la lista de entradas (para la gráfica).
 */
data class ListaEntradasResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data   : List<EntradaBitacora>
)