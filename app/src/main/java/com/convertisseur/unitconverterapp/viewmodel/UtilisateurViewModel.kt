package com.convertisseur.unitconverterapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.convertisseur.unitconverterapp.data.model.Utilisateur
import com.convertisseur.unitconverterapp.data.repository.ResultatInscription
import com.convertisseur.unitconverterapp.data.repository.UtilisateurRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel gérant l'authentification et le profil utilisateur
 * Gère les états : connexion, inscription, profil, déconnexion
 *
 * @param depot Le repository utilisateur injecté
 */
class UtilisateurViewModel(
    private val depot: UtilisateurRepository
) : ViewModel() {

    // ─────────────────────────────────────────────
    //  ÉTAT — SESSION
    // ─────────────────────────────────────────────

    /** Utilisateur actuellement connecté (null = non connecté) */
    private val _utilisateurConnecte = MutableStateFlow<Utilisateur?>(null)
    val utilisateurConnecte: StateFlow<Utilisateur?> = _utilisateurConnecte.asStateFlow()

    /** Indique si une opération asynchrone est en cours (chargement) */
    private val _chargement = MutableStateFlow(false)
    val chargement: StateFlow<Boolean> = _chargement.asStateFlow()

    // ─────────────────────────────────────────────
    //  ÉTAT — CONNEXION
    // ─────────────────────────────────────────────

    /** Résultat de la tentative de connexion */
    private val _etatConnexion = MutableStateFlow<EtatConnexion>(EtatConnexion.Initial)
    val etatConnexion: StateFlow<EtatConnexion> = _etatConnexion.asStateFlow()

    // ─────────────────────────────────────────────
    //  ÉTAT — INSCRIPTION
    // ─────────────────────────────────────────────

    /** Résultat de la tentative d'inscription */
    private val _etatInscription = MutableStateFlow<EtatInscription>(EtatInscription.Initial)
    val etatInscription: StateFlow<EtatInscription> = _etatInscription.asStateFlow()

    // ─────────────────────────────────────────────
    //  ÉTAT — PROFIL
    // ─────────────────────────────────────────────

    /** Résultat de la mise à jour du profil */
    private val _etatProfil = MutableStateFlow<EtatProfil>(EtatProfil.Initial)
    val etatProfil: StateFlow<EtatProfil> = _etatProfil.asStateFlow()

    // ─────────────────────────────────────────────
    //  ACTIONS — CONNEXION
    // ─────────────────────────────────────────────

    /**
     * Tente de connecter un utilisateur avec ses identifiants
     * Valide les champs avant d'appeler le repository
     *
     * @param email      Email saisi dans le formulaire
     * @param motDePasse Mot de passe saisi dans le formulaire
     */
    fun connecter(email: String, motDePasse: String) {
        // Validation des champs
        if (email.isBlank() || motDePasse.isBlank()) {
            _etatConnexion.value = EtatConnexion.Erreur("Tous les champs sont obligatoires")
            return
        }
        if (!email.contains("@")) {
            _etatConnexion.value = EtatConnexion.Erreur("Adresse email invalide")
            return
        }

        viewModelScope.launch {
            _chargement.value = true
            _etatConnexion.value = EtatConnexion.EnCours

            val utilisateur = depot.connecter(email, motDePasse)

            if (utilisateur != null) {
                _utilisateurConnecte.value = utilisateur
                _etatConnexion.value = EtatConnexion.Succes
            } else {
                _etatConnexion.value = EtatConnexion.Erreur("Email ou mot de passe incorrect")
            }

            _chargement.value = false
        }
    }

    /**
     * Déconnecte l'utilisateur courant
     * Remet tous les états à leur valeur initiale
     */
    fun deconnecter() {
        _utilisateurConnecte.value = null
        _etatConnexion.value       = EtatConnexion.Initial
        _etatInscription.value     = EtatInscription.Initial
        _etatProfil.value          = EtatProfil.Initial
    }

    // ─────────────────────────────────────────────
    //  ACTIONS — INSCRIPTION
    // ─────────────────────────────────────────────

    /**
     * Crée un nouveau compte utilisateur
     * Valide tous les champs avant d'appeler le repository
     *
     * @param nom             Nom complet
     * @param email           Adresse email
     * @param motDePasse      Mot de passe en clair
     * @param confirmationMdp Confirmation du mot de passe
     * @param photoUri        Chemin de la photo (optionnel)
     */
    fun inscrire(
        nom: String,
        email: String,
        motDePasse: String,
        confirmationMdp: String,
        photoUri: String? = null
    ) {
        // Validation des champs obligatoires
        if (nom.isBlank() || email.isBlank() || motDePasse.isBlank()) {
            _etatInscription.value = EtatInscription.Erreur("Tous les champs sont obligatoires")
            return
        }

        // Validation format email
        if (!email.contains("@") || !email.contains(".")) {
            _etatInscription.value = EtatInscription.Erreur("Adresse email invalide")
            return
        }

        // Validation longueur mot de passe
        if (motDePasse.length < 6) {
            _etatInscription.value = EtatInscription.Erreur("Le mot de passe doit contenir au moins 6 caractères")
            return
        }

        // Validation confirmation mot de passe
        if (motDePasse != confirmationMdp) {
            _etatInscription.value = EtatInscription.Erreur("Les mots de passe ne correspondent pas")
            return
        }

        viewModelScope.launch {
            _chargement.value = true
            _etatInscription.value = EtatInscription.EnCours

            val resultat = depot.inscrire(nom, email, motDePasse, photoUri)

            _etatInscription.value = when (resultat) {
                is ResultatInscription.Succes          -> {
                    // Connecter automatiquement après inscription
                    val utilisateur = depot.obtenirProfil(resultat.idUtilisateur)
                    _utilisateurConnecte.value = utilisateur
                    EtatInscription.Succes
                }
                is ResultatInscription.EmailDejaUtilise ->
                    EtatInscription.Erreur("Cet email est déjà utilisé")
                is ResultatInscription.Erreur          ->
                    EtatInscription.Erreur(resultat.message)
            }

            _chargement.value = false
        }
    }

    // ─────────────────────────────────────────────
    //  ACTIONS — PROFIL
    // ─────────────────────────────────────────────

    /**
     * Met à jour les informations du profil de l'utilisateur connecté
     *
     * @param nom        Nouveau nom complet
     * @param email      Nouvel email
     * @param nouveauMdp Nouveau mot de passe (null = inchangé)
     * @param photoUri   Nouveau chemin photo (null = inchangé)
     */
    fun mettreAJourProfil(
        nom: String,
        email: String,
        nouveauMdp: String? = null,
        photoUri: String? = null
    ) {
        val utilisateur = _utilisateurConnecte.value ?: return

        // Validation
        if (nom.isBlank() || email.isBlank()) {
            _etatProfil.value = EtatProfil.Erreur("Le nom et l'email sont obligatoires")
            return
        }

        if (nouveauMdp != null && nouveauMdp.length < 6) {
            _etatProfil.value = EtatProfil.Erreur("Le mot de passe doit contenir au moins 6 caractères")
            return
        }

        viewModelScope.launch {
            _chargement.value = true

            val utilisateurMisAJour = utilisateur.copy(
                nom      = nom.trim(),
                email    = email.trim().lowercase(),
                photoUri = photoUri ?: utilisateur.photoUri
            )

            try {
                depot.mettreAJourProfil(utilisateurMisAJour, nouveauMdp)
                _utilisateurConnecte.value = utilisateurMisAJour
                _etatProfil.value = EtatProfil.Succes
            } catch (e: Exception) {
                _etatProfil.value = EtatProfil.Erreur("Échec de la mise à jour")
            }

            _chargement.value = false
        }
    }

    /**
     * Supprime définitivement le compte de l'utilisateur connecté
     */
    fun supprimerCompte() {
        val utilisateur = _utilisateurConnecte.value ?: return

        viewModelScope.launch {
            _chargement.value = true

            try {
                depot.supprimerCompte(utilisateur)
                deconnecter()
            } catch (e: Exception) {
                _etatProfil.value = EtatProfil.Erreur("Échec de la suppression du compte")
            }

            _chargement.value = false
        }
    }

    /**
     * Réinitialise l'état du profil après affichage du message
     */
    fun reinitialiserEtatProfil() {
        _etatProfil.value = EtatProfil.Initial
    }

    // ─────────────────────────────────────────────
    //  FACTORY
    // ─────────────────────────────────────────────

    /**
     * Factory pour instancier le ViewModel avec son repository
     */
    class Fabrique(
        private val depot: UtilisateurRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(UtilisateurViewModel::class.java)) {
                return UtilisateurViewModel(depot) as T
            }
            throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
        }
    }
}

// ─────────────────────────────────────────────
//  ÉTATS TYPÉS
// ─────────────────────────────────────────────

/** États possibles de la connexion */
sealed class EtatConnexion {
    object Initial  : EtatConnexion()
    object EnCours  : EtatConnexion()
    object Succes   : EtatConnexion()
    data class Erreur(val message: String) : EtatConnexion()
}

/** États possibles de l'inscription */
sealed class EtatInscription {
    object Initial  : EtatInscription()
    object EnCours  : EtatInscription()
    object Succes   : EtatInscription()
    data class Erreur(val message: String) : EtatInscription()
}

/** États possibles de la mise à jour du profil */
sealed class EtatProfil {
    object Initial  : EtatProfil()
    object Succes   : EtatProfil()
    data class Erreur(val message: String) : EtatProfil()
}
