package com.convertisseur.unitconverterapp.data.source

import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.model.TypeConversion
import com.convertisseur.unitconverterapp.data.model.Unite

/**
 * Données statiques de la catégorie Devises / Monnaies
 * Unité de base pivot : Euro (versBase = 1.0)
 * ⚠️ Taux fixes intégrés — non mis à jour en temps réel
 * Taux de référence approximatifs (mai 2026)
 */
object DonneesDevises {

    val categorie = Categorie(
        id          = "devises",
        nom         = "Devises",
        icone       = "💱",
        couleur     = "#F1C40F",
        typeSpecial = TypeConversion.STANDARD,
        unites      = listOf(
            // ── Europe ──────────────────────────────────
            Unite("eur", "Euro",             "EUR", 1.0),          // Base
            Unite("gbp", "Livre sterling",   "GBP", 1.17),
            Unite("chf", "Franc suisse",     "CHF", 0.94),
            Unite("nok", "Couronne norvég.", "NOK", 0.087),
            Unite("sek", "Couronne suédoise","SEK", 0.088),
            Unite("dkk", "Couronne danoise", "DKK", 0.134),

            // ── Amériques ───────────────────────────────
            Unite("usd", "Dollar US",        "USD", 0.92),
            Unite("cad", "Dollar canadien",  "CAD", 0.68),
            Unite("brl", "Réal brésilien",   "BRL", 0.18),
            Unite("mxn", "Peso mexicain",    "MXN", 0.048),
            Unite("ars", "Peso argentin",    "ARS", 0.001),

            // ── Asie / Pacifique ────────────────────────
            Unite("jpy", "Yen japonais",     "JPY", 0.0062),
            Unite("cny", "Yuan chinois",     "CNY", 0.127),
            Unite("krw", "Won sud-coréen",   "KRW", 0.00067),
            Unite("inr", "Roupie indienne",  "INR", 0.011),
            Unite("aud", "Dollar australien","AUD", 0.60),
            Unite("nzd", "Dollar néo-zél.",  "NZD", 0.55),
            Unite("sgd", "Dollar singapo.",  "SGD", 0.69),
            Unite("hkd", "Dollar hong-kong", "HKD", 0.118),

            // ── Moyen-Orient / Afrique ──────────────────
            Unite("mad", "Dirham marocain",  "MAD", 0.092),
            Unite("aed", "Dirham émirien",   "AED", 0.25),
            Unite("sar", "Riyal saoudien",   "SAR", 0.245),
            Unite("try", "Livre turque",     "TRY", 0.027),
            Unite("zar", "Rand sud-africain","ZAR", 0.050),
            Unite("egp", "Livre égyptienne", "EGP", 0.019),

            // ── Cryptomonnaies (valeurs approximatives) ─
            Unite("btc", "Bitcoin",          "BTC", 95000.0),
            Unite("eth", "Ethereum",         "ETH", 3200.0)
        )
    )
}
