package com.ramon.trackerwishlist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ramon.trackerwishlist.data.model.JuegoWishlist
import com.ramon.trackerwishlist.data.model.Usuario

/*
 * Base de datos de la aplicación usando Room.
 * Almacena los usuarios y las listas locales.
 */
@Database(entities = [Usuario::class, JuegoWishlist::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun wishlistDao(): WishlistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        //Devuelve la instancia única de la base de datos (patrón Singleton).
        fun obtenerBaseDatos(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tracker_wishlist_db"
                ).build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}
