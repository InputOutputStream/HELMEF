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
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.community.helmef.Constants.RECEIVE_ID
import com.community.helmef.Constants.SEND_ID
import com.community.helmef.OllamaApiService.streamGemini
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.opencsv.CSVReader
import java.io.File
import java.io.FileReader


class IAActivity : AppCompatActivity() {

    private lateinit var mainLayout: RelativeLayout
    private lateinit var scrollViewText: ScrollView
    private lateinit var searchBar: EditText
    private lateinit var layoutText: LinearLayout
    private lateinit var appBar: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private lateinit var textView: TextView
    private lateinit var sendButton : LinearLayout
    private lateinit var buttonBack : ImageView
    private lateinit var adapter: MessagingAdapter
    private lateinit var rv_messages : RecyclerView
    private lateinit var titleTextView:TextView
    private var messagesList = mutableListOf<Message>()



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
        buttonBack = findViewById(R.id.buttonBack)
        sendButton = findViewById(R.id.boutonSend)
        rv_messages = findViewById(R.id.rv_messages)
        titleTextView = findViewById(R.id.titleTextView)
        // Bouton retour en arrière
        buttonBack.setOnClickListener {
            finish()

        }

        layoutText.visibility = View.VISIBLE
        rv_messages.visibility = View.GONE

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


        recyclerView()

