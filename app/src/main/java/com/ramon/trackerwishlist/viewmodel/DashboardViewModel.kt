package com.ramon.trackerwishlist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ramon.trackerwishlist.data.local.AppDatabase
import kotlinx.coroutines.launch

/*
 * ViewModel para la Pantalla 2 (Dashboard).
 * Gestiona la consulta a Room para obtener el número de juegos en la Wishlist del usuario activo.
 */
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val wishlistDao = AppDatabase.obtenerBaseDatos(application).wishlistDao()

    private val _totalWishlist = MutableLiveData<Int>()
    val totalWishlist: LiveData<Int> get() = _totalWishlist

    //Consulta asíncrona a Room para contar los juegos asociados exclusivamente al usuario activo.
    fun cargarConteoWishlist(usuario: String) {
        viewModelScope.launch {
            val total = wishlistDao.contarJuegos(usuario)
            _totalWishlist.value = total
        }
    }
}
