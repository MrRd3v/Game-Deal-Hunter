package com.ramon.trackerwishlist.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * Entidad que representa un videojuego guardado en la wishlist.
 * Incluye el nombre de usuario activo para garantizar que las Wishlists sean independientes entre perfiles.
 */
@Entity(
    tableName = "tabla_wishlist",
    indices = [Index(value = ["usuario", "gameId"], unique = true)]
)
data class JuegoWishlist(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val usuario: String,
    val gameId: String,
    val titulo: String,
    val imagen: String,
    val precioOriginal: String = "",
    val precioRebajado: String = ""
)
