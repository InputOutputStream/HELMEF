package com.community.helmef

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.community.helmef.databinding.ActivitySplashBinding
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.opencsv.CSVReader
import java.io.BufferedReader
import java.io.FileReader
import java.io.InputStreamReader

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        FirebaseApp.initializeApp(this)

        // Hide action bar for splash screen
        supportActionBar?.hide()

        //Sauvegarde des elements dans la BD Firebase
        //saveCategoriesToFirestore()
        //saveBoutiquesToFirestore()
        //saveProduitsToFirestore()

        //Delay for 3 seconds before navigating to the next activity
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, 3000) // 3000ms delay
    }

    private fun navigateToNextScreen() {
        // Check user login state
        val sharedPreferences = getSharedPreferences("UserPreferences", MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)

        // Navigate to the appropriate activity
        val nextActivity = if (isLoggedIn) {
            MainActivity::class.java
        } else {
            LoginActivity::class.java
        }
        startActivity(Intent(this, nextActivity))
        finish()
    }

    private fun saveCategoriesToFirestore() {
        // Référence à Firestore
        val firestore = FirebaseFirestore.getInstance()

        try {
            // Ouvrir le fichier CSV dans le dossier res/raw
            val inputStream = resources.openRawResource(R.raw.categorie)
            val reader = BufferedReader(InputStreamReader(inputStream))

            // Lire les données du CSV
            val csvReader = CSVReader(reader)
            val rows = csvReader.readAll()

            // Parcourir chaque ligne à partir de la deuxième (ignorer les en-têtes)
            for (i in 1 until rows.size) {
                val row = rows[i]
                val idCategorie = row[0] // Colonne IdCategorie
                val nomCategorie = row[1] // Colonne NomCategorie

                // Créer une hashmap pour la sauvegarde
                val categorie = hashMapOf(
                    "idCategorie" to idCategorie.toInt(),
                    "nomCategorie" to nomCategorie
                )

                // Ajouter la catégorie dans Firestore
                firestore.collection("Categories")
                    .add(categorie)
                    .addOnSuccessListener { documentReference ->
                        Log.d("Firestore", "Catégorie ajoutée avec ID : ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w("Firestore", "Erreur lors de l'ajout de la catégorie", e)
                    }
            }

            // Fermer le CSVReader
            csvReader.close()

        } catch (e: Exception) {
            Log.e("SplashActivity", "Erreur lors de la lecture du fichier CSV", e)
        }
    }

    private fun saveBoutiquesToFirestore() {
        // Référence à Firestore
        val firestore = FirebaseFirestore.getInstance()

        try {
            // Ouvrir le fichier CSV dans le dossier res/raw
            val inputStream = resources.openRawResource(R.raw.boutique)
            val reader = BufferedReader(InputStreamReader(inputStream))

            // Lire les données du CSV
            val csvReader = CSVReader(reader)
            val rows = csvReader.readAll()

            // Parcourir chaque ligne à partir de la deuxième (ignorer les en-têtes)
            for (i in 1 until rows.size) {
                val row = rows[i]
                val idBoutique = row[0] // Colonne IdBoutique
                val nomBoutique = row[1] // Colonne NomBoutique
                val latitude = row[2] // Colonne Latitude
                val longitude = row[3] // Colonne Longitude

                // Créer une hashmap pour la sauvegarde
                val boutique = hashMapOf(
                    "idBoutique" to idBoutique.toInt(),
                    "nomBoutique" to nomBoutique,
                    "latitude" to latitude.toDouble(),
                    "longitude" to longitude.toDouble()
                )

                // Ajouter la boutique dans Firestore
                firestore.collection("Boutiques")
                    .add(boutique)
                    .addOnSuccessListener { documentReference ->
                        Log.d("Firestore", "Boutique ajoutée avec ID : ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w("Firestore", "Erreur lors de l'ajout de la boutique", e)
                    }
            }

            // Fermer le CSVReader
            csvReader.close()

        } catch (e: Exception) {
            Log.e("SplashActivity", "Erreur lors de la lecture du fichier CSV", e)
        }
    }

    private fun saveProduitsToFirestore() {
        // Référence à Firestore
        val firestore = FirebaseFirestore.getInstance()

        try {
            // Ouvrir le fichier CSV dans le dossier res/raw
            val inputStream = resources.openRawResource(R.raw.produit)
            val reader = BufferedReader(InputStreamReader(inputStream))

            // Lire les données du CSV
            val csvReader = CSVReader(reader)
            val rows = csvReader.readAll()

            // Parcourir chaque ligne à partir de la deuxième (ignorer les en-têtes)
            for (i in 1 until rows.size) {
                val row = rows[i]
                val idProduit = row[0] // Colonne IdProduit
                val nomProduit = row[1] // Colonne NomProduit
                val description = row[2] // Colonne Description
                val idCategorie = row[3] // Colonne IdCategorie

                // Créer une hashmap pour la sauvegarde
                val produit = hashMapOf(
                    "idProduit" to idProduit.toInt(),
                    "nomProduit" to nomProduit,
                    "description" to (if (description.isNotEmpty()) description else null),
                    "idCategorie" to idCategorie.toInt()
                )

                // Ajouter le produit dans Firestore
                firestore.collection("Produits")
                    .add(produit)
                    .addOnSuccessListener { documentReference ->
                        Log.d("Firestore", "Produit ajouté avec ID : ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w("Firestore", "Erreur lors de l'ajout du produit", e)
                    }
            }

            // Fermer le CSVReader
            csvReader.close()

        } catch (e: Exception) {
            Log.e("SplashActivity", "Erreur lors de la lecture du fichier CSV", e)
        }
    }

}
