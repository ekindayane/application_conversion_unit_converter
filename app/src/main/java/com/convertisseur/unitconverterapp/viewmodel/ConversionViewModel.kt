package com.convertisseur.unitconverterapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.Unite
import com.convertisseur.unitconverterapp.data.repository.ConversionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel principal gérant la logique de l'écran de conversion
 * Expose l'état UI via des StateFlow observables
 * Survit aux rotations d'écran (cycle de vie Android)
 *
 * @param depot Le repository de conversion injecté
 */
class ConversionViewModel(
    private val depot: ConversionRepository
) : ViewModel() {

    // ─────────────────────────────────────────────
    //  ÉTAT — CATÉGORIES
    // ─────────────────────────────────────────────

    /** Liste complète des catégories (grille d'accueil) */
    private val _categories = MutableStateFlow<List<Categorie>>(depot.toutesLesCategories)
    val categories: StateFlow<List<Categorie>> = _categories.asStateFlow()

    /** Catégorie actuellement sélectionnée par l'utilisateur */
    private val _categorieSelectionnee = MutableStateFlow<Categorie?>(null)
    val categorieSelectionnee: StateFlow<Categorie?> = _categorieSelectionnee.asStateFlow()

    // ─────────────────────────────────────────────
    //  ÉTAT — CONVERSION
    // ─────────────────────────────────────────────

    /** Valeur saisie par l'utilisateur (texte brut) */
    private val _valeurSaisie = MutableStateFlow("")
    val valeurSaisie: StateFlow<String> = _valeurSaisie.asStateFlow()

    /** Unité source sélectionnée dans le dropdown */
    private val _uniteSource = MutableStateFlow<Unite?>(null)
    val uniteSource: StateFlow<Unite?> = _uniteSource.asStateFlow()

    /** Unité cible sélectionnée dans le dropdown */
    private val _uniteCible = MutableStateFlow<Unite?>(null)
    val uniteCible: StateFlow<Unite?> = _uniteCible.asStateFlow()

    /** Résultat de la conversion formaté en chaîne */
    private val _resultat = MutableStateFlow<String?>(null)
    val resultat: StateFlow<String?> = _resultat.asStateFlow()

    /** Message d'erreur à afficher (null = pas d'erreur) */
    private val _erreur = MutableStateFlow<String?>(null)
    val erreur: StateFlow<String?> = _erreur.asStateFlow()

    // ─────────────────────────────────────────────
    //  ÉTAT — RECHERCHE
    // ─────────────────────────────────────────────

    /** Texte de la barre de recherche */
    private val _requeteRecherche = MutableStateFlow("")
    val requeteRecherche: StateFlow<String> = _requeteRecherche.asStateFlow()

    // ─────────────────────────────────────────────
    //  ACTIONS UTILISATEUR
    // ─────────────────────────────────────────────

    /**
     * Appelé quand l'utilisateur sélectionne une catégorie depuis la grille
     * Initialise les unités source et cible par défaut (les deux premières)
     *
     * @param categorie La catégorie choisie
     */
    fun selectionnerCategorie(categorie: Categorie) {
        _categorieSelectionnee.value = categorie
        _valeurSaisie.value = ""
        _resultat.value = null
        _erreur.value = null

        // Pré-sélectionner la première et deuxième unité par défaut
        _uniteSource.value = categorie.unites.getOrNull(0)
        _uniteCible.value  = categorie.unites.getOrNull(1)
    }

    /**
     * Appelé à chaque frappe dans le champ de saisie
     * Déclenche automatiquement la conversion si les données sont complètes
     *
     * @param valeur Le texte saisi par l'utilisateur
     */
    fun mettreAJourValeur(valeur: String) {
        _valeurSaisie.value = valeur
        _erreur.value = null
        calculerResultat()
    }

    /**
     * Appelé quand l'utilisateur change l'unité source dans le dropdown
     *
     * @param unite La nouvelle unité source
     */
    fun selectionnerUniteSource(unite: Unite) {
        _uniteSource.value = unite
        calculerResultat()
    }

    /**
     * Appelé quand l'utilisateur change l'unité cible dans le dropdown
     *
     * @param unite La nouvelle unité cible
     */
    fun selectionnerUniteCible(unite: Unite) {
        _uniteCible.value = unite
        calculerResultat()
    }

    /**
     * Inverse les unités source et cible (bouton swap ⇅)
     * Déclenche une nouvelle conversion avec les unités inversées
     */
    fun inverserUnites() {
        val ancienneSource = _uniteSource.value
        val ancienneCible  = _uniteCible.value
        _uniteSource.value = ancienneCible
        _uniteCible.value  = ancienneSource
        calculerResultat()
    }

    /**
     * Filtre les catégories selon le texte de recherche
     *
     * @param requete Le texte saisi dans la barre de recherche
     */
    fun rechercherCategorie(requete: String) {
        _requeteRecherche.value = requete
        _categories.value = depot.rechercherCategories(requete)
    }

    /**
     * Réinitialise le champ de saisie et le résultat
     */
    fun reinitialiser() {
        _valeurSaisie.value = ""
        _resultat.value     = null
        _erreur.value       = null
    }

    // ─────────────────────────────────────────────
    //  LOGIQUE INTERNE
    // ─────────────────────────────────────────────

    /**
     * Effectue le calcul de conversion et met à jour le résultat
     * Gère les cas d'erreur : champ vide, valeur invalide, données manquantes
     */
    private fun calculerResultat() {
        val texte    = _valeurSaisie.value
        val source   = _uniteSource.value
        val cible    = _uniteCible.value
        val categorie = _categorieSelectionnee.value

        // Champ vide → pas de résultat affiché
        if (texte.isBlank()) {
            _resultat.value = null
            return
        }

        // Données incomplètes
        if (source == null || cible == null || categorie == null) {
            _resultat.value = null
            return
        }

        // Conversion de la saisie en nombre
        val valeur = texte.toDoubleOrNull()
        if (valeur == null) {
            _erreur.value   = "Veuillez saisir un nombre valide"
            _resultat.value = null
            return
        }

        // Lancer la conversion via le repository
        val resultatBrut = depot.convertir(valeur, categorie.id, source, cible)

        if (resultatBrut == null) {
            _erreur.value   = "Conversion impossible"
            _resultat.value = null
        } else {
            _erreur.value   = null
            _resultat.value = formaterResultat(resultatBrut)
        }
    }

    /**
     * Formate un résultat numérique pour l'affichage
     * Supprime les zéros inutiles après la virgule
     * Utilise la notation scientifique pour les très grands/petits nombres
     *
     * @param valeur Le résultat brut à formater
     * @return       La chaîne formatée prête à l'affichage
     */
    private fun formaterResultat(valeur: Double): String {
        // Valeur nulle → afficher zéro proprement
        if (valeur == 0.0) return "0"

        val absValeur = Math.abs(valeur)

        // Utiliser la notation scientifique si le nombre est très grand (>= 1M) ou très petit (< 0.0001)
        if (absValeur >= 1_000_000.0 || (absValeur < 0.0001 && absValeur > 0)) {
            return formaterScientifique(valeur)
        }

        // Nombre entier → sans décimales
        if (valeur == Math.floor(valeur) && !valeur.isInfinite()) {
            return try {
                valeur.toLong().toString()
            } catch (e: Exception) {
                formaterScientifique(valeur)
            }
        }

        // Cas général → jusqu'à 6 décimales, sans zéros finaux
        return "%.6f".format(valeur).trimEnd('0').trimEnd('.')
    }

    /**
     * Formate un nombre en notation scientifique élégante (ex: 1.23 × 10⁸)
     */
    private fun formaterScientifique(valeur: Double): String {
        val formatte = "%.4e".format(valeur)
        val parties = formatte.split("e")
        if (parties.size != 2) return formatte

        val mantisse = parties[0].trimEnd('0').trimEnd('.')
        val exposantRaw = parties[1].replace("+", "")
        val exposant = exposantRaw.toInt().toString() // Enlever les 0 inutiles (ex: +09 -> 9)

        return "$mantisse × 10^$exposant"
    }

    // ─────────────────────────────────────────────
    //  FACTORY
    // ─────────────────────────────────────────────

    /**
     * Factory pour instancier le ViewModel avec son repository
     * Nécessaire car Android ne permet pas de passer des arguments au ViewModel directement
     */
    class Fabrique(
        private val depot: ConversionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ConversionViewModel::class.java)) {
                return ConversionViewModel(depot) as T
            }
            throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
        }
    }
}
