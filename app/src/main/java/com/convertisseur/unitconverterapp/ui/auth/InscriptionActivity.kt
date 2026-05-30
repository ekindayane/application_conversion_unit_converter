package com.convertisseur.unitconverterapp.ui.auth


import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.convertisseur.unitconverterapp.UnitConverterApp
import com.convertisseur.unitconverterapp.data.local.AppDatabase
import com.convertisseur.unitconverterapp.data.repository.UtilisateurRepository
import com.convertisseur.unitconverterapp.databinding.ActivityInscriptionBinding
import com.convertisseur.unitconverterapp.ui.home.AccueilActivity
import com.convertisseur.unitconverterapp.viewmodel.EtatInscription
import com.convertisseur.unitconverterapp.viewmodel.UtilisateurViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * Écran de création de compte utilisateur
 * Collecte : nom, email, mot de passe, photo de profil (optionnelle)
 * Redirige vers l'accueil après inscription réussie (connexion automatique)
 */
class InscriptionActivity : AppCompatActivity() {

    private lateinit var liaison: ActivityInscriptionBinding

    // URI de la photo sélectionnée par l'utilisateur (null si aucune)
    private var uriPhoto: Uri? = null

    // Lanceur de sélection de photo depuis la galerie
    private val selectionneurPhoto = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            uriPhoto = it
            // Afficher la photo sélectionnée dans le cercle de profil
            liaison.imagePhoto.setImageURI(it)
        }
    }

    // Utilisation du ViewModel global
    private val viewModel: UtilisateurViewModel by lazy {
        (application as UnitConverterApp).utilisateurViewModel
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivityInscriptionBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        configurerBoutons()
        observerEtatInscription()
    }

    /**
     * Configure les actions de tous les éléments interactifs de l'écran
     */
    private fun configurerBoutons() {
        // Bouton retour (toolbar)
        liaison.boutonRetour.setOnClickListener { finish() }

        // Zone de photo : ouvre la galerie au tap
        liaison.conteneurPhoto.setOnClickListener {
            selectionneurPhoto.launch("image/*")
        }

        // Bouton "Créer mon compte"
        liaison.boutonInscription.setOnClickListener {
            val nom             = liaison.champNom.text.toString()
            val email           = liaison.champEmail.text.toString()
            val motDePasse      = liaison.champMotDePasse.text.toString()
            val confirmation    = liaison.champConfirmation.text.toString()

            viewModel.inscrire(
                nom             = nom,
                email           = email,
                motDePasse      = motDePasse,
                confirmationMdp = confirmation,
                photoUri        = uriPhoto?.toString()
            )
        }
    }

    /**
     * Observe les changements d'état d'inscription et met à jour l'UI
     */
    private fun observerEtatInscription() {
        lifecycleScope.launch {
            viewModel.etatInscription.collect { etat ->
                when (etat) {
                    is EtatInscription.Initial  -> afficherFormulaire()
                    is EtatInscription.EnCours  -> afficherChargement()
                    is EtatInscription.Succes   -> naviguerVersAccueil()
                    is EtatInscription.Erreur   -> afficherErreur(etat.message)
                }
            }
        }
    }

    private fun afficherFormulaire() {
        liaison.barreChargement.visibility  = View.GONE
        liaison.boutonInscription.isEnabled = true
    }

    private fun afficherChargement() {
        liaison.barreChargement.visibility  = View.VISIBLE
        liaison.boutonInscription.isEnabled = false
    }

    private fun naviguerVersAccueil() {
        val intention = Intent(this, AccueilActivity::class.java)
        intention.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intention)
        finish()
    }

    private fun afficherErreur(message: String) {
        liaison.barreChargement.visibility  = View.GONE
        liaison.boutonInscription.isEnabled = true
        Snackbar.make(liaison.root, message, Snackbar.LENGTH_LONG).show()
    }
}
