package com.ramon.trackerwishlist.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
/*
 * Cliente singleton para la conexión Retrofit con la API de CheapShark.
 * Añade la cabecera User-Agent requerida por el servidor para evitar errores 400 Bad Request.
 */
object ClienteRetrofit {

    private const val BASE_URL = "https://www.cheapshark.com/api/1.0/"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val peticion = chain.request().newBuilder()
                .header("User-Agent", "DealHunter (ramon.b@mrrdev.com)")
                .build()
            chain.proceed(peticion)
        }
        .build()

    val api: ApiCheapShark by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiCheapShark::class.java)
    }
}
