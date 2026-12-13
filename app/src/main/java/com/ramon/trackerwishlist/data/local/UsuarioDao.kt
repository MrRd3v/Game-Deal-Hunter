package com.ramon.trackerwishlist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ramon.trackerwishlist.data.model.Usuario

//DAO para operaciones de persistencia del usuario en Room.
@Dao
@JvmSuppressWildcards
interface UsuarioDao {

    //Inserta un usuario si no existe previamente.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarUsuario(usuario: Usuario): Long

    //Busca un usuario por su nombre exacto.
    @Query("SELECT * FROM tabla_usuarios WHERE LOWER(nombreUsuario) = LOWER(:nombre) LIMIT 1")
    suspend fun obtenerUsuario(nombre: String): Usuario?
}
