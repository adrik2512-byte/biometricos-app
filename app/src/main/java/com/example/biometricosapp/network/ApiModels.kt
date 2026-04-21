package com.example.biometricosapp.network

import com.google.gson.annotations.SerializedName

// ── Modelo que se guarda en MongoDB Atlas ────────────────────────────────────
data class EntradaBitacora(
    @SerializedName("_id")        val id        : String? = null,
    @SerializedName("titulo")     val titulo    : String  = "",
    @SerializedName("resumen")    val resumen   : String  = "",
    @SerializedName("kilometros") val kilometros: Double  = 0.0,
    @SerializedName("minutos")    val minutos   : Int     = 0,
    @SerializedName("fecha")      val fecha     : String  = "",
    @SerializedName("hora")       val hora      : String  = ""
)

// ── Lo que Android ENVÍA al backend (POST /api/entradas) ─────────────────────
data class EntradaRequest(
    @SerializedName("titulo")     val titulo    : String,
    @SerializedName("resumen")    val resumen   : String,
    @SerializedName("kilometros") val kilometros: Double,
    @SerializedName("minutos")    val minutos   : Int,
    @SerializedName("fecha")      val fecha     : String,
    @SerializedName("hora")       val hora      : String
)

// ── Lo que el backend RESPONDE al guardar (POST) ─────────────────────────────
data class EntradaResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data   : EntradaBitacora?
)

// ── Lo que el backend RESPONDE al consultar historial (GET) ──────────────────
data class ListaEntradasResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data   : List<EntradaBitacora>
)
