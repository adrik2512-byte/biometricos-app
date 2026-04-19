package com.example.biometricosapp.dominios

import com.google.gson.annotations.SerializedName

data class EntradaRequest(
    @SerializedName("titulo")     val titulo    : String,
    @SerializedName("resumen")    val resumen   : String,
    @SerializedName("kilometros") val kilometros: Double,
    @SerializedName("minutos")    val minutos   : Int,
    @SerializedName("fecha")      val fecha     : String,
    @SerializedName("hora")       val hora      : String
)


data class EntradaResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data   : EntradaBitacora?
)


data class ListaEntradasResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data   : List<EntradaBitacora>
)