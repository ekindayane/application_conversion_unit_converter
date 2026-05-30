package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Mole / Quantité de matière
 * Unité de base pivot : Mole (versBase = 1.0)
 * Utilisée en chimie pour exprimer les quantités de substance
 */
object DonneesMole {

    val categorie = Categorie(
        id          = "mole",
        nom         = "Mole",
        icone       = "🧬",
        couleur     = "#0097A7",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            Unite("nanomole",   "Nanomole",    "nmol",  0.000000001),
            Unite("micromole",  "Micromole",   "µmol",  0.000001),
            Unite("millimole",  "Millimole",   "mmol",  0.001),
            Unite("mole",       "Mole",        "mol",   1.0),           // Base
            Unite("kilomole",   "Kilomole",    "kmol",  1000.0),
            Unite("megamole",   "Mégamole",    "Mmol",  1000000.0),
            // Nombre d'entités via la constante d'Avogadro (6.022 × 10²³)
            Unite("entite",     "Entité (N)",  "N",     1.0 / 6.022e23)
        )
    )
}
