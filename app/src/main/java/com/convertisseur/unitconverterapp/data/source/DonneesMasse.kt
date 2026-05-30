package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Masse / Poids
 * Unité de base pivot : Kilogramme (versBase = 1.0)
 */
object DonneesMasse {

    val categorie = Categorie(
        id          = "masse",
        nom         = "Masse",
        icone       = "⚖️",
        couleur     = "#E67E22",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("microgramme",  "Microgramme",   "µg",  0.000000001),
            Unite("milligramme",  "Milligramme",   "mg",  0.000001),
            Unite("gramme",       "Gramme",        "g",   0.001),
            Unite("kilogramme",   "Kilogramme",    "kg",  1.0),         // Base
            Unite("tonne",        "Tonne",         "t",   1000.0),
            Unite("once",         "Once",          "oz",  0.0283495),
            Unite("livre",        "Livre",         "lb",  0.453592),
            Unite("stone",        "Stone",         "st",  6.35029),
            Unite("tonne_courte", "Tonne courte",  "tn",  907.185),
            Unite("tonne_longue", "Tonne longue",  "LT",  1016.05),
            Unite("carat",        "Carat",         "ct",  0.0002),
            Unite("grain",        "Grain",         "gr",  0.0000648)
        )
    )
}
