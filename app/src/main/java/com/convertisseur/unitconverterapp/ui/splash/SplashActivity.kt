package com.convertisseur.unitconverterapp.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import androidx.appcompat.app.AppCompatActivity
import com.convertisseur.unitconverterapp.databinding.ActivitySplashBinding
import com.convertisseur.unitconverterapp.ui.auth.ConnexionActivity

/**
 * Écran de démarrage affiché au lancement de l'application
 * Affiche le logo et le nom de l'app pendant 2 secondes
 * puis redirige vers l'écran de connexion
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    // View Binding pour accéder aux vues sans findViewById
    private lateinit var liaison: ActivitySplashBinding

    // Durée d'affichage du splash en millisecondes
    private val DUREE_SPLASH = 2000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        liaison = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(liaison.root)

        // Lancer l'animation d'apparition du logo et du texte
        lancerAnimation()

        // Rediriger vers la connexion après la durée du splash
        Handler(Looper.getMainLooper()).postDelayed({
            naviguerVersConnexion()
        }, DUREE_SPLASH)
    }

    /**
     * Animation d'apparition combinée : fondu + zoom
     * Appliquée sur le logo et le texte de l'application
     */
    private fun lancerAnimation() {
        // Animation de fondu (transparence 0 → 1)
        val fondu = AlphaAnimation(0f, 1f).apply {
            duration = 1000L
        }

        // Animation de zoom (80% → 100%)
        val zoom = ScaleAnimation(
            0.8f, 1f,   // X : de 80% à 100%
            0.8f, 1f,   // Y : de 80% à 100%
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 1000L
        }

        // Combiner les deux animations
        val animationCombinee = AnimationSet(true).apply {
            addAnimation(fondu)
            addAnimation(zoom)
        }

        // Appliquer sur le logo et le texte
        liaison.imageLogo.startAnimation(animationCombinee)
        liaison.texteNomApp.startAnimation(animationCombinee)
        liaison.texteTagline.startAnimation(animationCombinee)
    }

    /**
     * Navigue vers l'écran de connexion et ferme le Splash
     * Le splash ne doit pas être accessible via le bouton retour
     */
    private fun naviguerVersConnexion() {
        val intention = Intent(this, ConnexionActivity::class.java)
        startActivity(intention)
        finish() // Fermer le splash pour qu'il ne reste pas dans la pile
    }
}
