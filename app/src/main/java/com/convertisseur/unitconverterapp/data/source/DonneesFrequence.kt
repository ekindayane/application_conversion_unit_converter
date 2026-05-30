package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Fréquence
 * Unité de base pivot : Hertz (versBase = 1.0)
 */
object DonneesFrequence {

    val categorie = Categorie(
        id          = "frequence",
        nom         = "Fréquence",
        icone       = "📡",
        couleur     = "#16A085",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("millihertz",  "Millihertz",    "mHz",  0.001),
            Unite("hertz",       "Hertz",         "Hz",   1.0),          // Base
            Unite("kilohertz",   "Kilohertz",     "kHz",  1000.0),
            Unite("megahertz",   "Mégahertz",     "MHz",  1000000.0),
            Unite("gigahertz",   "Gigahertz",     "GHz",  1000000000.0),
            Unite("terahertz",   "Térahertz",     "THz",  1000000000000.0),
            Unite("rpm",         "Tours/minute",  "RPM",  0.016667),     // 1 RPM = 1/60 Hz
            Unite("rps",         "Tours/seconde", "RPS",  1.0)
        )
    )
}
