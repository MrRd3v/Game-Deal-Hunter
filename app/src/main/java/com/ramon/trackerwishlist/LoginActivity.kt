package com.ramon.trackerwishlist

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar
import com.ramon.trackerwishlist.databinding.ActivityLoginBinding
import com.ramon.trackerwishlist.viewmodel.LoginViewModel

// Pantalla 1: Login y gestión de acceso de usuarios
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Si el campo está vacío mostramos un aviso
        viewModel.campoVacio.observe(this) { vacio ->
            if (vacio) {
                Snackbar.make(
                    binding.root,
                    getString(R.string.error_empty_username),
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }

        // Si el usuario existe o se acaba de crear entramos al Dashboard
        viewModel.usuarioAccede.observe(this) { nombreUsuario ->
            navegarAlDashboard(nombreUsuario)
        }

        // Si el usuario no existe pedimos confirmación para crearlo
        viewModel.usuarioNoExiste.observe(this) { nombreUsuario ->
            mostrarDialogoCrearUsuario(nombreUsuario)
        }

        binding.btnAcceder.setOnClickListener {
            val nombre = binding.etNombreUsuario.text.toString()
            viewModel.procesarAcceso(nombre)
        }
    }

    private fun mostrarDialogoCrearUsuario(nombre: String) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_create_user_title))
            .setMessage(getString(R.string.dialog_create_user_msg, nombre))
            .setPositiveButton(getString(R.string.btn_create_and_enter)) { _, _ ->
                viewModel.crearUsuario(nombre)
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun navegarAlDashboard(nombreUsuario: String) {
        val intent = Intent(this, DashboardActivity::class.java).apply {
            putExtra("EXTRA_USUARIO", nombreUsuario)
        }
        startActivity(intent)
        finish()
    }
}
