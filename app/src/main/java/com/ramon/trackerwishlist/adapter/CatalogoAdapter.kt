package com.ramon.trackerwishlist.adapter

import android.annotation.SuppressLint
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.ramon.trackerwishlist.R
import com.ramon.trackerwishlist.data.model.Deal
import com.ramon.trackerwishlist.databinding.ItemCatalogoBinding

//Adapter de RecyclerView para el catálogo de ofertas de videojuegos.
class CatalogoAdapter(
    private var listaJuegos: List<Deal>,
    private val onClick: (Deal) -> Unit
) : RecyclerView.Adapter<CatalogoAdapter.CatalogoViewHolder>() {

    class CatalogoViewHolder(val binding: ItemCatalogoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatalogoViewHolder {
        val binding = ItemCatalogoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CatalogoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CatalogoViewHolder, position: Int) {
        val deal = listaJuegos[position]
        val binding = holder.binding

        binding.tvTituloJuego.text = deal.title

        // Precios
        binding.tvPrecioOriginal.text = "${deal.normalPrice} €"
        // Tachamos el precio original
        binding.tvPrecioOriginal.paintFlags = binding.tvPrecioOriginal.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        binding.tvPrecioRebajado.text = "${deal.salePrice} €"

        // Descuento
        val porcentajeDescuento = deal.savings.toDoubleOrNull()?.toInt() ?: 0
        if (porcentajeDescuento > 0) {
            binding.tvDescuento.visibility = View.VISIBLE
            binding.tvDescuento.text = "-${porcentajeDescuento}%"
        } else {
            binding.tvDescuento.visibility = View.GONE
        }

        // Carga asíncrona de imagen con Coil
        binding.ivPortada.load(deal.thumb) {
            crossfade(true)
            placeholder(R.drawable.bg_steam_card)
            error(R.drawable.bg_steam_card)
        }

        binding.root.setOnClickListener {
            onClick(deal)
        }
    }

    override fun getItemCount(): Int = listaJuegos.size

    @SuppressLint("NotifyDataSetChanged")
    fun actualizarDatos(nuevosJuegos: List<Deal>) {
        listaJuegos = nuevosJuegos
        notifyDataSetChanged()
    }
}
