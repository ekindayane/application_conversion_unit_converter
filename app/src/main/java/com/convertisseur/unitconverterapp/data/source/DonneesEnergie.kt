package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Énergie
 * Unité de base pivot : Joule (versBase = 1.0)
 */
object DonneesEnergie {

    val categorie = Categorie(
        id          = "energie",
        nom         = "Énergie",
        icone       = "⚡",
        couleur     = "#F39C12",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("joule",          "Joule",             "J",    1.0),        // Base
            Unite("kilojoule",      "Kilojoule",         "kJ",   1000.0),
            Unite("megajoule",      "Mégajoule",         "MJ",   1000000.0),
            Unite("calorie",        "Calorie",           "cal",  4.184),
            Unite("kilocalorie",    "Kilocalorie",       "kcal", 4184.0),
            Unite("kwh",            "Kilowatt-heure",    "kWh",  3600000.0),
            Unite("mwh",            "Mégawatt-heure",    "MWh",  3600000000.0),
            Unite("electron_volt",  "Électronvolt",      "eV",   1.602e-19),
            Unite("btu",            "BTU",               "BTU",  1055.06),
            Unite("therm",          "Therm",             "thm",  105480400.0),
            Unite("pied_livre",     "Pied-livre",        "ft·lb",1.35582),
            Unite("erg",            "Erg",               "erg",  0.0000001)
        )
    )
}
