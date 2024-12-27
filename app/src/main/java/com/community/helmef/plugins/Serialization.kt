package com.community.helmef.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

//@Serializable
fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(
            Json {
                // Permet la sérialisation des classes qui ne sont pas marquées comme @Serializable
                ignoreUnknownKeys = true
                // Permet une sérialisation plus flexible
                isLenient = true
                // Permet la sérialisation des objets polymorphiques
                prettyPrint = true
                // Encode les valeurs null
                encodeDefaults = true
                useArrayPolymorphism = true
            }
        )
    }
}