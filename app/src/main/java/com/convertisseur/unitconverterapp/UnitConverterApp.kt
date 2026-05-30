package com.convertisseur.unitconverterapp

import android.app.Application
import com.convertisseur.unitconverterapp.data.local.AppDatabase
import com.convertisseur.unitconverterapp.data.repository.UtilisateurRepository
import com.convertisseur.unitconverterapp.viewmodel.UtilisateurViewModel

/**
 * Classe Application personnalisée pour gérer le singleton du ViewModel
 * Permet de conserver la session utilisateur à travers toutes les activités
 */
class UnitConverterApp : Application() {

    lateinit var utilisateurViewModel: UtilisateurViewModel
        private set

    override fun onCreate() {
        super.onCreate()
        
        // Initialiser le repository et le ViewModel global
        val dao = AppDatabase.obtenirInstance(this).utilisateurDao()
        val depot = UtilisateurRepository(dao)
        utilisateurViewModel = UtilisateurViewModel(depot)
    }
}
