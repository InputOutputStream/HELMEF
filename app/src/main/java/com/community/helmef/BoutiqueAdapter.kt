package com.community.helmef
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.community.helmef.R
import com.community.helmef.ui.home.Boutique

class BoutiqueAdapter(
    private val items: List<Boutique>,
    private val onBoutiqueClick: (Double, Double, String, Double) -> Unit // Callback pour renvoyer les coordonnées de la boutique
) : RecyclerView.Adapter<BoutiqueAdapter.BoutiqueViewHolder>() {

    inner class BoutiqueViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nomBoutique: TextView = view.findViewById(R.id.nomBoutique)
        val descriptionBoutique: TextView = view.findViewById(R.id.descriptionBoutique)
        val exempleArticles: TextView = view.findViewById(R.id.exempleArticles)
        val idDistance: TextView = view.findViewById(R.id.idDistance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoutiqueViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_boutique, parent, false)
        return BoutiqueViewHolder(view)
    }

    override fun onBindViewHolder(holder: BoutiqueViewHolder, position: Int) {
        val boutique = items[position]
        holder.nomBoutique.text = boutique.nomBoutique
        holder.descriptionBoutique.text = boutique.categorie
        holder.exempleArticles.text = boutique.articles
        holder.idDistance.text = String.format("%.2f mètres", boutique.distance) // Afficher en km

        // Gestion du clic
        holder.itemView.setOnClickListener {
            // Passer les coordonnées de la boutique dans le callback
            val latitude = boutique.latitude.toDoubleOrNull() ?: 0.0
            val longitude = boutique.longitude.toDoubleOrNull() ?: 0.0
            onBoutiqueClick(latitude, longitude, boutique.nomBoutique, boutique.distance.toDouble())
        }
    }

    override fun getItemCount(): Int = items.size
}