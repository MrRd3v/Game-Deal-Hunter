package com.ramon.trackerwishlist

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.ramon.trackerwishlist.adapter.WishlistAdapter
import com.ramon.trackerwishlist.databinding.ActivityWishlistBinding
import com.ramon.trackerwishlist.viewmodel.WishlistViewModel

// Pantalla 4: Mi Wishlist local en Room con búsqueda en tiempo real y Swipe to Delete
class WishlistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWishlistBinding
    private val viewModel: WishlistViewModel by viewModels()
    private lateinit var adapter: WishlistAdapter

    private var usuarioActivo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        usuarioActivo = intent.getStringExtra("EXTRA_USUARIO") ?: "Usuario"

        configurarRecyclerView()
        configurarObservadores()
        configurarSwipeToDelete()

        // Filtrado local al escribir
        binding.etBuscarWishlist.addTextChangedListener { texto ->
            viewModel.filtrar(texto.toString())
        }

        binding.btnAtrasWishlist.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarWishlist(usuarioActivo)
    }

    private fun configurarRecyclerView() {
        adapter = WishlistAdapter(emptyList()) { juego ->
            val intent = Intent(this, DetalleActivity::class.java).apply {
                putExtra("EXTRA_GAME_ID", juego.gameId)
                putExtra("EXTRA_TITULO", juego.titulo)
                putExtra("EXTRA_IMAGEN", juego.imagen)
                putExtra("EXTRA_PRECIO_ORIGINAL", juego.precioOriginal)
                putExtra("EXTRA_PRECIO_REBAJADO", juego.precioRebajado)
                putExtra("EXTRA_USUARIO", usuarioActivo)
            }
            startActivity(intent)
        }

        binding.recyclerViewWishlist.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewWishlist.adapter = adapter
    }

    private fun configurarObservadores() {
        viewModel.juegosWishlist.observe(this) { lista ->
            adapter.actualizarDatos(lista)

            if (lista.isEmpty()) {
                binding.recyclerViewWishlist.visibility = View.GONE
                binding.layoutListaVacia.visibility = View.VISIBLE
            } else {
                binding.recyclerViewWishlist.visibility = View.VISIBLE
                binding.layoutListaVacia.visibility = View.GONE
            }
        }
    }

    // Swipe to Delete
    private fun configurarSwipeToDelete() {
        val swipe = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val posicion = viewHolder.bindingAdapterPosition
                if (posicion != RecyclerView.NO_POSITION) {
                    val juegoEliminado = adapter.obtenerJuego(posicion)
                    viewModel.eliminarJuego(juegoEliminado)

                    Snackbar.make(
                        binding.root,
                        "\"${juegoEliminado.titulo}\" eliminado de la Wishlist",
                        Snackbar.LENGTH_LONG
                    ).setAction("Deshacer") {
                        viewModel.restaurarJuego(juegoEliminado)
                    }.show()
                }
            }
        }

        ItemTouchHelper(swipe).attachToRecyclerView(binding.recyclerViewWishlist)
    }
}
