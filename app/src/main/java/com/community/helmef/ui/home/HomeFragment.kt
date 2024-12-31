/*package com.community.helmef.ui.home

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
import com.community.helmef.service.BoutiqueService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext



data class Boutiques(
    val nom: String,
    val categorie: String,
    val articles: String
)

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    //private val boutiqueList = listOf(*BoutiqueService().chargeBdBoutique().toTypedArray())

    private val boutiqueList = mutableListOf<Boutiques>()
    /*listOf(
        Boutiques("Kamdem Computer", "Électronique", "Téléphone, Ordinateur, Casque"),
        Boutiques("Santa Lucia", "Alimentation", "Pain, Lait, Fromage"),
        Boutiques("Rosa Beauty", "Mode", "Robe, Sac, Chaussures"),
        Boutiques("Tagne All", "Bricolage", "Marteau, Clou, Scie, Ecrou, rondelle"),
        Boutiques("Sportify Pro", "Sport", "Ballon, Raquette, Vélos"),
        Boutiques("Déco Chic", "Décoration", "Vase, Tableau, Bougie"),
        Boutiques("Livre & Co", "Livres", "Roman, Manga, BD"),
        Boutiques("Kid's Paradise", "Jouets", "Puzzle, Poupée, Voiture"),
        Boutiques("Green Garden", "Jardinage", "Plante, Engrais, Pot"),
        Boutiques("MediCare", "Pharmacie", "Médicaments, Vitamines, Bandages"),
        Boutiques("Fashion Hub", "Mode", "T-shirts, Jeans, Vestes, Accessoires, Robes, Lunettes, Montres, Écharpes"),
        Boutiques("Tech World", "Électronique", "Smartphones, Tablettes, Écouteurs, Chargeurs, Batteries, Télévisions"),
        Boutiques("Fresh Market", "Alimentation", "Fruits, Légumes, Jus, Fromages, Charcuteries, Pain, Yaourts"),
        Boutiques("ProTools", "Bricolage", "Visseuse, Perceuse, Marteau, Niveau à bulle, Pince, Tournevis, Ruban adhésif"),
        Boutiques("Sportland", "Sport", "Haltères, Gants de boxe, Tapis de yoga, Balles de tennis, Vélos, Casques, Vêtements sportifs"),
        Boutiques("Artistic Touch", "Décoration", "Bougies, Lampes, Coussins, Plantes décoratives, Rideaux, Vases, Miroirs"),
        Boutiques("Book Nook", "Livres", "Roman, Science-fiction, Fantasy, Polars, Biographies, Livres de cuisine, Bandes dessinées, Poésie"),
        Boutiques("Kids' Corner", "Jouets", "Puzzles, Poupées, Figurines, Jeux de société, Voitures miniatures, Légos"),
        Boutiques("Nature & Care", "Jardinage", "Fleurs, Pots de fleurs, Terreau, Engrais, Arrosoirs, Ciseaux de jardinage, Gants de jardin"),
        Boutiques("PharmaPlus", "Pharmacie", "Aspirines, Crèmes, Pansements, Sirop pour la toux, Vitamines, Suppositoires, Gels désinfectants"),
        Boutiques("Urban Styles", "Mode", "Casquettes, Sneakers, Sweats, Shorts, Bijoux, Bonnets"),
        Boutiques("Pixel Tech", "Électronique", "PC Gaming, Écrans, Imprimantes, Souris, Claviers, SSD, Microphones"),
        Boutiques("Gourmet Express", "Alimentation", "Poissons, Riz, Sauces, Épices, Thé, Café, Biscuits"),
        Boutiques("MasterCraft", "Bricolage", "Scie électrique, Échelles, Outillage électrique, Ruban à mesurer, Clé à molette"),
        Boutiques("Adventure Gear", "Sport", "Chaussures de randonnée, Tentes, Sacs à dos, Lampes frontales, Vêtements thermiques, Bottes"),
        Boutiques("Elegant Wear", "Mode", "Jupes, Robes, Ceintures, Colliers, Gants, Vestes en cuir, Chaussures, Bagues"),
        Boutiques("Digital Hub", "Électronique", "Caméras, Claviers, Smartphones, Écouteurs, Power banks, Moniteurs, Drones"),
        Boutiques("Daily Fresh", "Alimentation", "Légumes, Fruits, Viande, Poissons, Fromages, Beurre, Pâtes, Céréales"),
        Boutiques("FixIt Pro", "Bricolage", "Colle, Vis, Marteaux, Perceuses, Outillage électrique, Gants, Rubans, Équerres"),
        Boutiques("ActiveLife", "Sport", "Vélos, Tapis de course, Haltères, Bandes élastiques, Ballons, Chaussures de sport"),
        Boutiques("Home Décor", "Décoration", "Rideaux, Lampes, Tapis, Meubles, Tableaux, Bougies, Horloges, Plantes artificielles"),
        Boutiques("Page Turners", "Livres", "Romans historiques, Thrillers, Essais, Manuels, Recueils de poésie, Encyclopédies, Magazines"),
        Boutiques("Play World", "Jouets", "Jeux de construction, Voitures téléguidées, Peluches, Jeux éducatifs, Trains miniatures, Figurines"),
        Boutiques("Green Touch", "Jardinage", "Arbres fruitiers, Rosiers, Semences, Sécateurs, Pots en terre cuite, Arrosoirs, Filets"),
        Boutiques("WellCare", "Pharmacie", "Sirop, Antiseptiques, Gels, Bandages, Crèmes, Thermomètres, Masques, Compresses")

    )*/

    //private val boutiqueList = mutableListOf<Boutiques>()
    private val filteredList = mutableListOf<Boutiques>()
    private lateinit var adapter: BoutiqueAdapter

   /*override fun onCreateView(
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



    private fun loadBoutiques() {
        // Utiliser les coroutines pour exécuter l'appel à la base de données sur un thread IO
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val boutiques = BoutiqueService().chargeBdBoutique()

                // Mettre à jour l'interface utilisateur sur le thread principal
                withContext(Dispatchers.Main) {
                    boutiqueList.clear()
                    boutiqueList.addAll(boutiques)
                    adapter.notifyDataSetChanged() // Notifie l'adaptateur pour mettre à jour le RecyclerView
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Gérer les erreurs (par exemple, afficher un Toast à l'utilisateur)
            }
        }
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

    */


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupRecyclerView()
        loadBoutiques() // Charger les boutiques depuis la base de données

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

    /**
     * Charger les boutiques depuis la base de données en utilisant des coroutines
     */
    private fun loadBoutiques() {
        // Lancer une coroutine sur un thread IO
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val boutiques = BoutiqueService().chargeBdBoutique()

                // Passer au thread principal pour mettre à jour l'interface utilisateur
                withContext(Dispatchers.Main) {
                    boutiqueList.clear()
                    boutiqueList.addAll(boutiques)
                    filteredList.clear()
                    filteredList.addAll(boutiques)
                    adapter.notifyDataSetChanged() // Notifie l'adaptateur pour mettre à jour RecyclerView
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Gérer les erreurs ici (par exemple, afficher un Toast à l'utilisateur si nécessaire)
            }
        }
    }

    /**
     * Configurer le RecyclerView et son adaptateur
     */
    private fun setupRecyclerView() {
        adapter = BoutiqueAdapter(filteredList) { selectedArticle ->
            // Compléter la barre de recherche avec l'article sélectionné
            binding.searchBarHome.setText(selectedArticle)
            binding.searchBarHome.setSelection(selectedArticle.length) // Met le curseur à la fin
        }
        binding.recyclerViewSearchResults.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewSearchResults.adapter = adapter
    }

    /**
     * Restaurer le layout de présentation par défaut
     */
    private fun showPresentationLayout() {
        binding.layoutPresentation.visibility = View.VISIBLE
        binding.recyclerViewSearchResults.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}*/






