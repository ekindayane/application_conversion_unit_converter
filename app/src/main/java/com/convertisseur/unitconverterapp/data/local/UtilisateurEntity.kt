package com.convertisseur.unitconverterapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * Entité Room représentant la table "utilisateurs" dans la base de données locale
 * L'index unique sur l'email empêche deux comptes avec le même email
 *
 * @param id          Clé primaire auto-incrémentée
 * @param nom         Nom complet de l'utilisateur
 * @param email       Email unique (utilisé comme identifiant de connexion)
 * @param motDePasse  Mot de passe hashé SHA-256 (jamais stocké en clair)
 * @param photoUri    Chemin local vers la photo de profil (nullable)
 */
@Entity(
    tableName = "utilisateurs",
    indices = [Index(value = ["email"], unique = true)]
)
data class UtilisateurEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nom: String,
    val email: String,
    val motDePasse: String,
    val photoUri: String? = null
)