        //Click events
        clickEvents()

    }


    private fun sendMessage() {
        val message = searchBar.text.toString()
        val timeStamp = Time.timeStamp()

        if (message.isNotEmpty()) {
            //Adds it to our local list
            messagesList.add(Message(message, SEND_ID, timeStamp))
            searchBar.setText("")

            adapter.insertMessage(Message(message, SEND_ID, timeStamp))
            rv_messages.scrollToPosition(adapter.itemCount - 1)
            val filePaths = listOf("articles.csv", "boutiques.csv", "boutiques_categories.csv", "categories.csv")
            sendPromptToGeminiWithCsv(message, filePaths)
        }
    }



    private fun clickEvents() {

        //Send a message
        sendButton.setOnClickListener {
            layoutText.visibility = View.GONE
            rv_messages.visibility = View.VISIBLE
            sendMessage()
        }

        //Scroll back to correct position when user clicks on text view
        searchBar.setOnClickListener {
            GlobalScope.launch {
                delay(100)

                withContext(Dispatchers.Main) {
                    rv_messages.scrollToPosition(adapter.itemCount - 1)

                }
            }
        }
    }


    override fun onStart() {
        super.onStart()
        layoutText.visibility = View.GONE
        //In case there are messages, scroll to bottom when re-opening app
        GlobalScope.launch {
            delay(100)
            withContext(Dispatchers.Main) {
                rv_messages.scrollToPosition(adapter.itemCount - 1)
            }
        }
    }


    private fun recyclerView() {
        adapter = MessagingAdapter()
        rv_messages.adapter = adapter
        rv_messages.layoutManager = LinearLayoutManager(applicationContext)

    }




    fun readCsvFiles(filePaths: List<String>): List<Map<String, String>> {
        val allData = mutableListOf<Map<String, String>>()

        filePaths.forEach { filePath ->
            val file = File(filePath)
            if (file.exists()) {
                val reader = CSVReader(FileReader(file))
                val headers = reader.readNext()  // Lire les en-têtes de colonnes
                var nextLine: Array<String>?
                while (reader.readNext().also { nextLine = it } != null) {
                    // Associez chaque valeur de ligne avec l'en-tête correspondant
                    val row = mutableMapOf<String, String>()
                    for (i in headers.indices) {
                        row[headers[i]] = nextLine!![i]
                    }
                    allData.add(row)
                }
                reader.close()
            }
        }

        return allData
    }



    private fun formatCsvData(csvData: List<Map<String, String>>): String {
        val sb = StringBuilder()
        csvData.forEach { row ->
            row.forEach { (key, value) ->
                sb.append("$key: $value, ")
            }
            sb.append("\n")
        }
        return sb.toString().trim()
    }


    /*private fun sendPromptToOllama(prompt: String) {
        val timeStamp = Time.timeStamp()
        lifecycleScope.launch {
            try {
                showLoading()

                val request = OllamaRequest(
                    //model = "llama3.2:1b",  // this is the real model but due to ram shortage
                    model  = "tinyllama",
                    prompt = prompt
                )

                OllamaApiService.callOllama(request).fold(
                    onSuccess = { responses ->
                        hideLoading()

                        // Combine all responses into a single coherent message
                        val fullResponse = responses
                            .mapNotNull { it.response }
                            .joinToString("")
                            .trim()

                        if (fullResponse.isNotBlank()) {
                            val message = Message(fullResponse, RECEIVE_ID, timeStamp)

                            // Add to local list and update adapter
                            messagesList.add(message)
                            adapter.insertMessage(message)

                            // Scroll to the latest message
                            rv_messages.scrollToPosition(adapter.itemCount - 1)
                        } else {
                            showError("Réponse vide reçue de l'IA")
                        }
                    },
                    onFailure = { error ->
                        hideLoading()
                        val errorMessage = when(error) {
                            is java.net.ConnectException ->
                                "Impossible de se connecter au serveur IA. Vérifiez votre connexion."
                            is java.net.SocketTimeoutException ->
                                "Le délai de connexion a expiré. Veuillez réessayer."
                            else -> "Erreur: ${error.localizedMessage ?: "Erreur inconnue"}"
                        }

                        showError(errorMessage)
                        Log.e("Ollama", "Erreur lors de la communication avec l'IA", error)

                        // Add error message to chat
                        val errorChatMessage = Message(errorMessage, RECEIVE_ID, timeStamp)
                        messagesList.add(errorChatMessage)
                        adapter.insertMessage(errorChatMessage)
                    }
                )
            } catch (e: Exception) {
                hideLoading()
                val errorMessage = "Erreur inattendue: ${e.localizedMessage ?: "Erreur inconnue"}"
                showError(errorMessage)
                Log.e("Ollama", "Erreur inattendue", e)

                // Add error message to chat
                val errorChatMessage = Message(errorMessage, RECEIVE_ID, timeStamp)
                messagesList.add(errorChatMessage)
                adapter.insertMessage(errorChatMessage)
            }
        }
    }*/

    private fun addErrorMessageToChat(errorMessage: String) {
        val timeStamp = Time.timeStamp()
        val errorChatMessage = Message(errorMessage, RECEIVE_ID, timeStamp)
        messagesList.add(errorChatMessage)
        adapter.insertMessage(errorChatMessage)
    }
    //ici la même foction mais pour Gemini

    private fun sendPromptToGeminiWithCsv(prompt: String, filePaths: List<String>) {
        val timeStamp = Time.timeStamp()
        lifecycleScope.launch {
            val csvData = readCsvFiles(filePaths)
            val formattedCsvData = formatCsvData(csvData)

            // Ajouter les données CSV au prompt
            val fullPrompt = "$prompt\n\nDonnées CSV :\n$formattedCsvData"
            try {
                showLoading()

                // Lire et formater les fichiers CSV
                //val csvData = readCsvFiles(filePaths)
                //val formattedCsvData = formatCsvData(csvData)

                // Ajouter les données CSV au prompt
                //val fullPrompt = "$prompt\n\nDonnées CSV :\n$formattedCsvData"

                // Créer la requête Gemini avec le prompt et les données CSV
                val request = GeminiRequest(
                    contents = listOf(
                        GeminiRequest.Content(
                            parts = listOf(
                                GeminiRequest.Content.Part(text = fullPrompt)
                            )
                        )
                    )
                )

                // Envoi de la requête à Gemini
                streamGemini(request, "AIzaSyDg2hkWKEinAhO0DmNJab3SMU-oSm3Twj8").collect { response ->
                    hideLoading()

                    val fullResponse = response.result?.trim()

                    if (!fullResponse.isNullOrBlank()) {
                        val message = Message(fullResponse, RECEIVE_ID, timeStamp)
                        messagesList.add(message)
                        adapter.insertMessage(message)
                        rv_messages.scrollToPosition(adapter.itemCount - 1)
                    } else if (response.error != null) {
                        val errorMessage = "Erreur $fullPrompt: ${response.error}"
                        showError(errorMessage)
                        addErrorMessageToChat(errorMessage)
                    }
                }

            } catch (e: Exception) {
                hideLoading()
                val errorMessage = "Erreur inattendue $fullPrompt: ${e.localizedMessage ?: "Erreur inconnue"}"
                showError(errorMessage)
                Log.e("Gemini", "Erreur inattendue", e)
                addErrorMessageToChat(errorMessage)
            }
        }
    }

    private suspend fun showLoading() {
        //Jorel genre nous une animation ici pour Afficher une ProgressBar ou autre indicateur tu chargement en cours
        //Fake response delay
        delay(1000)
    }

    private suspend fun hideLoading() {
        //Jorel genre nous une animation ici pour Cacher l'indicateur de chargement

        //Fake response delay
        delay(1000)

    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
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



