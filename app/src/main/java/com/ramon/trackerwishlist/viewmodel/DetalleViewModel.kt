package com.ramon.trackerwishlist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ramon.trackerwishlist.data.local.AppDatabase
import com.ramon.trackerwishlist.data.model.GameDetailResponse
import com.ramon.trackerwishlist.data.model.JuegoWishlist
import com.ramon.trackerwishlist.data.remote.ClienteRetrofit
import kotlinx.coroutines.launch

// ViewModel compartido por las 3 pestañas del detalle del videojuego
class DetalleViewModel(application: Application) : AndroidViewModel(application) {

    private val api = ClienteRetrofit.api
    private val wishlistDao = AppDatabase.obtenerBaseDatos(application).wishlistDao()

    private val _detalleJuego = MutableLiveData<GameDetailResponse?>()
    val detalleJuego: LiveData<GameDetailResponse?> get() = _detalleJuego

    private val _mapaTiendas = MutableLiveData<Map<String, String>>()
    val mapaTiendas: LiveData<Map<String, String>> get() = _mapaTiendas

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> get() = _cargando

    private val _enWishlist = MutableLiveData<Boolean>()
    val enWishlist: LiveData<Boolean> get() = _enWishlist

    var usuarioActual = ""
    var gameIdActual = ""
    var tituloActual = ""
    var imagenActual = ""
    var precioOriginalActual = ""
    var precioRebajadoActual = ""

    // Recibe los datos del juego seleccionado y lanza la carga de API y Room
    fun inicializar(
        usuario: String,
        gameId: String,
        titulo: String,
        imagen: String,
        precioOriginal: String,
        precioRebajado: String
    ) {
        usuarioActual = usuario
        gameIdActual = gameId
        tituloActual = titulo
        imagenActual = imagen
        precioOriginalActual = precioOriginal
        precioRebajadoActual = precioRebajado

        verificarWishlist()
        cargarDatosApi()
    }

    // Comprueba en Room si el juego está guardado en la wishlist del usuario
    fun verificarWishlist() {
        viewModelScope.launch {
            val existe = wishlistDao.estaEnWishlist(usuarioActual, gameIdActual)
            _enWishlist.value = existe
        }
    }

    // Descarga el listado de tiendas y el detalle completo del juego desde CheapShark
    private fun cargarDatosApi() {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val tiendas = api.obtenerTiendas()
                val mapa = mutableMapOf<String, String>()
                for (tienda in tiendas) {
                    mapa[tienda.storeID] = tienda.storeName
                }
                _mapaTiendas.value = mapa

                val respuesta = api.obtenerDetalleJuego(gameIdActual)
                _detalleJuego.value = respuesta
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _cargando.value = false
            }
        }
    }

    // Añade o elimina el juego en Room y actualiza el estado al instante
    fun alternarWishlist() {
        viewModelScope.launch {
            val yaGuardado = _enWishlist.value ?: false
            if (yaGuardado) {
                wishlistDao.eliminarPorGameId(usuarioActual, gameIdActual)
                _enWishlist.value = false
            } else {
                val nuevoJuego = JuegoWishlist(
                    usuario = usuarioActual,
                    gameId = gameIdActual,
                    titulo = tituloActual,
                    imagen = imagenActual,
                    precioOriginal = precioOriginalActual,
                    precioRebajado = precioRebajadoActual
                )
                wishlistDao.guardarJuego(nuevoJuego)
                _enWishlist.value = true
            }
        }
    }
}
