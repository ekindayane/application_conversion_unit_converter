package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Temps / Durée
 * Unité de base pivot : Seconde (versBase = 1.0)
 */
object DonneesTemps {

    val categorie = Categorie(
        id          = "temps",
        nom         = "Temps",
        icone       = "⏱️",
        couleur     = "#2980B9",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("nanoseconde",  "Nanoseconde",  "ns",   0.000000001),
            Unite("microseconde", "Microseconde", "µs",   0.000001),
            Unite("milliseconde", "Milliseconde", "ms",   0.001),
            Unite("seconde",      "Seconde",      "s",    1.0),          // Base
            Unite("minute",       "Minute",       "min",  60.0),
            Unite("heure",        "Heure",        "h",    3600.0),
            Unite("jour",         "Jour",         "j",    86400.0),
            Unite("semaine",      "Semaine",      "sem",  604800.0),
            Unite("mois",         "Mois",         "mois", 2629746.0),    // Mois moyen
            Unite("annee",        "Année",        "an",   31556952.0),   // Année julienne
            Unite("decennie",     "Décennie",     "déc",  315569520.0),
            Unite("siecle",       "Siècle",       "s.",   3155695200.0)
        )
    )
}
