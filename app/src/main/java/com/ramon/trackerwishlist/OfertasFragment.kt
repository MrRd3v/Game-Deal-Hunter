package com.ramon.trackerwishlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.ramon.trackerwishlist.adapter.OfertasAdapter
import com.ramon.trackerwishlist.databinding.FragmentDetalleOfertasBinding
import com.ramon.trackerwishlist.viewmodel.DetalleViewModel

// Pestaña 2 del Detalle: muestra las ofertas en distintas tiendas
class OfertasFragment : Fragment() {

    private var _binding: FragmentDetalleOfertasBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: DetalleViewModel
    private lateinit var adapter: OfertasAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleOfertasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[DetalleViewModel::class.java]

        adapter = OfertasAdapter(emptyList(), emptyMap())
        binding.rvOfertasTiendas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOfertasTiendas.adapter = adapter

        // Observamos las ofertas devueltas por la API
        viewModel.detalleJuego.observe(viewLifecycleOwner) { detalle ->
            val ofertas = detalle?.deals ?: emptyList()
            val tiendas = viewModel.mapaTiendas.value ?: emptyMap()
            adapter.actualizarDatos(ofertas, tiendas)

            if (ofertas.isEmpty() && viewModel.cargando.value == false) {
                binding.tvOfertasVacias.visibility = View.VISIBLE
                binding.rvOfertasTiendas.visibility = View.GONE
            } else {
                binding.tvOfertasVacias.visibility = View.GONE
                binding.rvOfertasTiendas.visibility = View.VISIBLE
            }
        }

        // Observamos el mapa de tiendas para mostrar el nombre de cada una
        viewModel.mapaTiendas.observe(viewLifecycleOwner) { tiendas ->
            val ofertas = viewModel.detalleJuego.value?.deals ?: emptyList()
            adapter.actualizarDatos(ofertas, tiendas)
        }

        viewModel.cargando.observe(viewLifecycleOwner) { cargando ->
            if (cargando) {
                binding.progressBarOfertas.visibility = View.VISIBLE
            } else {
                binding.progressBarOfertas.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
