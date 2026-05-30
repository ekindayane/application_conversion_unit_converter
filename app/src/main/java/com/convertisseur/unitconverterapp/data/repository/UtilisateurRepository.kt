package com.convertisseur.unitconverterapp.data.repository

import com.convertisseur.unitconverterapp.data.local.UtilisateurDao
import com.convertisseur.unitconverterapp.data.local.UtilisateurEntity
import com.convertisseur.unitconverterapp.data.model.Utilisateur
import com.convertisseur.unitconverterapp.utils.SecuriteUtils

/**
 * Repository utilisateur
 * Gère toutes les opérations liées aux comptes : inscription, connexion, profil
 * Fait le pont entre le DAO Room et la couche ViewModel
 *
 * @param utilisateurDao Le DAO Room injecté pour accéder à la base de données
 */
class UtilisateurRepository(
    private val utilisateurDao: UtilisateurDao
) {

    // ─────────────────────────────────────────────
    //  INSCRIPTION
    // ─────────────────────────────────────────────

    /**
     * Crée un nouveau compte utilisateur
     * Vérifie que l'email n'est pas déjà utilisé avant l'insertion
     * Le mot de passe est hashé en SHA-256 avant stockage
     *
     * @param nom        Nom complet de l'utilisateur
     * @param email      Adresse email (identifiant unique)
     * @param motDePasse Mot de passe en clair (sera hashé)
     * @param photoUri   Chemin local de la photo de profil (optionnel)
     * @return           ResultatInscription indiquant le succès ou la raison de l'échec
     */
    suspend fun inscrire(
        nom: String,
        email: String,
        motDePasse: String,
        photoUri: String? = null
    ): ResultatInscription {
        // Vérifier que l'email n'est pas déjà pris
        val emailDejaUtilise = utilisateurDao.emailExiste(email) > 0
        if (emailDejaUtilise) {
            return ResultatInscription.EmailDejaUtilise
        }

        // Hasher le mot de passe avant de le stocker
        val motDePasseHashe = SecuriteUtils.hasherMotDePasse(motDePasse)

        // Créer l'entité Room
        val nouvelUtilisateur = UtilisateurEntity(
            nom         = nom.trim(),
            email       = email.trim().lowercase(),
            motDePasse  = motDePasseHashe,
            photoUri    = photoUri
        )

        return try {
            val idGenere = utilisateurDao.insererUtilisateur(nouvelUtilisateur)
            if (idGenere > 0) {
                ResultatInscription.Succes(idGenere.toInt())
            } else {
                ResultatInscription.Erreur("Échec de l'inscription")
            }
        } catch (e: Exception) {
            ResultatInscription.Erreur(e.message ?: "Erreur inconnue")
        }
    }

    // ─────────────────────────────────────────────
    //  CONNEXION
    // ─────────────────────────────────────────────

    /**
     * Vérifie les identifiants et connecte l'utilisateur
     * Le mot de passe saisi est hashé puis comparé au hash stocké
     *
     * @param email      Email saisi par l'utilisateur
     * @param motDePasse Mot de passe en clair saisi par l'utilisateur
     * @return           L'utilisateur connecté ou null si identifiants incorrects
     */
    suspend fun connecter(email: String, motDePasse: String): Utilisateur? {
        val motDePasseHashe = SecuriteUtils.hasherMotDePasse(motDePasse)

        val entite = utilisateurDao.connecter(
            email        = email.trim().lowercase(),
            motDePasse   = motDePasseHashe
        ) ?: return null

        // Convertir l'entité Room en modèle domaine
        return entiteVersModele(entite)
    }

    // ─────────────────────────────────────────────
    //  PROFIL
    // ─────────────────────────────────────────────

    /**
     * Récupère les informations d'un utilisateur par son identifiant
     *
     * @param id Identifiant de l'utilisateur
     * @return   L'utilisateur trouvé ou null
     */
    suspend fun obtenirProfil(id: Int): Utilisateur? {
        val entite = utilisateurDao.obtenirParId(id) ?: return null
        return entiteVersModele(entite)
    }

    /**
     * Met à jour les informations du profil utilisateur
     * Si le mot de passe est fourni, il est hashé avant mise à jour
     *
     * @param utilisateur   Le modèle utilisateur avec les nouvelles données
     * @param nouveauMdp    Nouveau mot de passe en clair (null = inchangé)
     */
    suspend fun mettreAJourProfil(utilisateur: Utilisateur, nouveauMdp: String? = null) {
        // Récupérer le hash existant si aucun nouveau mot de passe
        val motDePasseHashe = if (nouveauMdp != null) {
            SecuriteUtils.hasherMotDePasse(nouveauMdp)
        } else {
            utilisateurDao.obtenirParId(utilisateur.id)?.motDePasse ?: ""
        }

        val entiteMiseAJour = UtilisateurEntity(
            id          = utilisateur.id,
            nom         = utilisateur.nom.trim(),
            email       = utilisateur.email.trim().lowercase(),
            motDePasse  = motDePasseHashe,
            photoUri    = utilisateur.photoUri
        )

        utilisateurDao.mettreAJourUtilisateur(entiteMiseAJour)
    }

    /**
     * Supprime définitivement le compte d'un utilisateur
     *
     * @param utilisateur L'utilisateur à supprimer
     */
    suspend fun supprimerCompte(utilisateur: Utilisateur) {
        val entite = UtilisateurEntity(
            id          = utilisateur.id,
            nom         = utilisateur.nom,
            email       = utilisateur.email,
            motDePasse  = utilisateur.motDePasse,
            photoUri    = utilisateur.photoUri
        )
        utilisateurDao.supprimerUtilisateur(entite)
    }

    // ─────────────────────────────────────────────
    //  UTILITAIRE PRIVÉ
    // ─────────────────────────────────────────────

    /**
     * Convertit une entité Room en modèle domaine Utilisateur
     *
     * @param entite L'entité Room à convertir
     * @return       Le modèle domaine correspondant
     */
    private fun entiteVersModele(entite: UtilisateurEntity): Utilisateur {
        return Utilisateur(
            id          = entite.id,
            nom         = entite.nom,
            email       = entite.email,
            motDePasse  = entite.motDePasse,
            photoUri    = entite.photoUri
        )
    }
}

// ─────────────────────────────────────────────
//  RÉSULTATS TYPÉS POUR L'INSCRIPTION
// ─────────────────────────────────────────────

/**
 * Sealed class représentant les résultats possibles d'une tentative d'inscription
 * Permet à la couche ViewModel de gérer chaque cas de manière explicite
 */
sealed class ResultatInscription {
    /** Inscription réussie — contient l'id du nouvel utilisateur */
    data class Succes(val idUtilisateur: Int) : ResultatInscription()

    /** L'email est déjà associé à un compte existant */
    object EmailDejaUtilise : ResultatInscription()

    /** Erreur générique avec message explicatif */
    data class Erreur(val message: String) : ResultatInscription()
}
