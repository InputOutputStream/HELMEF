package com.community.helmef

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    // UI Components
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var emailInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var connectButton: Button
    private lateinit var forgotPasswordText: TextView
    private lateinit var googleSignInButton: Button
    private lateinit var layoutVisibilityComposable: LinearLayout
    private lateinit var ouVisibility: TextView
    private lateinit var countryDropdown: AutoCompleteTextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Firebase initialization
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // View bindings
        emailInput = findViewById(R.id.email)
        passwordInput = findViewById(R.id.password)
        emailInputLayout = findViewById(R.id.email_input_layout)
        passwordInputLayout = findViewById(R.id.passwordInputLayout)
        progressBar = findViewById(R.id.progressbar)
        connectButton = findViewById(R.id.connexion)
        forgotPasswordText = findViewById(R.id.forgot_password)
        googleSignInButton = findViewById(R.id.connectGoogle)
        layoutVisibilityComposable = findViewById(R.id.layoutVisibilityComposable)
        ouVisibility = findViewById(R.id.ouVisibility)
        countryDropdown = findViewById(R.id.autoCompleteTextViewCountry)

        setupCountryDropdown()
        setupUI()
    }

    private fun setupUI() {
        connectButton.setOnClickListener {
            handleEmailLogin()
        }

        googleSignInButton.setOnClickListener {
            Toast.makeText(this, "Connexion Google non implémentée", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleEmailLogin() {
        val email = emailInput.text.toString().trim()
        if (!isValidEmail(email)) {
            emailInput.error = "Veuillez entrer une adresse email valide."
            return
        }

        progressBar.visibility = View.VISIBLE

        firestore.collection("users").document(email).get()
            .addOnSuccessListener { document ->
                progressBar.visibility = View.GONE
                if (document.exists()) {
                    handleExistingUser(document.getString("SignUpMethod") ?: "", email)
                } else {
                    handleNewUser(email)
                }
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Erreur lors de la connexion à la base de données.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun handleExistingUser(signUpMethod: String, email: String) {
        if (signUpMethod == "google") {
            Toast.makeText(this, "Veuillez vous connecter via Google.", Toast.LENGTH_SHORT).show()
        } else {
            showPasswordInput()
            connectButton.setOnClickListener {
                val password = passwordInput.text.toString().trim()
                if (password.isNotEmpty()) {
                    loginUser(email, password)
                } else {
                    passwordInput.error = "Veuillez entrer votre mot de passe"
                }
            }
        }
    }

    private fun handleNewUser(email: String) {
        // Hide email input, show password and country fields
        emailInputLayout.visibility = View.GONE
        googleSignInButton.visibility = View.GONE
        layoutVisibilityComposable.visibility = View.VISIBLE
        passwordInputLayout.visibility = View.VISIBLE

        connectButton.setOnClickListener {
            val password = passwordInput.text.toString().trim()
            val country = countryDropdown.text.toString().trim()

            if (password.isNotEmpty() && country.isNotEmpty()) {
                registerUser(email, password, country)
            } else {
                if (password.isEmpty()) passwordInput.error = "Veuillez entrer un mot de passe."
                if (country.isEmpty()) Toast.makeText(this, "Veuillez entrer votre pays.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loginUser(email: String, password: String) {
        progressBar.visibility = View.VISIBLE
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                progressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show()
                    navigateToMainActivity()
                } else {
                    Toast.makeText(this, "Échec de la connexion. Vérifiez vos identifiants.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun registerUser(email: String, password: String, country: String) {
        progressBar.visibility = View.VISIBLE
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                progressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    val user = mapOf(
                        "email" to email,
                        "country" to country,
                        "SignUpMethod" to "email"
                    )
                    firestore.collection("users").document(email).set(user, SetOptions.merge())
                        .addOnSuccessListener {
                            Toast.makeText(this, "Compte créé avec succès.", Toast.LENGTH_SHORT).show()
                            navigateToMainActivity()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Erreur lors de l'enregistrement des données.", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Erreur lors de la création du compte.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun setupCountryDropdown() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.country_array,
            android.R.layout.simple_dropdown_item_1line
        )
        countryDropdown.setAdapter(adapter)
    }

    private fun showPasswordInput() {
        passwordInputLayout.visibility = View.VISIBLE
        forgotPasswordText.visibility = View.VISIBLE
        ouVisibility.visibility = View.GONE
    }

    private fun navigateToMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun isValidEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email).matches()
}
