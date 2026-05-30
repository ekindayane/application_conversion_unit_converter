package com.convertisseur.unitconverterapp.ui.conversion

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.convertisseur.unitconverterapp.data.model.Unite
import com.convertisseur.unitconverterapp.data.repository.ConversionRepository
import com.convertisseur.unitconverterapp.databinding.ActivityConversionBinding
import com.convertisseur.unitconverterapp.viewmodel.ConversionViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * Écran de conversion
 * Affiche deux dropdowns (unité source / cible), un champ de saisie
 * et le résultat mis à jour en temps réel
 */
class ConversionActivity : AppCompatActivity() {

    companion object {
        /** Clé pour recevoir l'id de la catégorie depuis AccueilActivity */
        const val CLE_CATEGORIE_ID = "categorie_id"
    }

    private lateinit var liaison: ActivityConversionBinding

    private val viewModel: ConversionViewModel by viewModels {
        ConversionViewModel.Fabrique(ConversionRepository())
    }

    // Liste des unités de la catégorie courante
    private var listeUnites: List<Unite> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivityConversionBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        // Récupérer la catégorie passée depuis l'accueil
        val categorieId = intent.getStringExtra(CLE_CATEGORIE_ID)

        configurerToolbar()
        configurerSaisie()
        configurerBoutons()
        observerEtat()

        // Sélectionner la catégorie dans le ViewModel
        categorieId?.let { id ->
            val depot = ConversionRepository()
            val categorie = depot.obtenirCategorieParId(id)
            categorie?.let {
                viewModel.selectionnerCategorie(it)
                liaison.titreCategorieHeader.text = it.nom
                liaison.toolbar.title = "" // Masquer le titre dans la toolbar
                listeUnites = it.unites
                configurerDropdowns(it.unites)
            }
        }
    }

    /**
     * Configure la toolbar avec le bouton retour
     */
    private fun configurerToolbar() {
        setSupportActionBar(liaison.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        liaison.toolbar.setNavigationOnClickListener { finish() }
    }

    /**
     * Configure le champ de saisie avec mise à jour en temps réel
     */
    private fun configurerSaisie() {
        liaison.champValeur.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.mettreAJourValeur(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    /**
     * Configure les boutons : swap (inverser) et copier le résultat
     */
    private fun configurerBoutons() {
        // Bouton inverser les unités ⇅
        liaison.boutonInverser.setOnClickListener {
            viewModel.inverserUnites()
            // Synchroniser les dropdowns avec les nouvelles unités
            val indexSource = listeUnites.indexOf(viewModel.uniteSource.value)
            val indexCible  = listeUnites.indexOf(viewModel.uniteCible.value)
            if (indexSource >= 0) liaison.dropdownSource.setSelection(indexSource)
            if (indexCible >= 0)  liaison.dropdownCible.setSelection(indexCible)
        }

        // Bouton copier le résultat dans le presse-papier
        liaison.boutonCopier.setOnClickListener {
            val resultat = viewModel.resultat.value
            if (!resultat.isNullOrBlank()) {
                val presse = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip   = ClipData.newPlainText("resultat_conversion", resultat)
                presse.setPrimaryClip(clip)
                Snackbar.make(liaison.root, "Résultat copié !", Snackbar.LENGTH_SHORT).show()
            }
        }

        // Bouton réinitialiser
        liaison.boutonReinitialiser.setOnClickListener {
            viewModel.reinitialiser()
            liaison.champValeur.setText("")
        }
    }

    /**
     * Configure les deux dropdowns (spinner) avec la liste des unités
     *
     * @param unites La liste des unités de la catégorie sélectionnée
     */
    private fun configurerDropdowns(unites: List<Unite>) {
        // Créer la liste des libellés affichés (nom + symbole)
        val libelles = unites.map { "${it.nom} (${it.symbole})" }

        val adaptateur = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            libelles
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Dropdown SOURCE
        liaison.dropdownSource.adapter = adaptateur
        liaison.dropdownSource.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.selectionnerUniteSource(unites[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Dropdown CIBLE (sélectionner la 2e unité par défaut)
        liaison.dropdownCible.adapter = adaptateur
        liaison.dropdownCible.setSelection(1)
        liaison.dropdownCible.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.selectionnerUniteCible(unites[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    /**
     * Observe les StateFlow du ViewModel et met à jour l'UI en conséquence
     */
    private fun observerEtat() {
        lifecycleScope.launch {
            // Résultat de la conversion
            launch {
                viewModel.resultat.collect { resultat ->
                    if (resultat != null) {
                        liaison.texteResultat.text       = resultat
                        liaison.texteResultat.visibility = View.VISIBLE
                        liaison.boutonCopier.visibility  = View.VISIBLE
                        liaison.texteErreur.visibility   = View.GONE
                    } else {
                        liaison.texteResultat.visibility = View.INVISIBLE
                        liaison.boutonCopier.visibility  = View.GONE
                    }
                }
            }

            // Symbole de l'unité cible affiché à côté du résultat
            launch {
                viewModel.uniteCible.collect { unite ->
                    liaison.texteSymboleCible.text = unite?.nom ?: ""
                }
            }

            // Message d'erreur
            launch {
                viewModel.erreur.collect { erreur ->
                    if (erreur != null) {
                        liaison.texteErreur.text      = erreur
                        liaison.texteErreur.visibility = View.VISIBLE
                    } else {
                        liaison.texteErreur.visibility = View.GONE
                    }
                }
            }
        }
    }
}
