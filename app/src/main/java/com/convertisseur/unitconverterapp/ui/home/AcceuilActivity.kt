package com.convertisseur.unitconverterapp.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.data.repository.ConversionRepository
import com.convertisseur.unitconverterapp.databinding.ActivityAcceuilBinding
import com.convertisseur.unitconverterapp.ui.conversion.ConversionActivity
import com.convertisseur.unitconverterapp.ui.profile.ProfilActivity
import com.convertisseur.unitconverterapp.ui.settings.ParametresActivity
import com.convertisseur.unitconverterapp.viewmodel.ConversionViewModel
import kotlinx.coroutines.launch

/**
 * Écran principal de l'application
 * Affiche la grille des 17 catégories de conversion
 * Permet la recherche et l'accès au profil et aux paramètres
 */
class AccueilActivity : AppCompatActivity() {

    private lateinit var liaison: ActivityAcceuilBinding

    private val viewModel: ConversionViewModel by viewModels {
        ConversionViewModel.Fabrique(ConversionRepository())
    }

    // Adaptateur de la grille des catégories
    private lateinit var adaptateur: CategorieAdaptateur

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivityAcceuilBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        configurerGrille()
        configurerRecherche()
        configurerBoutons()
        observerCategories()
    }

    /**
     * Initialise le RecyclerView en grille 2 colonnes
     */
    private fun configurerGrille() {
        adaptateur = CategorieAdaptateur { categorie ->
            naviguerVersConversion(categorie)
        }

        liaison.grilleCategories.apply {
            layoutManager = GridLayoutManager(
                this@AccueilActivity,
                2 // Nombre de colonnes
            )
            adapter = adaptateur
            // Animation fluide au chargement
            itemAnimator?.changeDuration = 0
        }
    }

    /**
     * Configure la barre de recherche pour filtrer les catégories en temps réel
     */
    private fun configurerRecherche() {
        liaison.champRecherche.doOnTextChanged { texte, _, _, _ ->
            viewModel.rechercherCategorie(texte?.toString() ?: "")
        }
    }

    /**
     * Configure les boutons de navigation : profil et paramètres
     */
    private fun configurerBoutons() {
        // Bouton profil (icône en haut à droite)
        liaison.boutonProfil.setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        // Bouton paramètres
        liaison.boutonParametres.setOnClickListener {
            startActivity(Intent(this, ParametresActivity::class.java))
        }
    }

    /**
     * Observe la liste des catégories filtrées et met à jour la grille
     */
    private fun observerCategories() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.categories.collect { listeCategories ->
                    adaptateur.soumettreListe(listeCategories)

                    // Afficher un message si aucun résultat trouvé
                    liaison.texteAucunResultat.visibility =
                        if (listeCategories.isEmpty()) View.VISIBLE
                        else View.GONE
                }
            }
        }
    }

    /**
     * Navigue vers l'écran de conversion pour la catégorie sélectionnée
     *
     * @param categorie La catégorie choisie par l'utilisateur
     */
    private fun naviguerVersConversion(categorie: Categorie) {
        viewModel.selectionnerCategorie(categorie)
        val intention = Intent(this, ConversionActivity::class.java).apply {
            // Passer l'id de la catégorie à l'activité suivante
            putExtra(ConversionActivity.CLE_CATEGORIE_ID, categorie.id)
        }
        startActivity(intention)
    }
}
