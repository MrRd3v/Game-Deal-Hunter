package com.ramon.trackerwishlist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ramon.trackerwishlist.data.local.AppDatabase
import com.ramon.trackerwishlist.data.model.JuegoWishlist
import kotlinx.coroutines.launch

/*
 * ViewModel para la Pantalla 4: Mi Wishlist.
 * Maneja la lectura local desde Room filtrada por el usuario activo,
 * la búsqueda en tiempo real y el borrado (Swipe to Delete).
 */
class WishlistViewModel(application: Application) : AndroidViewModel(application) {

    private val wishlistDao = AppDatabase.obtenerBaseDatos(application).wishlistDao()

    private val _juegosWishlist = MutableLiveData<List<JuegoWishlist>>()
    val juegosWishlist: LiveData<List<JuegoWishlist>> get() = _juegosWishlist

    private var listaCompleta = listOf<JuegoWishlist>()
    private var usuarioActual: String = ""
    private var filtroActual: String = ""

    //Carga de Room todos los juegos asociados exclusivamente al usuario activo.
    fun cargarWishlist(usuario: String) {
        usuarioActual = usuario
        viewModelScope.launch {
            listaCompleta = wishlistDao.obtenerWishlist(usuario)
            aplicarFiltro(filtroActual)
        }
    }

    //Filtra los juegos locales en tiempo real según el texto escrito por el usuario.
    fun filtrar(texto: String) {
        filtroActual = texto
        aplicarFiltro(texto)
    }

    private fun aplicarFiltro(texto: String) {
        if (texto.isBlank()) {
            _juegosWishlist.value = listaCompleta
        } else {
            val filtrados = listaCompleta.filter {
                it.titulo.contains(texto, ignoreCase = true)
            }
            _juegosWishlist.value = filtrados
        }
    }

    //Elimina el juego de Room.
    fun eliminarJuego(juego: JuegoWishlist) {
        viewModelScope.launch {
            wishlistDao.eliminarJuego(juego)
            cargarWishlist(usuarioActual)
        }
    }

    //Vuelve a insertar el juego en Room si el usuario pulsa "Deshacer" en el Snackbar.
    fun restaurarJuego(juego: JuegoWishlist) {
        viewModelScope.launch {
            wishlistDao.guardarJuego(juego)
            cargarWishlist(usuarioActual)
        }
    }
}
