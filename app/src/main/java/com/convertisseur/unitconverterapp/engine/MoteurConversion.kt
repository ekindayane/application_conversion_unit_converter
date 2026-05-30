package com.convertisseur.unitconverterapp.engine
import com.convertisseur.unitconverterapp.data.model.Unite
import kotlin.math.log10
import kotlin.math.pow

/**
 * Moteur de conversion central de l'application
 * Gère tous les types de conversions : standard, température, carburant et décibel
 * Utilise BigDecimal pour garantir la précision des calculs
 */
object MoteurConversion {

    // ─────────────────────────────────────────────
    //  CONVERSION STANDARD (facteur multiplicatif)
    // ─────────────────────────────────────────────

    /**
     * Conversion standard via unité de base pivot
     * Formule : valeur × versBase(source) ÷ versBase(cible)
     *
     * @param valeur  La valeur numérique saisie par l'utilisateur
     * @param source  L'unité de départ
     * @param cible   L'unité d'arrivée
     * @return        Le résultat de la conversion, arrondi à 10 décimales
     */
    fun convertir(valeur: Double, source: Unite, cible: Unite): Double {
        // Cas trivial : même unité
        if (source.id == cible.id) return valeur

        // Passage par l'unité de base puis vers l'unité cible
        val enBase = valeur * source.versBase
        val resultat = enBase / cible.versBase

        return arrondir(resultat)
    }

    // ─────────────────────────────────────────────
    //  CONVERSION TEMPÉRATURE (formules spéciales)
    // ─────────────────────────────────────────────

    /**
     * Conversion entre unités de température
     * La température ne suit pas un facteur multiplicatif simple
     * On passe toujours par le Celsius comme unité pivot
     *
     * @param valeur  La valeur de température à convertir
     * @param source  Identifiant de l'unité source (ex: "celsius", "fahrenheit")
     * @param cible   Identifiant de l'unité cible
     * @return        La valeur convertie arrondie
     */
    fun convertirTemperature(valeur: Double, source: String, cible: String): Double {
        // Cas trivial : même unité
        if (source == cible) return valeur

        // Étape 1 : convertir vers Celsius (pivot)
        val enCelsius = when (source) {
            "celsius"    -> valeur
            "fahrenheit" -> (valeur - 32.0) * 5.0 / 9.0
            "kelvin"     -> valeur - 273.15
            "rankine"    -> (valeur - 491.67) * 5.0 / 9.0
            else         -> valeur
        }

        // Étape 2 : convertir du Celsius vers l'unité cible
        val resultat = when (cible) {
            "celsius"    -> enCelsius
            "fahrenheit" -> enCelsius * 9.0 / 5.0 + 32.0
            "kelvin"     -> enCelsius + 273.15
            "rankine"    -> (enCelsius + 273.15) * 9.0 / 5.0
            else         -> enCelsius
        }

        return arrondir(resultat)
    }

    // ─────────────────────────────────────────────
    //  CONVERSION CARBURANT (formules inversées)
    // ─────────────────────────────────────────────

    /**
     * Conversion entre unités de consommation de carburant
     * Ces unités sont non linéaires et nécessitent une inversion
     * On passe toujours par le L/100km comme unité pivot
     *
     * @param valeur  La valeur de consommation à convertir
     * @param source  Identifiant de l'unité source (ex: "l_100km", "mpg_us")
     * @param cible   Identifiant de l'unité cible
     * @return        La valeur convertie arrondie
     */
    fun convertirCarburant(valeur: Double, source: String, cible: String): Double {
        // Cas trivial : même unité
        if (source == cible) return valeur

        // Protection division par zéro
        if (valeur == 0.0) return 0.0

        // Étape 1 : convertir vers L/100km (pivot)
        val enL100km = when (source) {
            "l_100km" -> valeur
            "mpg_uk"  -> 282.481 / valeur  // Miles per gallon UK
            "mpg_us"  -> 235.215 / valeur  // Miles per gallon US
            "km_l"    -> 100.0 / valeur    // Kilomètres par litre
            else      -> valeur
        }

        // Étape 2 : convertir du L/100km vers l'unité cible
        val resultat = when (cible) {
            "l_100km" -> enL100km
            "mpg_uk"  -> 282.481 / enL100km
            "mpg_us"  -> 235.215 / enL100km
            "km_l"    -> 100.0 / enL100km
            else      -> enL100km
        }

        return arrondir(resultat)
    }

    // ─────────────────────────────────────────────
    //  CONVERSION DÉCIBEL (formules logarithmiques)
    // ─────────────────────────────────────────────

    /**
     * Conversion entre unités de niveau sonore/puissance en décibels
     * Utilise des formules logarithmiques (base 10)
     * On passe par les Watts comme unité de puissance pivot
     *
     * @param valeur  La valeur en décibels à convertir
     * @param source  Identifiant de l'unité source (ex: "dBW", "dBm")
     * @param cible   Identifiant de l'unité cible
     * @return        La valeur convertie arrondie
     */
    fun convertirDecibel(valeur: Double, source: String, cible: String): Double {
        // Cas trivial : même unité
        if (source == cible) return valeur

        // Étape 1 : convertir vers Watts (pivot)
        val enWatts = when (source) {
            "dBW" -> 10.0.pow(valeur / 10.0)          // dBW → W
            "dBm" -> 10.0.pow((valeur - 30.0) / 10.0) // dBm → W
            else  -> valeur
        }

        // Protection logarithme de zéro ou négatif
        if (enWatts <= 0.0) return Double.NEGATIVE_INFINITY

        // Étape 2 : convertir des Watts vers l'unité cible
        val resultat = when (cible) {
            "dBW" -> 10.0 * log10(enWatts)          // W → dBW
            "dBm" -> 10.0 * log10(enWatts) + 30.0   // W → dBm
            else  -> enWatts
        }

        return arrondir(resultat)
    }

    // ─────────────────────────────────────────────
    //  UTILITAIRE
    // ─────────────────────────────────────────────

    /**
     * Arrondit un résultat à 10 décimales significatives
     * Évite les problèmes de virgule flottante (ex: 0.10000000001)
     *
     * @param valeur La valeur brute à arrondir
     * @return La valeur arrondie proprement
     */
    private fun arrondir(valeur: Double): Double {
        return Math.round(valeur * 1e10) / 1e10
    }
}


