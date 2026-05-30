package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Données numériques / Stockage
 * Unité de base pivot : Bit (versBase = 1.0)
 * Utilise les puissances de 2 (système binaire standard)
 */
object DonneesDonnees {

    val categorie = Categorie(
        id          = "donnees",
        nom         = "Données",
        icone       = "💾",
        couleur     = "#2C3E50",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            // ── Système binaire (puissances de 2) ───────
            Unite("bit",       "Bit",        "bit",  1.0),             // Base
            Unite("octet",     "Octet",      "o",    8.0),
            Unite("kilooctet", "Kilooctet",  "Ko",   8192.0),          // 8 × 1024
            Unite("megaoctet", "Mégaoctet",  "Mo",   8388608.0),       // 8 × 1024²
            Unite("gigaoctet", "Gigaoctet",  "Go",   8589934592.0),    // 8 × 1024³
            Unite("teraoctet", "Téraoctet",  "To",   8796093022208.0), // 8 × 1024⁴
            Unite("petaoctet", "Pétaoctet",  "Po",   9.007e15),

            // ── Système décimal (puissances de 10) ──────
            Unite("kilobit",   "Kilobit",    "kbit", 1000.0),
            Unite("megabit",   "Mégabit",    "Mbit", 1000000.0),
            Unite("gigabit",   "Gigabit",    "Gbit", 1000000000.0),
            Unite("terabit",   "Térabit",    "Tbit", 1000000000000.0)
        )
    )
}
