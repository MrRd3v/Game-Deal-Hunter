package com.ramon.trackerwishlist.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ramon.trackerwishlist.data.model.Deal
import com.ramon.trackerwishlist.data.remote.ClienteRetrofit
import kotlinx.coroutines.launch

// ViewModel del Catálogo: descarga ofertas paginadas de CheapShark sin repetir títulos
class CatalogoViewModel : ViewModel() {

    private val api = ClienteRetrofit.api

    private val _listaJuegos = MutableLiveData<List<Deal>>()
    val listaJuegos: LiveData<List<Deal>> get() = _listaJuegos

    private val _cargandoInicial = MutableLiveData<Boolean>()
    val cargandoInicial: LiveData<Boolean> get() = _cargandoInicial

    private val _cargandoPaginacion = MutableLiveData<Boolean>()
    val cargandoPaginacion: LiveData<Boolean> get() = _cargandoPaginacion

    private val _errorRed = MutableLiveData<Boolean>()
    val errorRed: LiveData<Boolean> get() = _errorRed

    private var paginaActual = 0
    private val tamanoPagina = 30
    private var busquedaActual: String? = null
    private var finDeCatalogo = false
    private val listaAcumulada = mutableListOf<Deal>()

    init {
        cargarCatalogo(reiniciar = true)
    }

    // Filtra por título reiniciando la paginación desde la página 0
    fun buscar(query: String) {
        val texto = query.trim()
        busquedaActual = if (texto.isEmpty()) null else texto
        cargarCatalogo(reiniciar = true)
    }

    // Pide el siguiente bloque de resultados cuando el usuario llega al final del scroll
    fun cargarSiguientePagina() {
        if (_cargandoInicial.value == true || _cargandoPaginacion.value == true || finDeCatalogo) {
            return
        }
        cargarCatalogo(reiniciar = false)
    }

    // Reintenta la petición tras un error de red
    fun reintentar() {
        cargarCatalogo(reiniciar = listaAcumulada.isEmpty())
    }

    private fun cargarCatalogo(reiniciar: Boolean) {
        viewModelScope.launch {
            if (reiniciar) {
                paginaActual = 0
                finDeCatalogo = false
                listaAcumulada.clear()
                _cargandoInicial.value = true
                _errorRed.value = false
            } else {
                _cargandoPaginacion.value = true
            }

            try {
                // Pedimos páginas hasta añadir algún título nuevo (máximo 3 intentos por scroll)
                var intentos = 0
                var nuevosAgregados = 0

                while (nuevosAgregados == 0 && !finDeCatalogo && intentos < 3) {
                    val ofertasDescargadas = api.obtenerOfertas(
                        pageNumber = paginaActual,
                        pageSize = tamanoPagina,
                        title = busquedaActual
                    )

                    if (ofertasDescargadas.isEmpty()) {
                        finDeCatalogo = true
                    } else {
                        nuevosAgregados += agregarSinDuplicados(ofertasDescargadas)
                        paginaActual++
                        if (ofertasDescargadas.size < tamanoPagina) {
                            finDeCatalogo = true
                        }
                    }
                    intentos++
                }

                _listaJuegos.value = listaAcumulada.toList()
                _errorRed.value = false
            } catch (e: Exception) {
                e.printStackTrace()
                if (listaAcumulada.isEmpty()) {
                    _errorRed.value = true
                }
            } finally {
                _cargandoInicial.value = false
                _cargandoPaginacion.value = false
            }
        }
    }

    // Añadimos solo títulos únicos a la lista, quedándonos con la oferta más barata
    private fun agregarSinDuplicados(nuevasOfertas: List<Deal>): Int {
        var contadorNuevos = 0

        for (oferta in nuevasOfertas) {
            val indice = listaAcumulada.indexOfFirst {
                it.title.equals(oferta.title, ignoreCase = true)
            }

            if (indice == -1) {
                listaAcumulada.add(oferta)
                contadorNuevos++
            } else {
                val precioNuevo = oferta.salePrice.toDoubleOrNull() ?: Double.MAX_VALUE
                val precioGuardado = listaAcumulada[indice].salePrice.toDoubleOrNull() ?: Double.MAX_VALUE
                if (precioNuevo < precioGuardado) {
                    listaAcumulada[indice] = oferta
                }
            }
        }

        return contadorNuevos
    }
}
