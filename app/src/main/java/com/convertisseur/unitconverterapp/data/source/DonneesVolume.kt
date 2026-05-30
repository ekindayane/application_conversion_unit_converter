package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Volume / Capacité
 * Unité de base pivot : Litre (versBase = 1.0)
 */
object DonneesVolume {

    val categorie = Categorie(
        id          = "volume",
        nom         = "Volume",
        icone       = "🧪",
        couleur     = "#1ABC9C",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("microlitre",    "Microlitre",        "µL",   0.000001),
            Unite("millilitre",    "Millilitre",        "mL",   0.001),
            Unite("centilitre",    "Centilitre",        "cL",   0.01),
            Unite("decilitre",     "Décilitre",         "dL",   0.1),
            Unite("litre",         "Litre",             "L",    1.0),       // Base
            Unite("metre_cube",    "Mètre cube",        "m³",   1000.0),
            Unite("centimetre_cube","Centimètre cube",  "cm³",  0.001),
            Unite("once_liq_us",   "Once liquide US",  "fl oz",0.0295735),
            Unite("tasse_us",      "Tasse US",          "cup",  0.236588),
            Unite("pinte_us",      "Pinte US",          "pt",   0.473176),
            Unite("quart_us",      "Quart US",          "qt",   0.946353),
            Unite("gallon_us",     "Gallon US",         "gal",  3.78541),
            Unite("pinte_uk",      "Pinte UK",          "pt UK",0.568261),
            Unite("gallon_uk",     "Gallon UK",         "gal UK",4.54609),
            Unite("cuillere_cafe", "Cuillère à café",   "tsp",  0.00492892),
            Unite("cuillere_soupe","Cuillère à soupe",  "tbsp", 0.0147868)
        )
    )
}
