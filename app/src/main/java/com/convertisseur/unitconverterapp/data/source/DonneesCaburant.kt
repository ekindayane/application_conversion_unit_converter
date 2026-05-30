package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Carburant / Consommation
 * Type spécial : formules avec inversion (voir MoteurConversion.convertirCarburant)
 * Le champ versBase est ignoré pour cette catégorie
 */
object DonneesCarburant {

    val categorie = Categorie(
        id          = "carburant",
        nom         = "Carburant",
        icone       = "⛽",
        couleur     = "#C0392B",
        typeSpecial = TypeConversion.CARBURANT,
        unites      = listOf(
            Unite("l_100km",  "Litre/100 km",       "L/100km"),
            Unite("km_l",     "Kilomètre/litre",     "km/L"),
            Unite("mpg_us",   "MPG (US)",            "mpg US"),
            Unite("mpg_uk",   "MPG (UK)",            "mpg UK")
        )
    )
}
