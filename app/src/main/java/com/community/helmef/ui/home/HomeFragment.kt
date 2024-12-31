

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
