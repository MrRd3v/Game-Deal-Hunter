package com.ramon.trackerwishlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.ramon.trackerwishlist.databinding.FragmentDetalleGeneralBinding
import com.ramon.trackerwishlist.viewmodel.DetalleViewModel

// Pestaña 1 del Detalle: muestra la portada, el título y el precio mínimo histórico
class GeneralFragment : Fragment() {

    private var _binding: FragmentDetalleGeneralBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: DetalleViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleGeneralBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[DetalleViewModel::class.java]

        // Mostramos los datos iniciales recibidos del catálogo o wishlist
        binding.tvTituloGeneral.text = viewModel.tituloActual
        binding.ivPortadaGeneral.load(viewModel.imagenActual) {
            crossfade(true)
            placeholder(R.drawable.bg_steam_card)
            error(R.drawable.bg_steam_card)
        }

        // Observamos el detalle completo devuelto por la API
        viewModel.detalleJuego.observe(viewLifecycleOwner) { detalle ->
            if (detalle != null) {
                val minimo = detalle.cheapestPriceEver
                if (minimo != null) {
                    binding.tvPrecioMinimoHistorico.text =
                        getString(R.string.precio_minimo_historico, minimo.price)
                }

                val info = detalle.info
                if (info != null) {
                    binding.tvTituloGeneral.text = info.title
                    if (info.thumb.isNotEmpty()) {
                        binding.ivPortadaGeneral.load(info.thumb) {
                            crossfade(true)
                        }
                    }
                }
            }
        }

        viewModel.cargando.observe(viewLifecycleOwner) { cargando ->
            if (cargando) {
                binding.progressBarGeneral.visibility = View.VISIBLE
            } else {
                binding.progressBarGeneral.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
