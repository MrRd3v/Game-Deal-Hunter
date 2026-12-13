package com.ramon.trackerwishlist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.tabs.TabLayoutMediator
import com.ramon.trackerwishlist.adapter.DetalleAdapter
import com.ramon.trackerwishlist.databinding.ActivityDetalleBinding
import com.ramon.trackerwishlist.viewmodel.DetalleViewModel

// Pantalla 5: Detalle del videojuego dividido en 3 pestañas (General, Ofertas y Gestión)
class DetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalleBinding
    private val viewModel: DetalleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val usuario = intent.getStringExtra("EXTRA_USUARIO") ?: "Usuario"
        val gameId = intent.getStringExtra("EXTRA_GAME_ID") ?: ""
        val titulo = intent.getStringExtra("EXTRA_TITULO") ?: "Videojuego"
        val imagen = intent.getStringExtra("EXTRA_IMAGEN") ?: ""
        val precioOriginal = intent.getStringExtra("EXTRA_PRECIO_ORIGINAL") ?: ""
        val precioRebajado = intent.getStringExtra("EXTRA_PRECIO_REBAJADO") ?: ""

        binding.tvTituloToolbar.text = titulo

        // Cargamos los datos en el ViewModel compartido por los 3 fragments
        viewModel.inicializar(
            usuario = usuario,
            gameId = gameId,
            titulo = titulo,
            imagen = imagen,
            precioOriginal = precioOriginal,
            precioRebajado = precioRebajado
        )

        // Configuramos ViewPager2 y TabLayout con las 3 pestañas
        val pagerAdapter = DetalleAdapter(this)
        binding.viewPagerDetalle.adapter = pagerAdapter

        TabLayoutMediator(binding.tabLayoutDetalle, binding.viewPagerDetalle) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.tab_general)
                1 -> getString(R.string.tab_ofertas)
                2 -> getString(R.string.tab_gestion)
                else -> ""
            }
        }.attach()

        binding.btnAtrasDetalle.setOnClickListener {
            finish()
        }
    }
}
