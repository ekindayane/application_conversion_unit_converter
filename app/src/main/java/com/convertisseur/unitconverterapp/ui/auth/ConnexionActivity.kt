package com.convertisseur.unitconverterapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.convertisseur.unitconverterapp.UnitConverterApp
import com.convertisseur.unitconverterapp.data.local.AppDatabase
import com.convertisseur.unitconverterapp.data.repository.UtilisateurRepository
import com.convertisseur.unitconverterapp.databinding.ActivityConnexionBinding
import com.convertisseur.unitconverterapp.ui.home.AccueilActivity
import com.convertisseur.unitconverterapp.viewmodel.EtatConnexion
import com.convertisseur.unitconverterapp.viewmodel.UtilisateurViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * Écran de connexion utilisateur
 * Permet à l'utilisateur de s'authentifier avec email et mot de passe
 * Redirige vers l'accueil en cas de succès, vers l'inscription si besoin
 */
class ConnexionActivity : AppCompatActivity() {

    private lateinit var liaison: ActivityConnexionBinding

    // Utilisation du ViewModel global depuis la classe Application
    private val viewModel: UtilisateurViewModel by lazy {
        (application as UnitConverterApp).utilisateurViewModel
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivityConnexionBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        configurerBoutons()
        observerEtatConnexion()
    }

    /**
     * Configure les actions des boutons : connexion et inscription
     */
    private fun configurerBoutons() {
        // Bouton "Se connecter"
        liaison.boutonConnexion.setOnClickListener {
            val email      = liaison.champEmail.text.toString()
            val motDePasse = liaison.champMotDePasse.text.toString()
            viewModel.connecter(email, motDePasse)
        }

        // Lien "Créer un compte"
        liaison.texteCreerCompte.setOnClickListener {
            startActivity(Intent(this, InscriptionActivity::class.java))
        }

        // Bouton visibilité mot de passe
        liaison.boutonVisibilite.setOnClickListener {
            basculerVisibiliteMotDePasse()
        }
    }

    /**
     * Observe les changements d'état de connexion et met à jour l'UI
     */
    private fun observerEtatConnexion() {
        lifecycleScope.launch {
            viewModel.etatConnexion.collect { etat ->
                when (etat) {
                    is EtatConnexion.Initial  -> afficherFormulaire()
                    is EtatConnexion.EnCours  -> afficherChargement()
                    is EtatConnexion.Succes   -> naviguerVersAccueil()
                    is EtatConnexion.Erreur   -> afficherErreur(etat.message)
                }
            }
        }
    }

    /** Affiche l'état normal du formulaire */
    private fun afficherFormulaire() {
        liaison.barreChargement.visibility  = View.GONE
        liaison.boutonConnexion.isEnabled   = true
    }

    /** Affiche l'indicateur de chargement pendant la vérification */
    private fun afficherChargement() {
        liaison.barreChargement.visibility  = View.VISIBLE
        liaison.boutonConnexion.isEnabled   = false
    }

    /** Navigue vers l'accueil après connexion réussie */
    private fun naviguerVersAccueil() {
        val intention = Intent(this, AccueilActivity::class.java)
        // Vider la pile pour empêcher le retour vers la connexion
        intention.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intention)
        finish()
    }

    /** Affiche un message d'erreur via Snackbar */
    private fun afficherErreur(message: String) {
        liaison.barreChargement.visibility = View.GONE
        liaison.boutonConnexion.isEnabled  = true
        Snackbar.make(liaison.root, message, Snackbar.LENGTH_LONG).show()
    }

    /**
     * Bascule la visibilité du champ mot de passe
     * Entre texte visible et masqué
     */
    private fun basculerVisibiliteMotDePasse() {
        val champ = liaison.champMotDePasse
        val estVisible = champ.inputType ==
                android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD

        champ.inputType = if (estVisible) {
            // Masquer le mot de passe
            android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        } else {
            // Afficher le mot de passe
            android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        }

        // Mettre à jour l'icône du bouton visibilité
        liaison.boutonVisibilite.setImageResource(
            if (estVisible) android.R.drawable.ic_menu_view
            else android.R.drawable.ic_secure
        )

        // Replacer le curseur en fin de texte
        champ.setSelection(champ.text?.length ?: 0)
    }
}
