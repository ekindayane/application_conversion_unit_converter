package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Angle
 * Unité de base pivot : Degré (versBase = 1.0)
 */
object DonneesAngle {

    val categorie = Categorie(
        id          = "angle",
        nom         = "Angle",
        icone       = "📐",
        couleur     = "#8E44AD",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("degre",          "Degré",          "°",     1.0),           // Base
            Unite("radian",         "Radian",         "rad",   57.2958),
            Unite("grade",          "Grade",          "gon",   0.9),
            Unite("minute_arc",     "Minute d'arc",   "′",     0.016667),
            Unite("seconde_arc",    "Seconde d'arc",  "″",     0.000278),
            Unite("tour",           "Tour complet",   "tr",    360.0),
            Unite("demi_tour",      "Demi-tour",      "π rad", 180.0),
            Unite("milliradian",    "Milliradian",    "mrad",  0.0572958)
        )
    )
}
