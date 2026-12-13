package com.ramon.trackerwishlist.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 * Entidad que representa a un usuario registrado en la aplicación.
 * Permite gestionar perfiles individuales para que las Wishlists sean independientes.
 */
@Entity(tableName = "tabla_usuarios")
data class Usuario(
    @PrimaryKey
    val nombreUsuario: String,
    val fechaRegistro: Long = System.currentTimeMillis()
)
