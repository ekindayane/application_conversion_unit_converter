package com.convertisseur.unitconverterapp.data.source


import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Surface / Aire
 * Unité de base pivot : Mètre carré (versBase = 1.0)
 */
object DonneesSurface {

    val categorie = Categorie(
        id          = "surface",
        nom         = "Surface",
        icone       = "🗺️",
        couleur     = "#27AE60",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("millimetre_carre", "Millimètre²",  "mm²",  0.000001),
            Unite("centimetre_carre", "Centimètre²",  "cm²",  0.0001),
            Unite("decimetre_carre",  "Décimètre²",   "dm²",  0.01),
            Unite("metre_carre",      "Mètre²",       "m²",   1.0),         // Base
            Unite("are",              "Are",           "a",    100.0),
            Unite("hectare",          "Hectare",       "ha",   10000.0),
            Unite("kilometre_carre",  "Kilomètre²",   "km²",  1000000.0),
            Unite("pouce_carre",      "Pouce²",       "in²",  0.00064516),
            Unite("pied_carre",       "Pied²",        "ft²",  0.092903),
            Unite("yard_carre",       "Yard²",        "yd²",  0.836127),
            Unite("acre",             "Acre",          "ac",   4046.86),
            Unite("mile_carre",       "Mile²",        "mi²",  2589988.0)
        )
    )
}
