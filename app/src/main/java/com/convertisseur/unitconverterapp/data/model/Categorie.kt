package com.convertisseur.unitconverterapp.data.model
/**
 * Représente une catégorie de conversion (ex: Longueur, Masse, Température...)
 *
 * @param id          Identifiant unique de la catégorie (ex: "longueur")
 * @param nom         Nom affiché à l'utilisateur (ex: "Longueur")
 * @param icone       Emoji ou nom de ressource de l'icône (ex: "📏")
 * @param couleur     Couleur associée à la carte en format hexadécimal (ex: "#FF6B6B")
 * @param unites      Liste des unités disponibles dans cette catégorie
 * @param typeSpecial Indique si la catégorie nécessite des formules spéciales (non linéaire)
 */
data class Categorie(
    val id: String,
    val nom: String,
    val icone: String,
    val couleur: String,
    val unites: List<Unite>,
    val typeSpecial: TypeConversion = TypeConversion.STANDARD
)

/**
 * Enumération des types de conversion disponibles
 *
 * STANDARD     : conversion par facteur multiplicatif simple (ex: mètre → kilomètre)
 * TEMPERATURE  : conversion avec formules spécifiques (non linéaire)
 * CARBURANT    : conversion avec inversion (non linéaire)
 * DECIBEL      : conversion logarithmique
 */
enum class TypeConversion {
    STANDARD,
    TEMPERATURE,
    CARBURANT,
    DECIBEL
}
