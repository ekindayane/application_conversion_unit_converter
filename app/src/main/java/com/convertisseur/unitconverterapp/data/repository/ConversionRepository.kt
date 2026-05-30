package com.convertisseur.unitconverterapp.data.repository

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite
import com.convertisseur.unitconverterapp.data.source.*
import com.convertisseur.unitconverterapp.engine.MoteurConversion

/**
 * Repository central de conversion
 * Agrège toutes les catégories et délègue les calculs au MoteurConversion
 * Point d'accès unique pour la couche UI / ViewModel
 */
class ConversionRepository {

    // ─────────────────────────────────────────────
    //  LISTE DE TOUTES LES CATÉGORIES (17 au total)
    // ─────────────────────────────────────────────

    /**
     * Retourne la liste complète des catégories disponibles
     * Chaque catégorie contient ses unités et son type de conversion
     */
    val toutesLesCategories: List<Categorie> = listOf(
        DonneesLongueur.categorie,
        DonneesMasse.categorie,
        DonneesTemperature.categorie,
        DonneesVolume.categorie,
        DonneesVitesse.categorie,
        DonneesDevises.categorie,
        DonneesSurface.categorie,
        DonneesTemps.categorie,
        DonneesEnergie.categorie,
        DonneesPression.categorie,
        DonneesPuissance.categorie,
        DonneesDonnees.categorie,
        DonneesAngle.categorie,
        DonneesFrequence.categorie,
        DonneesCarburant.categorie,
        DonneesMole.categorie,
        DonneesDecibel.categorie
    )

    // ─────────────────────────────────────────────
    //  RECHERCHE
    // ─────────────────────────────────────────────

    /**
     * Recherche une catégorie par son identifiant
     *
     * @param id Identifiant de la catégorie (ex: "longueur")
     * @return La catégorie trouvée ou null
     */
    fun obtenirCategorieParId(id: String): Categorie? {
        return toutesLesCategories.find { it.id == id }
    }

    /**
     * Filtre les catégories selon une requête de recherche
     * La recherche est insensible à la casse
     *
     * @param requete Le texte saisi par l'utilisateur dans la barre de recherche
     * @return La liste des catégories dont le nom contient la requête
     */
    fun rechercherCategories(requete: String): List<Categorie> {
        if (requete.isBlank()) return toutesLesCategories
        return toutesLesCategories.filter {
            it.nom.contains(requete, ignoreCase = true)
        }
    }

    // ─────────────────────────────────────────────
    //  CONVERSION
    // ─────────────────────────────────────────────

    /**
     * Effectue une conversion entre deux unités d'une même catégorie
     * Redirige vers la bonne méthode du MoteurConversion selon le type de la catégorie
     *
     * @param valeur     La valeur numérique à convertir
     * @param categorieId L'identifiant de la catégorie
     * @param source     L'unité de départ
     * @param cible      L'unité d'arrivée
     * @return           Le résultat de la conversion, ou null en cas d'erreur
     */
    fun convertir(
        valeur: Double,
        categorieId: String,
        source: Unite,
        cible: Unite
    ): Double? {
        // Récupérer la catégorie pour connaître son type
        val categorie = obtenirCategorieParId(categorieId) ?: return null

        return try {
            when (categorie.typeSpecial) {
                // Conversion standard : facteur multiplicatif
                TypeConversion.STANDARD     ->
                    MoteurConversion.convertir(valeur, source, cible)

                // Conversion température : formules non linéaires
                TypeConversion.TEMPERATURE  ->
                    MoteurConversion.convertirTemperature(valeur, source.id, cible.id)

                // Conversion carburant : formules avec inversion
                TypeConversion.CARBURANT    ->
                    MoteurConversion.convertirCarburant(valeur, source.id, cible.id)

                // Conversion décibel : formules logarithmiques
                TypeConversion.DECIBEL      ->
                    MoteurConversion.convertirDecibel(valeur, source.id, cible.id)
            }
        } catch (e: Exception) {
            // En cas d'erreur de calcul, retourner null
            null
        }
    }
}
