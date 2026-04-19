package com.example.biometricosapp.network

import com.example.biometricosapp.dominios.EntradaRequest
import com.example.biometricosapp.dominios.EntradaResponse
import com.example.biometricosapp.dominios.ListaEntradasResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST


interface ApiService {

    @POST("entradas")
    suspend fun crearEntrada(@Body entrada: EntradaRequest): Response<EntradaResponse>

    @GET("entradas")
    suspend fun obtenerEntradas(): Response<ListaEntradasResponse>
}