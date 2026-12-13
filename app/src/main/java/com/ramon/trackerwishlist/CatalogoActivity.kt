package com.ramon.trackerwishlist

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ramon.trackerwishlist.adapter.CatalogoAdapter
import com.ramon.trackerwishlist.data.model.Deal
import com.ramon.trackerwishlist.databinding.ActivityCatalogoBinding
import com.ramon.trackerwishlist.viewmodel.CatalogoViewModel

// Pantalla 3: Catálogo de ofertas con búsqueda, paginación y control de error de red
class CatalogoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogoBinding
    private val viewModel: CatalogoViewModel by viewModels()
    private lateinit var adapter: CatalogoAdapter

    private var usuarioActivo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCatalogoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        usuarioActivo = intent.getStringExtra("EXTRA_USUARIO") ?: "Usuario"

        configurarRecyclerView()
        configurarBuscador()
        configurarObservadores()

        binding.btnAtrasCatalogo.setOnClickListener {
            finish()
        }

        binding.btnReintentar.setOnClickListener {
            viewModel.reintentar()
        }
    }

    private fun configurarRecyclerView() {
        adapter = CatalogoAdapter(emptyList()) { juegoSeleccionado ->
            abrirDetalle(juegoSeleccionado)
        }

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerViewCatalogo.layoutManager = layoutManager
        binding.recyclerViewCatalogo.adapter = adapter

        // Paginación: al llegar cerca del final de la lista pedimos la siguiente página
        binding.recyclerViewCatalogo.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val totalItems = layoutManager.itemCount
                val ultimoVisible = layoutManager.findLastVisibleItemPosition()

                if (totalItems > 0 && ultimoVisible >= totalItems - 3) {
                    viewModel.cargarSiguientePagina()
                }
            }
        })
    }

    private fun configurarBuscador() {
        binding.btnBuscarCatalogo.setOnClickListener {
            val texto = binding.etBuscarCatalogo.text.toString()
            viewModel.buscar(texto)
        }

        binding.etBuscarCatalogo.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val texto = binding.etBuscarCatalogo.text.toString()
                viewModel.buscar(texto)
                true
            } else {
                false
            }
        }
    }

    private fun configurarObservadores() {
        viewModel.listaJuegos.observe(this) { juegos ->
            adapter.actualizarDatos(juegos)
            if (juegos.isNotEmpty()) {
                binding.recyclerViewCatalogo.visibility = View.VISIBLE
                binding.layoutErrorRed.visibility = View.GONE
            }
        }

        viewModel.cargandoInicial.observe(this) { cargando ->
            if (cargando) {
                binding.progressBarCentrado.visibility = View.VISIBLE
                binding.recyclerViewCatalogo.visibility = View.GONE
                binding.layoutErrorRed.visibility = View.GONE
            } else {
                binding.progressBarCentrado.visibility = View.GONE
            }
        }

        viewModel.cargandoPaginacion.observe(this) { cargando ->
            if (cargando) {
                binding.progressBarPaginacion.visibility = View.VISIBLE
            } else {
                binding.progressBarPaginacion.visibility = View.GONE
            }
        }

        viewModel.errorRed.observe(this) { huboError ->
            if (huboError) {
                binding.layoutErrorRed.visibility = View.VISIBLE
                binding.recyclerViewCatalogo.visibility = View.GONE
                binding.progressBarCentrado.visibility = View.GONE
            } else {
                binding.layoutErrorRed.visibility = View.GONE
            }
        }
    }

    private fun abrirDetalle(deal: Deal) {
        val intent = Intent(this, DetalleActivity::class.java).apply {
            putExtra("EXTRA_GAME_ID", deal.gameID)
            putExtra("EXTRA_TITULO", deal.title)
            putExtra("EXTRA_IMAGEN", deal.thumb)
            putExtra("EXTRA_PRECIO_ORIGINAL", deal.normalPrice)
            putExtra("EXTRA_PRECIO_REBAJADO", deal.salePrice)
            putExtra("EXTRA_USUARIO", usuarioActivo)
        }
        startActivity(intent)
    }
}
