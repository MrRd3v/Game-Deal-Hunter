package com.ramon.trackerwishlist.adapter

import android.annotation.SuppressLint
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ramon.trackerwishlist.data.model.DealItemDetail
import com.ramon.trackerwishlist.databinding.ItemOfertaBinding

/*
 * Adapter para mostrar el listado de ofertas por tienda de un videojuego concreto.
 */
class OfertasAdapter(
    private var listaOfertas: List<DealItemDetail>,
    private var mapaTiendas: Map<String, String>
) : RecyclerView.Adapter<OfertasAdapter.OfertaViewHolder>() {

    class OfertaViewHolder(val binding: ItemOfertaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfertaViewHolder {
        val binding = ItemOfertaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OfertaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OfertaViewHolder, position: Int) {
        val oferta = listaOfertas[position]
        val binding = holder.binding

        // Nombre de la tienda obtenido del mapeo de /stores
        val nombreTienda = mapaTiendas[oferta.storeID] ?: "Tienda #${oferta.storeID}"
        binding.tvNombreTienda.text = nombreTienda

        // Precio en oferta
        binding.tvPrecioOfertaTienda.text = "${oferta.price} €"

        // Precio original tachado
        binding.tvPrecioOriginalTienda.text = "${oferta.retailPrice} €"
        binding.tvPrecioOriginalTienda.paintFlags =
            binding.tvPrecioOriginalTienda.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        // Porcentaje de ahorro
        val ahorro = oferta.savings.toDoubleOrNull()?.toInt() ?: 0
        if (ahorro > 0) {
            binding.tvDescuentoTienda.visibility = View.VISIBLE
            binding.tvDescuentoTienda.text = "-${ahorro}%"
        } else {
            binding.tvDescuentoTienda.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = listaOfertas.size

    @SuppressLint("NotifyDataSetChanged")
    fun actualizarDatos(nuevasOfertas: List<DealItemDetail>, nuevoMapaTiendas: Map<String, String>) {
        listaOfertas = nuevasOfertas
        mapaTiendas = nuevoMapaTiendas
        notifyDataSetChanged()
    }
}
