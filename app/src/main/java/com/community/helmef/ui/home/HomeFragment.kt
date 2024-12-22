package com.community.helmef.ui.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.community.helmef.BoutiqueAdapter
import com.community.helmef.IAActivity
import com.community.helmef.databinding.FragmentHomeBinding

data class Boutique(
    val nom: String,
    val categorie: String,
    val articles: String
)

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val boutiqueList = listOf(
        Boutique("Rosa Beauty", "Mode", "Robe, Sac, Chaussures"),
        Boutique("Kamdem Computer", "Électronique", "Téléphone, Ordinateur, Casque"),
        Boutique("Santa Lucia", "Alimentation", "Pain, Lait, Fromage"),
        Boutique("Tagne All", "Bricolage", "Marteau, Clou, Scie, Ecrou, rondelle"),
        Boutique("Sportify Pro", "Sport", "Ballon, Raquette, Vélos"),
        Boutique("Déco Chic", "Décoration", "Vase, Tableau, Bougie"),
        Boutique("Livre & Co", "Livres", "Roman, Manga, BD"),
        Boutique("Kid's Paradise", "Jouets", "Puzzle, Poupée, Voiture"),
        Boutique("Green Garden", "Jardinage", "Plante, Engrais, Pot"),
        Boutique("MediCare", "Pharmacie", "Médicaments, Vitamines, Bandages"),
        Boutique("Fashion Hub", "Mode", "T-shirts, Jeans, Vestes, Accessoires, Robes, Lunettes, Montres, Écharpes"),
        Boutique("Tech World", "Électronique", "Smartphones, Tablettes, Écouteurs, Chargeurs, Batteries, Télévisions"),
        Boutique("Fresh Market", "Alimentation", "Fruits, Légumes, Jus, Fromages, Charcuteries, Pain, Yaourts"),
        Boutique("ProTools", "Bricolage", "Visseuse, Perceuse, Marteau, Niveau à bulle, Pince, Tournevis, Ruban adhésif"),
        Boutique("Sportland", "Sport", "Haltères, Gants de boxe, Tapis de yoga, Balles de tennis, Vélos, Casques, Vêtements sportifs"),
        Boutique("Artistic Touch", "Décoration", "Bougies, Lampes, Coussins, Plantes décoratives, Rideaux, Vases, Miroirs"),
        Boutique("Book Nook", "Livres", "Roman, Science-fiction, Fantasy, Polars, Biographies, Livres de cuisine, Bandes dessinées, Poésie"),
        Boutique("Kids' Corner", "Jouets", "Puzzles, Poupées, Figurines, Jeux de société, Voitures miniatures, Légos"),
        Boutique("Nature & Care", "Jardinage", "Fleurs, Pots de fleurs, Terreau, Engrais, Arrosoirs, Ciseaux de jardinage, Gants de jardin"),
        Boutique("PharmaPlus", "Pharmacie", "Aspirines, Crèmes, Pansements, Sirop pour la toux, Vitamines, Suppositoires, Gels désinfectants"),
        Boutique("Urban Styles", "Mode", "Casquettes, Sneakers, Sweats, Shorts, Bijoux, Bonnets"),
        Boutique("Pixel Tech", "Électronique", "PC Gaming, Écrans, Imprimantes, Souris, Claviers, SSD, Microphones"),
        Boutique("Gourmet Express", "Alimentation", "Poissons, Riz, Sauces, Épices, Thé, Café, Biscuits"),
        Boutique("MasterCraft", "Bricolage", "Scie électrique, Échelles, Outillage électrique, Ruban à mesurer, Clé à molette"),
        Boutique("Adventure Gear", "Sport", "Chaussures de randonnée, Tentes, Sacs à dos, Lampes frontales, Vêtements thermiques, Bottes"),
        Boutique("Elegant Wear", "Mode", "Jupes, Robes, Ceintures, Colliers, Gants, Vestes en cuir, Chaussures, Bagues"),
        Boutique("Digital Hub", "Électronique", "Caméras, Claviers, Smartphones, Écouteurs, Power banks, Moniteurs, Drones"),
        Boutique("Daily Fresh", "Alimentation", "Légumes, Fruits, Viande, Poissons, Fromages, Beurre, Pâtes, Céréales"),
        Boutique("FixIt Pro", "Bricolage", "Colle, Vis, Marteaux, Perceuses, Outillage électrique, Gants, Rubans, Équerres"),
        Boutique("ActiveLife", "Sport", "Vélos, Tapis de course, Haltères, Bandes élastiques, Ballons, Chaussures de sport"),
        Boutique("Home Décor", "Décoration", "Rideaux, Lampes, Tapis, Meubles, Tableaux, Bougies, Horloges, Plantes artificielles"),
        Boutique("Page Turners", "Livres", "Romans historiques, Thrillers, Essais, Manuels, Recueils de poésie, Encyclopédies, Magazines"),
        Boutique("Play World", "Jouets", "Jeux de construction, Voitures téléguidées, Peluches, Jeux éducatifs, Trains miniatures, Figurines"),
        Boutique("Green Touch", "Jardinage", "Arbres fruitiers, Rosiers, Semences, Sécateurs, Pots en terre cuite, Arrosoirs, Filets"),
        Boutique("WellCare", "Pharmacie", "Sirop, Antiseptiques, Gels, Bandages, Crèmes, Thermomètres, Masques, Compresses")

    )

    private val filteredList = mutableListOf<Boutique>()
    private lateinit var adapter: BoutiqueAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupRecyclerView()

        // Lorsqu'on clique ou focus sur la barre de recherche
        binding.searchBarHome.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.layoutPresentation.visibility = View.GONE
                binding.recyclerViewSearchResults.visibility = View.VISIBLE
            } else if (binding.searchBarHome.text.isEmpty()) {
                // Restaure le layout de présentation si la barre est vide et perd le focus
                showPresentationLayout()
            }
        }

        // Gérer la suppression du texte via boutonDeleteSearch
        binding.boutonDeleteSearch.setOnClickListener {
            binding.searchBarHome.text.clear() // Supprime le texte
            binding.searchBarHome.clearFocus() // Enlève le focus
            showPresentationLayout()
        }

        // TextWatcher pour surveiller les changements dans la barre de recherche
        binding.searchBarHome.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                filteredList.clear()
                if (query.isNotEmpty()) {
                    filteredList.addAll(
                        boutiqueList.filter { boutique ->
                            boutique.articles.lowercase().contains(query)
                        }
                    )
                    binding.layoutPresentation.visibility = View.GONE
                    binding.recyclerViewSearchResults.visibility = View.VISIBLE
                } else {
                    // Si la recherche est vide, restaurer la présentation
                    showPresentationLayout()
                }
                adapter.notifyDataSetChanged()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Navigation vers l'activité de l'IA
        binding.sectionIA.setOnClickListener {
            val intent = Intent(requireContext(), IAActivity::class.java)
            startActivity(intent)
        }

        return root
    }

    private fun setupRecyclerView() {
        adapter = BoutiqueAdapter(filteredList) { selectedArticle ->
            // Compléter la barre de recherche avec l'article sélectionné
            binding.searchBarHome.setText(selectedArticle)
            binding.searchBarHome.setSelection(selectedArticle.length) // Met le curseur à la fin
        }
        binding.recyclerViewSearchResults.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewSearchResults.adapter = adapter
    }

    private fun showPresentationLayout() {
        binding.layoutPresentation.visibility = View.VISIBLE
        binding.recyclerViewSearchResults.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
