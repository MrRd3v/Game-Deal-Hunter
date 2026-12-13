package com.ramon.trackerwishlist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ramon.trackerwishlist.data.local.AppDatabase
import com.ramon.trackerwishlist.data.model.Usuario
import kotlinx.coroutines.launch

// ViewModel del Login: comprueba si el usuario existe en Room o lo registra
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioDao = AppDatabase.obtenerBaseDatos(application).usuarioDao()

    private val _campoVacio = MutableLiveData<Boolean>()
    val campoVacio: LiveData<Boolean> get() = _campoVacio

    private val _usuarioAccede = MutableLiveData<String>()
    val usuarioAccede: LiveData<String> get() = _usuarioAccede

    private val _usuarioNoExiste = MutableLiveData<String>()
    val usuarioNoExiste: LiveData<String> get() = _usuarioNoExiste

    // Valida el campo y consulta en Room mediante corrutina si el perfil ya existe
    fun procesarAcceso(nombre: String) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) {
            _campoVacio.value = true
            return
        }

        viewModelScope.launch {
            val usuario = usuarioDao.obtenerUsuario(nombreLimpio)
            if (usuario != null) {
                _usuarioAccede.value = usuario.nombreUsuario
            } else {
                _usuarioNoExiste.value = nombreLimpio
            }
        }
    }

    // Inserta el nuevo usuario en Room y permite el acceso al Dashboard
    fun crearUsuario(nombre: String) {
        val nombreLimpio = nombre.trim()
        viewModelScope.launch {
            val nuevoUsuario = Usuario(nombreUsuario = nombreLimpio)
            usuarioDao.insertarUsuario(nuevoUsuario)
            _usuarioAccede.value = nombreLimpio
        }
    }
}
