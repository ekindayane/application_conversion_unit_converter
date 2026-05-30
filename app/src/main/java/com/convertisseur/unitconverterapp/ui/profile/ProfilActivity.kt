package com.convertisseur.unitconverterapp.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.convertisseur.unitconverterapp.UnitConverterApp
import com.convertisseur.unitconverterapp.data.local.AppDatabase
import com.convertisseur.unitconverterapp.data.repository.UtilisateurRepository
import com.convertisseur.unitconverterapp.databinding.ActivityProfilBinding
import com.convertisseur.unitconverterapp.ui.auth.ConnexionActivity
import com.convertisseur.unitconverterapp.viewmodel.EtatProfil
import com.convertisseur.unitconverterapp.viewmodel.UtilisateurViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * Écran de profil utilisateur
 * Affiche les informations du compte et permet de les modifier
 * Gère : modification nom/email/MDP/photo, déconnexion, suppression de compte
 */
class ProfilActivity : AppCompatActivity() {

    private lateinit var liaison: ActivityProfilBinding

    // Utilisation du ViewModel global
    private val viewModel: UtilisateurViewModel by lazy {
        (application as UnitConverterApp).utilisateurViewModel
    }

    // URI de la nouvelle photo de profil sélectionnée
    private var nouvellePhotoUri: Uri? = null

    // Lanceur de sélection de photo depuis la galerie
    private val selectionneurPhoto = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            nouvellePhotoUri = it
            liaison.imagePhoto.setImageURI(it)
        }
    }

    // Mode édition actif ou non
    private var modeEdition = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivityProfilBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        configurerToolbar()
        configurerBoutons()
        observerEtat()
    }

    private fun configurerToolbar() {
        setSupportActionBar(liaison.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mon Profil"
        liaison.toolbar.setNavigationOnClickListener { finish() }
    }

    /**
     * Configure tous les boutons de l'écran profil
     */
    private fun configurerBoutons() {
        // Bouton édition / sauvegarde
        liaison.boutonEditer.setOnClickListener {
            if (modeEdition) {
                sauvegarderProfil()
            } else {
                activerModeEdition()
            }
        }

        // Changer la photo de profil
        liaison.imagePhoto.setOnClickListener {
            if (modeEdition) selectionneurPhoto.launch("image/*")
        }

        // Bouton déconnexion
        liaison.boutonDeconnecter.setOnClickListener {
            confirmerDeconnexion()
        }

        // Bouton supprimer le compte
        liaison.boutonSupprimerCompte.setOnClickListener {
            confirmerSuppressionCompte()
        }
    }

    /**
     * Observe les états du ViewModel et met à jour l'UI
     */
    private fun observerEtat() {
        lifecycleScope.launch {
            // Afficher les infos de l'utilisateur connecté
            launch {
                viewModel.utilisateurConnecte.collect { utilisateur ->
                    utilisateur?.let {
                        liaison.texteNom.setText(it.nom)
                        liaison.texteEmail.setText(it.email)

                        // Charger la photo si disponible
                        it.photoUri?.let { uri ->
                            liaison.imagePhoto.setImageURI(Uri.parse(uri))
                        }
                    }
                }
            }

            // Observer l'état de mise à jour du profil
            launch {
                viewModel.etatProfil.collect { etat ->
                    when (etat) {
                        is EtatProfil.Succes -> {
                            desactiverModeEdition()
                            Snackbar.make(liaison.root, "Profil mis à jour ✓", Snackbar.LENGTH_SHORT).show()
                            viewModel.reinitialiserEtatProfil()
                        }
                        is EtatProfil.Erreur -> {
                            Snackbar.make(liaison.root, etat.message, Snackbar.LENGTH_LONG).show()
                            viewModel.reinitialiserEtatProfil()
                        }
                        else -> {}
                    }
                }
            }

            // Indicateur de chargement
            launch {
                viewModel.chargement.collect { enChargement ->
                    liaison.barreChargement.visibility =
                        if (enChargement) View.VISIBLE else View.GONE
                    liaison.boutonEditer.isEnabled = !enChargement
                }
            }
        }
    }

    /**
     * Active le mode édition : champs modifiables, bouton devient "Sauvegarder"
     */
    private fun activerModeEdition() {
        modeEdition = true
        liaison.texteNom.isEnabled          = true
        liaison.texteEmail.isEnabled        = true
        liaison.champNouveauMdp.visibility  = View.VISIBLE
        liaison.boutonEditer.text           = "Sauvegarder"
        liaison.imagePhoto.alpha            = 0.7f // Indique que la photo est cliquable
    }

    /**
     * Désactive le mode édition après sauvegarde
     */
    private fun desactiverModeEdition() {
        modeEdition = false
        liaison.texteNom.isEnabled          = false
        liaison.texteEmail.isEnabled        = false
        liaison.champNouveauMdp.visibility  = View.GONE
        liaison.champNouveauMdp.setText("")
        liaison.boutonEditer.text           = "Modifier"
        liaison.imagePhoto.alpha            = 1f
    }

    /**
     * Sauvegarde les modifications du profil via le ViewModel
     */
    private fun sauvegarderProfil() {
        val nom        = liaison.texteNom.text.toString()
        val email      = liaison.texteEmail.text.toString()
        val nouveauMdp = liaison.champNouveauMdp.text.toString()
            .takeIf { it.isNotBlank() } // null si vide = mot de passe inchangé

        viewModel.mettreAJourProfil(
            nom        = nom,
            email      = email,
            nouveauMdp = nouveauMdp,
            photoUri   = nouvellePhotoUri?.toString()
        )
    }

    /**
     * Affiche une boîte de dialogue de confirmation avant déconnexion
     */
    private fun confirmerDeconnexion() {
        AlertDialog.Builder(this)
            .setTitle("Déconnexion")
            .setMessage("Voulez-vous vraiment vous déconnecter ?")
            .setPositiveButton("Déconnecter") { _, _ ->
                viewModel.deconnecter()
                naviguerVersConnexion()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    /**
     * Affiche une boîte de dialogue de confirmation avant suppression du compte
     */
    private fun confirmerSuppressionCompte() {
        AlertDialog.Builder(this)
            .setTitle("Supprimer le compte")
            .setMessage("Cette action est irréversible. Toutes vos données seront supprimées.")
            .setPositiveButton("Supprimer") { _, _ ->
                viewModel.supprimerCompte()
                naviguerVersConnexion()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    /**
     * Redirige vers l'écran de connexion en vidant la pile d'activités
     */
    private fun naviguerVersConnexion() {
        val intention = Intent(this, ConnexionActivity::class.java)
        intention.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intention)
        finish()
    }
}
