package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Décibel / Niveau sonore
 * Type spécial : formules logarithmiques (voir MoteurConversion.convertirDecibel)
 * Le champ versBase est ignoré pour cette catégorie
 */
object DonneesDecibel {

    val categorie = Categorie(
        id          = "decibel",
        nom         = "Décibel",
        icone       = "🔊",
        couleur     = "#6C3483",
        typeSpecial = TypeConversion.DECIBEL,
        unites      = listOf(
            Unite("dBW", "Décibel-Watt",       "dBW"),  // Puissance référencée à 1 W
            Unite("dBm", "Décibel-milliwatt",  "dBm")   // Puissance référencée à 1 mW
        )
    )
}
