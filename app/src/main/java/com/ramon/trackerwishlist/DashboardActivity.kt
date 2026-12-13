package com.ramon.trackerwishlist

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ramon.trackerwishlist.databinding.ActivityDashboardBinding
import com.ramon.trackerwishlist.viewmodel.DashboardViewModel

// Pantalla 2: Dashboard del usuario con saludo, conteo de Wishlist y navegación
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val viewModel: DashboardViewModel by viewModels()

    private var usuarioActivo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        usuarioActivo = intent.getStringExtra("EXTRA_USUARIO") ?: "Usuario"
        binding.tvBienvenida.text = getString(R.string.dashboard_welcome, usuarioActivo)

        viewModel.totalWishlist.observe(this) { conteo ->
            binding.tvNumeroJuegos.text = conteo.toString()
        }

        binding.btnIrCatalogo.setOnClickListener {
            val intent = Intent(this, CatalogoActivity::class.java).apply {
                putExtra("EXTRA_USUARIO", usuarioActivo)
            }
            startActivity(intent)
        }

        binding.btnIrWishlist.setOnClickListener {
            val intent = Intent(this, WishlistActivity::class.java).apply {
                putExtra("EXTRA_USUARIO", usuarioActivo)
            }
            startActivity(intent)
        }

        binding.btnCerrarSesion.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        // Actualizamos el contador al volver a la pantalla
        viewModel.cargarConteoWishlist(usuarioActivo)
    }
}