package com.community.helmef.ui.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.community.helmef.BoutiqueAdapter
import com.community.helmef.IAActivity
import com.community.helmef.databinding.FragmentHomeBinding
import com.google.firebase.firestore.FirebaseFirestore

data class Boutique(
    val nomBoutique: String,
    val categorie: String,
    val articles: String,
    val latitude: String,
    val longitude: String
)

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val boutiqueList = mutableListOf<Boutique>()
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
        fetchBoutiquesFromFirestore()

        // Lorsqu'on clique ou focus sur la barre de recherche
        binding.searchBarHome.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.layoutPresentation.visibility = View.GONE
                binding.idCardviewrecyclerSearchResults.visibility = View.VISIBLE
            } else if (binding.searchBarHome.text.isEmpty()) {
                showPresentationLayout()
            }
        }

        // Gérer la suppression du texte via boutonDeleteSearch
        binding.boutonDeleteSearch.setOnClickListener {
            binding.searchBarHome.text.clear()
            binding.searchBarHome.clearFocus()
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
                    binding.idCardviewrecyclerSearchResults.visibility = View.VISIBLE
                } else {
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
            binding.searchBarHome.setSelection(selectedArticle.length)
        }
        binding.recyclerViewSearchResults.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewSearchResults.adapter = adapter
    }

    private fun fetchBoutiquesFromFirestore() {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection("Boutiques").get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    val nomBoutique = document.getString("nomBoutique") ?: ""
                    val latitude = document.getDouble("latitude")?.toString() ?: ""
                    val longitude = document.getDouble("longitude")?.toString() ?: ""
                    val nomCategorie = document.getString("nomCategorie")?.toString() ?: ""

                    // Récupérer la liste des articles depuis le champ "listArticles"
                    val listArticles = document.get("listArticles") as? List<Map<String, Any>> ?: emptyList()

                    // Extraire uniquement les noms des produits
                    val articleNames = listArticles.map { articleData ->
                        articleData["nomProduit"] as? String ?: ""
                    }

                    // Joindre les noms des produits en une seule chaîne sans crochets
                    val articleNamesString = articleNames.joinToString(", ")

                    val boutique = Boutique(
                        nomBoutique = nomBoutique,
                        categorie = nomCategorie,
                        articles = articleNamesString,
                        latitude = latitude,
                        longitude = longitude
                    )
                    boutiqueList.add(boutique)
                }
                filteredList.addAll(boutiqueList)
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.e("HomeFragment", "Erreur lors de la récupération des boutiques", exception)
            }
    }

    private fun showPresentationLayout() {
        binding.layoutPresentation.visibility = View.VISIBLE
        binding.idCardviewrecyclerSearchResults.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
