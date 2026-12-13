package com.ramon.trackerwishlist.data.remote

import com.ramon.trackerwishlist.data.model.Deal
import com.ramon.trackerwishlist.data.model.GameDetailResponse
import com.ramon.trackerwishlist.data.model.Store
import retrofit2.http.GET
import retrofit2.http.Query


//Interfaz Retrofit para interactuar con la API de CheapShark.
interface ApiCheapShark {

    //Obtenemos el listado de ofertas paginado y filtrado por título.
    @GET("deals")
    suspend fun obtenerOfertas(
        @Query("pageNumber") pageNumber: Int,
        @Query("pageSize") pageSize: Int = 20,
        @Query("title") title: String? = null
    ): List<Deal>

    //Obtenemos la información de un juego específico a través de su gameID.
    @GET("games")
    suspend fun obtenerDetalleJuego(
        @Query("id") gameId: String
    ): GameDetailResponse

    //Obtenemos la lista de tiendas en las que se encuentra el juego
    @GET("stores")
    suspend fun obtenerTiendas(): List<Store>
}
