package com.ramon.trackerwishlist.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.ramon.trackerwishlist.GeneralFragment
import com.ramon.trackerwishlist.GestionFragment
import com.ramon.trackerwishlist.OfertasFragment

/*
 * Adapter de ViewPager2 para las tres secciones requeridas del detalle del videojuego:
 * 1. General
 * 2. Ofertas
 * 3. Gestión (Room)
 */
class DetalleAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> GeneralFragment()
            1 -> OfertasFragment()
            2 -> GestionFragment()
            else -> GeneralFragment()
        }
    }
}
