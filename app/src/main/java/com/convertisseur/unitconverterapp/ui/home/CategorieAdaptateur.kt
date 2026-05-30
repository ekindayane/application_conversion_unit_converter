package com.convertisseur.unitconverterapp.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.convertisseur.unitconverterapp.data.model.Categorie
import com.convertisseur.unitconverterapp.databinding.ItemCategorieBinding

/**
 * Adaptateur RecyclerView pour la grille des catégories
 * Utilise ListAdapter avec DiffUtil pour des mises à jour efficaces
 *
 * @param surClic Callback appelé quand l'utilisateur tape sur une carte
 */
class CategorieAdaptateur(
    private val surClic: (Categorie) -> Unit
) : ListAdapter<Categorie, CategorieAdaptateur.VueHolder>(ComparateurCategorie()) {

    /**
     * Crée une nouvelle vue pour un élément de la grille
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VueHolder {
        val liaison = ItemCategorieBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VueHolder(liaison)
    }

    /**
     * Remplit une vue avec les données de la catégorie correspondante
     */
    override fun onBindViewHolder(holder: VueHolder, position: Int) {
        holder.lier(getItem(position))
    }

    /**
     * Méthode publique pour soumettre une nouvelle liste (avec DiffUtil)
     */
    fun soumettreListe(liste: List<Categorie>) {
        submitList(liste)
    }

    // ─────────────────────────────────────────────
    //  VUE HOLDER
    // ─────────────────────────────────────────────

    /**
     * Représente une carte de catégorie dans la grille
     */
    inner class VueHolder(
        private val liaison: ItemCategorieBinding
    ) : RecyclerView.ViewHolder(liaison.root) {

        /**
         * Lie les données d'une catégorie à la vue de la carte
         *
         * @param categorie La catégorie à afficher
         */
        fun lier(categorie: Categorie) {
            // Icône emoji de la catégorie
            liaison.texteIcone.text = categorie.icone

            // Nom de la catégorie
            liaison.texteNom.text = categorie.nom

            // Couleur de fond uniforme pour toutes les catégories (Bleu foncé transparent à 65%)
            try {
                // #A61E3A5F : Bleu plus prononcé avec 65% d'opacité (A6)
                liaison.carteCategorie.setCardBackgroundColor(Color.parseColor("#A61E3A5F"))
            } catch (e: Exception) {
                liaison.carteCategorie.setCardBackgroundColor(Color.parseColor("#1E3A5F"))
            }

            // Gestion du clic sur la carte
            liaison.root.setOnClickListener {
                surClic(categorie)
            }
        }
    }

    // ─────────────────────────────────────────────
    //  COMPARATEUR DIFF UTIL
    // ─────────────────────────────────────────────

    /**
     * Comparateur pour DiffUtil — optimise les mises à jour de la liste
     * Évite de redessiner toute la grille à chaque recherche
     */
    class ComparateurCategorie : DiffUtil.ItemCallback<Categorie>() {

        /** Vérifie si deux éléments représentent le même objet (par id) */
        override fun areItemsTheSame(ancien: Categorie, nouveau: Categorie): Boolean {
            return ancien.id == nouveau.id
        }

        /** Vérifie si le contenu de deux éléments est identique */
        override fun areContentsTheSame(ancien: Categorie, nouveau: Categorie): Boolean {
            return ancien == nouveau
        }
    }
}
