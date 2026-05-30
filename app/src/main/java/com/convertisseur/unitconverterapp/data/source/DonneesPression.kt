package com.convertisseur.unitconverterapp.data.source


import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Pression
 * Unité de base pivot : Pascal (versBase = 1.0)
 */
object DonneesPression {

    val categorie = Categorie(
        id          = "pression",
        nom         = "Pression",
        icone       = "🔩",
        couleur     = "#7F8C8D",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("pascal",       "Pascal",          "Pa",    1.0),         // Base
            Unite("hectopascal",  "Hectopascal",     "hPa",   100.0),
            Unite("kilopascal",   "Kilopascal",      "kPa",   1000.0),
            Unite("megapascal",   "Mégapascal",      "MPa",   1000000.0),
            Unite("bar",          "Bar",             "bar",   100000.0),
            Unite("millibar",     "Millibar",        "mbar",  100.0),
            Unite("atmosphere",   "Atmosphère",      "atm",   101325.0),
            Unite("psi",          "PSI",             "psi",   6894.76),
            Unite("mmhg",         "Millimètre Hg",   "mmHg",  133.322),
            Unite("torr",         "Torr",            "Torr",  133.322),
            Unite("pouce_hg",     "Pouce Hg",        "inHg",  3386.39),
            Unite("pouce_eau",    "Pouce eau",        "inH₂O", 249.089)
        )
    )
}
