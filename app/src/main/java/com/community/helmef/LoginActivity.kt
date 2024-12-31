package com.community.helmef

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var googleSignInClient: GoogleSignInClient
    private val RC_SIGN_IN = 100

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
    private lateinit var layoutTitleConnect: LinearLayout
    private lateinit var toplayout: RelativeLayout
    private lateinit var croixRetour: ImageView
    private val bottomLayout: LinearLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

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
        layoutTitleConnect = findViewById(R.id.layout_title_connect)
        toplayout = findViewById(R.id.toplayout)
        croixRetour = findViewById(R.id.croixRetour)

        croixRetour.setOnClickListener {
            layoutTitleConnect.visibility = View.GONE
            toplayout.visibility = View.VISIBLE
            emailInputLayout.visibility = View.VISIBLE
            googleSignInButton.visibility = View.VISIBLE
            layoutVisibilityComposable.visibility = View.GONE
            passwordInputLayout.visibility = View.GONE
            connectButton.text = "Connexion"
        }

        setupCountryDropdown()
        setupGoogleSignIn()
        setupEmailLogin()
        FirebaseAuth.getInstance().useAppLanguage()
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        googleSignInButton.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            startActivityForResult(signInIntent, RC_SIGN_IN)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                firebaseAuthWithGoogle(account)
            } catch (e: ApiException) {
                showToast("Erreur lors de la connexion Google : ${e.localizedMessage}")
            }
        }
    }

    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount?) {
        val credential = GoogleAuthProvider.getCredential(account?.idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val currentUser = auth.currentUser
                val email = currentUser?.email ?: return@addOnCompleteListener

                handleGoogleUser(email, "google", account?.displayName ?: "Utilisateur")
            } else {
                showToast("Echec d'authentification Google")
            }
        }
    }

    private fun handleGoogleUser(email: String, method: String, displayName: String = "") {
        firestore.collection("users").document(email).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // L'utilisateur existe déjà dans Firestore, passe directement à l'activité principale
                    navigateToMainActivity()
                } else {
                    // L'utilisateur est nouveau, affiche les vues pour compléter son profil
                    layoutTitleConnect.visibility = View.VISIBLE
                    toplayout.visibility = View.GONE
                    emailInputLayout.visibility = View.VISIBLE
                    googleSignInButton.visibility = View.GONE // Désactiver Google Sign-In après succès
                    layoutVisibilityComposable.visibility = View.VISIBLE
                    countryDropdown.visibility = View.VISIBLE
                    emailInput.setText(email) // Pré-remplir l'email
                    emailInput.isEnabled = false // Rendre l'email non modifiable
                    ouVisibility.visibility = View.GONE
                    connectButton.text = "Continuer"


                    // Ajuster le LinearLayout du bas pour occuper tout l'écran
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                    )

                    bottomLayout?.layoutParams = params

                    connectButton.setOnClickListener {
                        val country = countryDropdown.text.toString().trim()
                        if (country.isEmpty()) {
                            showToast("Veuillez sélectionner votre pays")
                        } else {
                            handleFirestoreUser(email, method, displayName, country)
                        }
                    }
                }
            }
            .addOnFailureListener {
                showToast("Erreur lors de la vérification des données utilisateur")
            }
    }

    private fun setupEmailLogin() {
        connectButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            if (!isValidEmail(email)) {
                emailInputLayout.error = "Adresse email invalide"
                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE
            firestore.collection("users").document(email).get()
                .addOnSuccessListener { document ->
                    progressBar.visibility = View.GONE
                    if (document.exists()) {
                        handleExistingUser(email, document.getString("SignUpMethod") ?: "email")
                    } else {
                        handleNewUser(email)
                    }
                }
                .addOnFailureListener {
                    progressBar.visibility = View.GONE
                    showToast("Erreur lors de l'accès à la base de données")
                }
        }
    }

    private fun handleExistingUser(email: String, signUpMethod: String) {
        if (signUpMethod == "google") {
            showToast("Veuillez vous connecter via Google")
        } else {
            showPasswordInput()
            connectButton.setOnClickListener {
                val password = passwordInput.text.toString().trim()
                if (password.isNotEmpty()) {
                    loginUser(email, password)
                } else {
                    passwordInputLayout.error = "Veuillez entrer votre mot de passe"
                }
            }
        }
    }

    private fun handleNewUser(email: String) {
        layoutTitleConnect.visibility = View.VISIBLE
        toplayout.visibility = View.GONE
        emailInputLayout.visibility = View.VISIBLE
        googleSignInButton.visibility = View.VISIBLE
        layoutVisibilityComposable.visibility = View.VISIBLE
        passwordInputLayout.visibility = View.VISIBLE
        connectButton.text = "Continuer"

        connectButton.setOnClickListener {
            val password = passwordInput.text.toString().trim()
            val country = countryDropdown.text.toString().trim()

            if (password.isEmpty()) {
                passwordInputLayout.error = "Mot de passe requis"
                return@setOnClickListener
            }
            if (country.isEmpty()) {
                showToast("Pays requis")
                return@setOnClickListener
            }

            if (password.isNotEmpty() && country.isNotEmpty()) {
                registerUser(email, password, country)
            }
        }
    }

    private fun loginUser(email: String, password: String) {
        progressBar.visibility = View.VISIBLE
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                progressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    navigateToMainActivity()
                } else {
                    showToast("Identifiants incorrects")
                }
            }
    }

    private fun registerUser(email: String, password: String, country: String) {
        progressBar.visibility = View.VISIBLE
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                progressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    handleFirestoreUser(email, "email", country = country, passWord = password)
                } else {
                    val exception = task.exception
                    when (exception) {
                        is FirebaseAuthWeakPasswordException -> showToast("Mot de passe trop faible")
                        is FirebaseAuthInvalidCredentialsException -> showToast("Adresse email invalide")
                        is FirebaseAuthUserCollisionException -> showToast("Email déjà utilisé")
                        else -> showToast("Erreur : ${exception?.localizedMessage}")
                    }
                }
            }
    }


    private fun handleFirestoreUser(email: String, method: String, displayName: String = "", country: String = "", passWord: String = "") {
        val user = mapOf(
            "email" to email,
            "SignUpMethod" to method,
            "displayName" to displayName,
            "country" to country,
            "passWord" to passWord
        )

        firestore.collection("users").document(email).set(user, SetOptions.merge())
            .addOnSuccessListener {
                navigateToMainActivity()
            }
            .addOnFailureListener {
                showToast("Erreur lors de l'enregistrement des données utilisateur")
            }
    }

    private fun navigateToMainActivity() {
        setLoginState(true)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun setupCountryDropdown() {
        val adapter = ArrayAdapter.createFromResource(
            this, R.array.country_array, android.R.layout.simple_dropdown_item_1line
        )
        countryDropdown.setAdapter(adapter)
    }

    private fun showPasswordInput() {
        passwordInputLayout.visibility = View.VISIBLE
        forgotPasswordText.visibility = View.VISIBLE
        ouVisibility.visibility = View.GONE
    }

    private fun setLoginState(isLoggedIn: Boolean) {
        val sharedPreferences = getSharedPreferences("UserPreferences", MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putBoolean("isLoggedIn", isLoggedIn)
            apply()
        }
    }

    private fun isValidEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
