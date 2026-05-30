package com.convertisseur.unitconverterapp.data.model

/**
 * Représente une unité de mesure au sein d'une catégorie
 *
 * @param id          Identifiant unique de l'unité (ex: "metre", "kilometre")
 * @param nom         Nom complet affiché (ex: "Mètre")
 * @param symbole     Symbole court de l'unité (ex: "m", "km", "°C")
 * @param versBase    Facteur de conversion vers l'unité de base de la catégorie
 *                    Ex: pour km → base (mètre) : versBase = 1000.0
 *                    Non utilisé pour les conversions de type spécial (température, etc.)
 */
data class Unite(
    val id: String,
    val nom: String,
    val symbole: String,
    val versBase: Double = 1.0
)
