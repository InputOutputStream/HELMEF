package com.community.helmef

import com.community.helmef.OllamaApiService.streamGemini
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

fun main() {
    val apiKey = "AIzaSyDg2hkWKEinAhO0DmNJab3SMU-oSm3Twj8"

    val request = GeminiRequest(
        contents = listOf(
            GeminiRequest.Content(
                parts = listOf(
                    GeminiRequest.Content.Part(text = "Explain how AI works")
                )
            )
        )
    )

    CoroutineScope(Dispatchers.Main).launch {
        streamGemini(request, apiKey).collect { response ->
            if (response.error != null) {
                println("Erreur : ${response.error}")
            } else {
                println("Résultat : ${response.result}")
            }
        }
    }
}