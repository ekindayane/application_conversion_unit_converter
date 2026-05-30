package com.convertisseur.unitconverterapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de données Room principale de l'application
 * Gère la persistance locale des données utilisateurs
 *
 * Version 1 : table utilisateurs
 * Singleton pour éviter plusieurs instances simultanées
 */
@Database(
    entities = [UtilisateurEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Accès au DAO des utilisateurs
     */
    abstract fun utilisateurDao(): UtilisateurDao

    companion object {

        // Instance unique (singleton thread-safe)
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Retourne l'instance unique de la base de données
         * La crée si elle n'existe pas encore (thread-safe via synchronized)
         *
         * @param contexte Le contexte Android de l'application
         * @return L'instance unique de AppDatabase
         */
        fun obtenirInstance(contexte: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    contexte.applicationContext,
                    AppDatabase::class.java,
                    "convertisseur_db" // Nom du fichier de base de données
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
