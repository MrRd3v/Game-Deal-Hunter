package com.ramon.trackerwishlist

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.ramon.trackerwishlist.databinding.FragmentDetalleGestionBinding
import com.ramon.trackerwishlist.viewmodel.DetalleViewModel

// Pestaña 3 del Detalle: comprueba si el juego está en Room y permite añadirlo o eliminarlo
class GestionFragment : Fragment() {

    private var _binding: FragmentDetalleGestionBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: DetalleViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleGestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[DetalleViewModel::class.java]

        // Observamos si el juego está guardado en la wishlist del usuario
        viewModel.enWishlist.observe(viewLifecycleOwner) { estaEnWishlist ->
            actualizarEstadoVisual(estaEnWishlist)
        }

        // Al pulsar el botón añadimos o eliminamos el juego en Room
        binding.btnGestionWishlist.setOnClickListener {
            viewModel.alternarWishlist()
        }
    }

    private fun actualizarEstadoVisual(estaEnWishlist: Boolean) {
        val context = requireContext()

        if (estaEnWishlist) {
            binding.tvEstadoWishlist.text = getString(R.string.status_in_wishlist)
            binding.tvEstadoWishlist.setTextColor(
                ContextCompat.getColor(context, R.color.steam_green_accent)
            )

            binding.btnGestionWishlist.text = getString(R.string.btn_remove_wishlist)
            binding.btnGestionWishlist.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.steam_red_button))
            binding.btnGestionWishlist.setIconResource(R.drawable.ic_delete)
        } else {
            binding.tvEstadoWishlist.text = getString(R.string.status_not_in_wishlist)
            binding.tvEstadoWishlist.setTextColor(
                ContextCompat.getColor(context, R.color.steam_text_secondary)
            )

            binding.btnGestionWishlist.text = getString(R.string.btn_add_wishlist)
            binding.btnGestionWishlist.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.steam_green_button))
            binding.btnGestionWishlist.setIconResource(R.drawable.ic_wishlist)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
