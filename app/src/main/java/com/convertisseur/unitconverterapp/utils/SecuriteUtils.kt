package com.convertisseur.unitconverterapp.utils

import java.security.MessageDigest

/**
 * Utilitaire de sécurité pour le hashage des mots de passe
 * Utilise l'algorithme SHA-256 — les mots de passe ne sont jamais stockés en clair
 */
object SecuriteUtils {

    /**
     * Hashe un mot de passe en SHA-256
     * Le résultat est une chaîne hexadécimale de 64 caractères
     *
     * @param motDePasse Le mot de passe en clair saisi par l'utilisateur
     * @return           Le hash SHA-256 du mot de passe
     */
    fun hasherMotDePasse(motDePasse: String): String {
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest(motDePasse.toByteArray())

        // Convertir les bytes en chaîne hexadécimale
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Vérifie si un mot de passe en clair correspond à un hash stocké
     *
     * @param motDePasse Le mot de passe en clair à vérifier
     * @param hash       Le hash stocké en base de données
     * @return           true si le mot de passe correspond au hash
     */
    fun verifierMotDePasse(motDePasse: String, hash: String): Boolean {
        return hasherMotDePasse(motDePasse) == hash
    }
}
