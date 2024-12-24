package com.community.helmef.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.contentNegociation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json()
    }
}