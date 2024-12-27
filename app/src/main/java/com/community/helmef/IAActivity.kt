package com.community.helmef

import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class IAActivity : AppCompatActivity() {

    private lateinit var mainLayout: RelativeLayout
    private lateinit var scrollViewText: ScrollView
    private lateinit var searchBar: EditText
    private lateinit var layoutText: LinearLayout
    private lateinit var appBar: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private lateinit var textView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

        // Initialisation des vues
        mainLayout = findViewById(R.id.main)
        scrollViewText = findViewById(R.id.scrollviewText)
        searchBar = findViewById(R.id.searchBar)
        layoutText = findViewById(R.id.layoutText)
        appBar = findViewById(R.id.idLayout1)
        bottomBar = findViewById(R.id.layout2)
        textView = findViewById(R.id.textView) // Correction ici
        val buttonBack = findViewById<ImageView>(R.id.buttonBack)

        // Bouton retour en arrière
        buttonBack.setOnClickListener {
            finish()
        }

        // Observer pour détecter les changements de taille de la fenêtre principale
        mainLayout.viewTreeObserver.addOnGlobalLayoutListener {
            adjustViewForKeyboard()
        }

        // Afficher automatiquement le clavier au démarrage
        searchBar.requestFocus()
        showKeyboard()

        // Supprimer le focus de l'EditText lorsqu'on clique en dehors
        mainLayout.setOnClickListener {
            hideKeyboard()
            searchBar.clearFocus()
        }
    }

    private fun adjustViewForKeyboard() {
        val rootView = mainLayout.rootView
        val heightDiff = rootView.height - mainLayout.height

        if (heightDiff > dpToPx(200)) {
            // Clavier visible : recentrer dynamiquement le texte entre AppBar et clavier
            val centerY = (appBar.height + (mainLayout.height - bottomBar.height - heightDiff)) / 2
            layoutText.y = centerY.toFloat()
        } else {
            // Clavier caché : texte centré par défaut
            val centerY = (appBar.height + (mainLayout.height - bottomBar.height)) / 2
            layoutText.y = centerY.toFloat()
        }
    }

    private fun showKeyboard() {
        val imm = ContextCompat.getSystemService(this, InputMethodManager::class.java)
        imm?.showSoftInput(searchBar, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun hideKeyboard() {
        val imm = ContextCompat.getSystemService(this, InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(mainLayout.windowToken, 0)
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    @Deprecated("This method has been deprecated in favor of using the\n      {@link OnBackPressedDispatcher} via {@link #getOnBackPressedDispatcher()}.\n      The OnBackPressedDispatcher controls how back button events are dispatched\n      to one or more {@link OnBackPressedCallback} objects.")
    override fun onBackPressed() {
        if (searchBar.isFocused) {
            searchBar.clearFocus()
            hideKeyboard()
        } else {
            super.onBackPressed()
        }
    }
}
