package com.ramon.trackerwishlist.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ramon.trackerwishlist.data.model.JuegoWishlist

/*
 * DAO para operaciones de la lista de favoritos en Room.
 * Todas las consultas filtran obligatoriamente por el nombre de usuario activo.
 */
@Dao
@JvmSuppressWildcards
interface WishlistDao {

    //Guarda o actualiza un juego en la lista del usuario.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarJuego(juego: JuegoWishlist)

    //Elimina un juego de la lista.
    @Delete
    suspend fun eliminarJuego(juego: JuegoWishlist)

    //Elimina un juego dado el usuario y el ID de juego de la API.
    @Query("DELETE FROM tabla_wishlist WHERE LOWER(usuario) = LOWER(:usuario) AND gameId = :gameId")
    suspend fun eliminarPorGameId(usuario: String, gameId: String)

    //Recupera todos los juegos asociados exclusivamente al usuario activo.
    @Query("SELECT * FROM tabla_wishlist WHERE LOWER(usuario) = LOWER(:usuario) ORDER BY id DESC")
    suspend fun obtenerWishlist(usuario: String): List<JuegoWishlist>

    //Cuenta el número total de juegos guardados en la wishlist del usuario.
    @Query("SELECT COUNT(*) FROM tabla_wishlist WHERE LOWER(usuario) = LOWER(:usuario)")
    suspend fun contarJuegos(usuario: String): Int

    //Comprueba si un juego ya se encuentra en la wishlist del usuario activo.
    @Query("SELECT EXISTS(SELECT 1 FROM tabla_wishlist WHERE LOWER(usuario) = LOWER(:usuario) AND gameId = :gameId)")
    suspend fun estaEnWishlist(usuario: String, gameId: String): Boolean
}
