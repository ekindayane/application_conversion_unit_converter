package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Vitesse
 * Unité de base pivot : Mètre par seconde (versBase = 1.0)
 */
object DonneesVitesse {

    val categorie = Categorie(
        id          = "vitesse",
        nom         = "Vitesse",
        icone       = "💨",
        couleur     = "#9B59B6",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("metre_par_sec",   "Mètre/seconde",    "m/s",   1.0),      // Base
            Unite("km_par_heure",    "Kilomètre/heure",  "km/h",  0.277778),
            Unite("mile_par_heure",  "Mile/heure",       "mph",   0.44704),
            Unite("noeud",           "Nœud",             "kn",    0.514444),
            Unite("pied_par_sec",    "Pied/seconde",     "ft/s",  0.3048),
            Unite("mach",            "Mach",             "Ma",    340.29),
            Unite("km_par_sec",      "Kilomètre/seconde","km/s",  1000.0),
            Unite("vitesse_lumiere", "Vitesse lumière",  "c",     299792458.0)
        )
    )
}
