package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Température
 * Type spécial : formules non linéaires (voir MoteurConversion.convertirTemperature)
 * Le champ versBase est ignoré pour cette catégorie
 */
object DonneesTemperature {

    val categorie = Categorie(
        id          = "temperature",
        nom         = "Température",
        icone       = "🌡️",
        couleur     = "#E74C3C",
        typeSpecial = TypeConversion.TEMPERATURE,
        unites      = listOf(
            Unite("celsius",    "Celsius",    "°C"),
            Unite("fahrenheit", "Fahrenheit", "°F"),
            Unite("kelvin",     "Kelvin",     "K"),
            Unite("rankine",    "Rankine",    "°R")
        )
    )
}
