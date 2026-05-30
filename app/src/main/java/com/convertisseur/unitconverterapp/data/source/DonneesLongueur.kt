package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Longueur / Distance
 * Unité de base pivot : Mètre (versBase = 1.0)
 */
object DonneesLongueur {

    val categorie = Categorie(
        id           = "longueur",
        nom          = "Longueur",
        icone        = "📏",
        couleur      = "#4A90D9",
        typeSpecial  = TypeConversion.STANDARD,
        unites       = listOf(
            Unite("millimetre",   "Millimètre",    "mm",  0.001),
            Unite("centimetre",   "Centimètre",    "cm",  0.01),
            Unite("decimetre",    "Décimètre",     "dm",  0.1),
            Unite("metre",        "Mètre",         "m",   1.0),        // Base
            Unite("kilometre",    "Kilomètre",     "km",  1000.0),
            Unite("pouce",        "Pouce",         "in",  0.0254),
            Unite("pied",         "Pied",          "ft",  0.3048),
            Unite("yard",         "Yard",          "yd",  0.9144),
            Unite("mile",         "Mile",          "mi",  1609.344),
            Unite("mille_marin",  "Mille marin",   "nmi", 1852.0),
            Unite("micrometre",   "Micromètre",    "µm",  0.000001),
            Unite("nanometre",    "Nanomètre",     "nm",  0.000000001),
            Unite("angstrom",     "Angström",      "Å",   0.0000000001),
            Unite("annee_lumiere","Année-lumière",  "al",  9.461e15),
            Unite("parsec",       "Parsec",        "pc",  3.086e16)
        )
    )
}
