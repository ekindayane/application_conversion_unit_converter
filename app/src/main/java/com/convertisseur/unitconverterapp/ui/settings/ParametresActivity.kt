package com.convertisseur.unitconverterapp.ui.settings

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.convertisseur.unitconverterapp.databinding.ActivityParametresBinding

/**
 * Écran des paramètres de l'application
 * Gère : thème clair/sombre, nombre de décimales, informations sur l'app
 * Les préférences sont persistées via SharedPreferences
 */
class ParametresActivity : AppCompatActivity() {

    private lateinit var liaison: ActivityParametresBinding

    companion object {
        // Clés SharedPreferences
        const val PREFS_NOM          = "prefs_convertisseur"
        const val CLE_THEME_SOMBRE   = "theme_sombre"
        const val CLE_DECIMALES      = "nb_decimales"

        // Valeur par défaut pour les décimales
        const val DECIMALES_DEFAUT   = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivityParametresBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        configurerToolbar()
        chargerPreferences()
        configurerBoutons()
    }

    private fun configurerToolbar() {
        setSupportActionBar(liaison.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Paramètres"
        liaison.toolbar.setNavigationOnClickListener { finish() }
    }

    /**
     * Charge et applique les préférences sauvegardées à l'UI
     */
    private fun chargerPreferences() {
        val prefs = getSharedPreferences(PREFS_NOM, Context.MODE_PRIVATE)

        // Thème sombre
        val themeSombre = prefs.getBoolean(CLE_THEME_SOMBRE, false)
        liaison.switchTheme.isChecked = themeSombre
        liaison.texteEtatTheme.text   = if (themeSombre) "Sombre" else "Clair"

        // Nombre de décimales (spinner : options 0 à 8)
        val nbDecimales = prefs.getInt(CLE_DECIMALES, DECIMALES_DEFAUT)
        liaison.spinnerDecimales.setSelection(nbDecimales)
    }

    /**
     * Configure les interactions : switch thème et spinner décimales
     */
    private fun configurerBoutons() {
        val prefs = getSharedPreferences(PREFS_NOM, Context.MODE_PRIVATE)

        // Switch thème clair / sombre
        liaison.switchTheme.setOnCheckedChangeListener { _, estSombre ->
            // Sauvegarder la préférence
            prefs.edit().putBoolean(CLE_THEME_SOMBRE, estSombre).apply()

            // Mettre à jour le label
            liaison.texteEtatTheme.text = if (estSombre) "Sombre" else "Clair"

            // Appliquer le thème immédiatement
            AppCompatDelegate.setDefaultNightMode(
                if (estSombre) AppCompatDelegate.MODE_NIGHT_YES
                else           AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Spinner nombre de décimales
        liaison.spinnerDecimales.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    // Sauvegarder le nombre de décimales choisi (0 à 8)
                    prefs.edit().putInt(CLE_DECIMALES, position).apply()
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
    }
}
