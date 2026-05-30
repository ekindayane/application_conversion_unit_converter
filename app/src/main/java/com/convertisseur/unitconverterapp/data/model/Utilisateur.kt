package com.convertisseur.unitconverterapp.data.model

/**
 * Représente un utilisateur de l'application
 *
 * @param id          Identifiant unique auto-généré par Room
 * @param nom         Nom complet de l'utilisateur
 * @param email       Adresse email (utilisée pour la connexion)
 * @param motDePasse  Mot de passe hashé en SHA-256 (jamais stocké en clair)
 * @param photoUri    Chemin local vers la photo de profil (nullable si non définie)
 */
data class Utilisateur(
    val id: Int = 0,
    val nom: String,
    val email: String,
    val motDePasse: String,
    val photoUri: String? = null
)
