

package com.community.helmef.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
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
    val longitude: String,
    var distance: Float = 0f // Distance par rapport à la position actuelle de l'utilisateur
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
                    val nomCategorie = document.getString("nomCategorie") ?: ""
                    val listArticles = document.get("listArticles") as? List<Map<String, Any>> ?: emptyList()
                    val articleNames = listArticles.map { it["nomProduit"] as? String ?: "" }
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

                // Calculer les distances et trier la liste
                calculateDistancesAndSortWithUserLocation()
            }
            .addOnFailureListener { exception ->
                Log.e("HomeFragment", "Erreur lors de la récupération des boutiques", exception)
            }
    }

    private fun calculateDistancesAndSortWithUserLocation() {
        getUserLocation { userLocation ->
            boutiqueList.forEach { boutique ->
                val boutiqueLocation = Location("boutiqueLocation").apply {
                    latitude = boutique.latitude.toDoubleOrNull() ?: 0.0
                    longitude = boutique.longitude.toDoubleOrNull() ?: 0.0
                }
                boutique.distance = userLocation.distanceTo(boutiqueLocation) // Distance en mètres
            }

            // Trier la liste par distance croissante
            boutiqueList.sortBy { it.distance }
            filteredList.clear()
            filteredList.addAll(boutiqueList)
            adapter.notifyDataSetChanged()
        }
    }


    @SuppressLint("MissingPermission")
    private fun getUserLocation(onLocationReceived: (Location) -> Unit) {
        val locationManager = requireContext().getSystemService(LocationManager::class.java)
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Demander les permissions si elles ne sont pas accordées
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        val location = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

        if (location != null) {
            onLocationReceived(location)
        } else {
            // Gérer le cas où aucune localisation n'est disponible
            Log.e("HomeFragment", "Impossible d'obtenir la localisation actuelle")
        }
    }

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                calculateDistancesAndSortWithUserLocation()
            } else {
                Log.e("HomeFragment", "Permission de localisation refusée")
            }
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
