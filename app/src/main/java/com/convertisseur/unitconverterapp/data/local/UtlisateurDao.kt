package com.convertisseur.unitconverterapp.data.local

import androidx.room.*

/**
 * DAO (Data Access Object) pour les opérations sur la table "utilisateurs"
 * Fournit toutes les requêtes nécessaires à la gestion des comptes utilisateurs
 */
@Dao
interface UtilisateurDao {

    /**
     * Insère un nouvel utilisateur dans la base de données
     * En cas de conflit (email déjà existant), l'insertion est abandonnée
     * @return L'id généré du nouvel utilisateur, ou -1 en cas d'échec
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insererUtilisateur(utilisateur: UtilisateurEntity): Long

    /**
     * Recherche un utilisateur par son email et son mot de passe hashé
     * Utilisé lors de la connexion
     * @param email      Email saisi par l'utilisateur
     * @param motDePasse Mot de passe hashé en SHA-256
     * @return L'utilisateur trouvé ou null si les identifiants sont incorrects
     */
    @Query("SELECT * FROM utilisateurs WHERE email = :email AND motDePasse = :motDePasse LIMIT 1")
    suspend fun connecter(email: String, motDePasse: String): UtilisateurEntity?

    /**
     * Récupère un utilisateur par son identifiant unique
     * Utilisé pour afficher le profil
     * @param id Identifiant de l'utilisateur
     */
    @Query("SELECT * FROM utilisateurs WHERE id = :id LIMIT 1")
    suspend fun obtenirParId(id: Int): UtilisateurEntity?

    /**
     * Vérifie si un email est déjà utilisé par un compte existant
     * Utilisé lors de l'inscription pour éviter les doublons
     * @param email Email à vérifier
     * @return true si l'email existe déjà, false sinon
     */
    @Query("SELECT COUNT(*) FROM utilisateurs WHERE email = :email")
    suspend fun emailExiste(email: String): Int

    /**
     * Met à jour les informations d'un utilisateur existant
     */
    @Update
    suspend fun mettreAJourUtilisateur(utilisateur: UtilisateurEntity)

    /**
     * Supprime définitivement un compte utilisateur
     */
    @Delete
    suspend fun supprimerUtilisateur(utilisateur: UtilisateurEntity)
}
