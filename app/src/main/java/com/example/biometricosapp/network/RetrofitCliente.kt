package com.example.biometricosapp.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * ══════════════════════════════════════════════════════════════════
     * SOLUCIÓN AL ERROR: "Failed to connect to /IP:3000"
     *
     * CAUSA: El router asigna IPs dinámicas. Tu IP cambió o el teléfono
     * y la PC no están en la misma red WiFi.
     *
     * CHECKLIST COMPLETO:
     *
     * 1. CONFIRMAR LA IP ACTUAL DE TU PC:
     *    - Windows: abre CMD → escribe "ipconfig"
     *              busca "Adaptador de LAN inalámbrica Wi-Fi"
     *              copia "Dirección IPv4" (ej: 192.168.100.62)
     *    - Mac/Linux: abre Terminal → escribe "ifconfig"
     *              busca "inet" en "en0" o "wlan0"
     *
     * 2. VERIFICAR QUE NODE.JS ESCUCHA EN 0.0.0.0 (no solo localhost):
     *    En server.js debe ser:
     *      app.listen(3000, '0.0.0.0', () => {...})
     *    NO:
     *      app.listen(3000, 'localhost', () => {...})   ← solo acepta conexiones locales
     *      app.listen(3000)                            ← puede fallar en algunas configs
     *
     * 3. FIREWALL DE WINDOWS: debe permitir el puerto 3000
     *    Panel de control → Firewall → Reglas de entrada → Nueva regla
     *    → Puerto → TCP → 3000 → Permitir
     *    O temporalmente: desactiva el firewall para redes privadas
     *
     * 4. MISMA RED WIFI: el celular y la PC deben estar en el mismo router.
     *    Verifica que el celular NO use datos móviles.
     *
     * 5. PROBAR DESDE EL CELULAR:
     *    Abre el navegador del celular y escribe:
     *      http://192.168.100.62:3000/api/entradas
     *    Si carga → la red está bien, el problema es solo en la app.
     *    Si no carga → problema de red/firewall.
     * ══════════════════════════════════════════════════════════════════
     */
    private const val BASE_URL = "http://192.168.100.62:3000/api/"
    //                                  ↑ Reemplaza con tu IP actual si cambió

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
