package com.ramon.trackerwishlist.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.ramon.trackerwishlist.R
import com.ramon.trackerwishlist.data.model.JuegoWishlist
import com.ramon.trackerwishlist.databinding.ItemWishlistBinding

/*
 * Adapter de RecyclerView para los juegos guardados en la Wishlist.
 */
class WishlistAdapter(
    private var listaWishlist: List<JuegoWishlist>,
    private val onClick: (JuegoWishlist) -> Unit
) : RecyclerView.Adapter<WishlistAdapter.WishlistViewHolder>() {

    class WishlistViewHolder(val binding: ItemWishlistBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WishlistViewHolder {
        val binding = ItemWishlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WishlistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WishlistViewHolder, position: Int) {
        val juego = listaWishlist[position]
        val binding = holder.binding

        binding.tvTituloWishlist.text = juego.titulo

        if (juego.precioRebajado.isNotEmpty()) {
            binding.tvPreciosWishlist.text = "Oferta: ${juego.precioRebajado} €"
        } else {
            binding.tvPreciosWishlist.text = "En tu lista de deseos"
        }

        binding.ivPortadaWishlist.load(juego.imagen) {
            crossfade(true)
            placeholder(R.drawable.bg_steam_card)
            error(R.drawable.bg_steam_card)
        }

        binding.root.setOnClickListener {
            onClick(juego)
        }
    }

    override fun getItemCount(): Int = listaWishlist.size

    fun obtenerJuego(position: Int): JuegoWishlist {
        return listaWishlist[position]
    }

    @SuppressLint("NotifyDataSetChanged")
    fun actualizarDatos(nuevaLista: List<JuegoWishlist>) {
        listaWishlist = nuevaLista
        notifyDataSetChanged()
    }
}
