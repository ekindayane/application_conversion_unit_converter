package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Puissance
 * Unité de base pivot : Watt (versBase = 1.0)
 */
object DonneesPuissance {

    val categorie = Categorie(
        id          = "puissance",
        nom         = "Puissance",
        icone       = "💡",
        couleur     = "#D35400",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("milliwatt",        "Milliwatt",         "mW",   0.001),
            Unite("watt",             "Watt",              "W",    1.0),        // Base
            Unite("kilowatt",         "Kilowatt",          "kW",   1000.0),
            Unite("megawatt",         "Mégawatt",          "MW",   1000000.0),
            Unite("gigawatt",         "Gigawatt",          "GW",   1000000000.0),
            Unite("cheval_vapeur",    "Cheval-vapeur",     "CV",   735.499),
            Unite("horsepower",       "Horsepower (HP)",   "hp",   745.7),
            Unite("btu_heure",        "BTU/heure",         "BTU/h",0.293071),
            Unite("calorie_seconde",  "Calorie/seconde",   "cal/s",4.184),
            Unite("pied_livre_sec",   "Pied-livre/seconde","ft·lb/s",1.35582)
        )
    )
}
