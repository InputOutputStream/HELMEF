package com.community.helmef

/**
 * Here is the client, normally it should send requests to the ollama
 * server un background turning to obtain a response for that is generated text
 * */

import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.cancel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json


object OllamaApiService {
    private val client = HttpClient(CIO) {
        install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
            json(kotlinx.serialization.json.Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true // Adds more lenient JSON parsing
            })
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 100000
            connectTimeoutMillis = 50000
            socketTimeoutMillis = 100000 // Added socket timeout

        }
    }

    suspend fun callEdenAi(request: EdenAiRequest): Result<List<EdenAiResponse>> = runCatching {
        val responseChannel =
            client.post("https://api.edenai.run/v2/aiproducts/askyoda/v2/cad60164-5829-47f1-b525-24fcc63d35ba/ask_llm") {
                contentType(ContentType.Application.Json)
                header(
                    "Authorization",
                    "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyX2lkIjoiMTMzOGFiMjMtNDQwOC00YTc4LWEyNWMtOGVjYjFkMzdhM2IxIiwidHlwZSI6ImFwaV90b2tlbiJ9.BNF3ijoCpc2LgvuhDj4LIprCnGwPxiRLxtuegSjpQro"
                )
                setBody(request)
            }.body<ByteReadChannel>()


        val responses = mutableListOf<EdenAiResponse>()
        val buffer = ByteArray(1024)
        val stringBuilder = StringBuilder()

        try {
            while (!responseChannel.isClosedForRead) {
                val bytesRead = responseChannel.readAvailable(buffer, 0, buffer.size)
                if (bytesRead == -1) break

                val chunk = buffer.decodeToString(endIndex = bytesRead)
                stringBuilder.append(chunk)

                // Process complete lines
                val lines = stringBuilder.toString().split("\n")
                if (lines.size > 1) {
                    // Process all complete lines except the last one
                    lines.dropLast(1).forEach { line ->
                        if (line.isNotBlank()) {
                            try {
                                val response = Json.decodeFromString<EdenAiResponse>(line)
                                responses.add(response)
                                println("Processed response: $response")
                            } catch (e: Exception) {
                                println("Error parsing line: $line")
                                e.printStackTrace()
                            }
                        }
                    }
                    // Keep the last line in the StringBuilder
                    stringBuilder.clear()
                    stringBuilder.append(lines.last())
                }
            }

            // Process any remaining data
            val remaining = stringBuilder.toString()
            if (remaining.isNotBlank()) {
                try {
                    val response = Json.decodeFromString<EdenAiResponse>(remaining)
                    responses.add(response)
                } catch (e: Exception) {
                    println("Error parsing remaining data: $remaining")
                    e.printStackTrace()
                }
            }
        } finally {
            responseChannel.cancel()
        }

        responses
    }


    // Alternative streaming approach using Flow
    fun streamEdenAi(request: EdenAiRequest): Flow<EdenAiResponse> = flow {
        val responseChannel =
            client.post("https://api.edenai.run/v2/aiproducts/askyoda/v2/cad60164-5829-47f1-b525-24fcc63d35ba/ask_llm") {
                contentType(ContentType.Application.Json)
                setBody(request)
                headers {
                    append("Authorization", "\"Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyX2lkIjoiMTMzOGFiMjMtNDQwOC00YTc4LWEyNWMtOGVjYjFkMzdhM2IxIiwidHlwZSI6ImFwaV90b2tlbiJ9.BNF3ijoCpc2LgvuhDj4LIprCnGwPxiRLxtuegSjpQro") // Replace with your API key
                }
            }.body<ByteReadChannel>()

        val buffer = ByteArray(1024)
        val stringBuilder = StringBuilder()

        try {
            while (!responseChannel.isClosedForRead) {
                val bytesRead = responseChannel.readAvailable(buffer, 0, buffer.size)
                if (bytesRead == -1) break

                val chunk = buffer.decodeToString(endIndex = bytesRead)
                stringBuilder.append(chunk)

                val lines = stringBuilder.toString().split("\n")
                if (lines.size > 1) {
                    lines.dropLast(1).forEach { line ->
                        if (line.isNotBlank()) {
                            try {
                                val response = Json.decodeFromString<EdenAiResponse>(line)
                                emit(response)
                            } catch (e: Exception) {
                                println("Error parsing line: $line")
                            }
                        }
                    }
                    stringBuilder.clear()
                    stringBuilder.append(lines.last())
                }
            }
        } finally {
            responseChannel.cancel()
        }
    }
}

// Updated data classes to handle streaming responses
@Serializable
data class EdenAiRequest(
    val query: String,
    val llm_provider: String,
    val llm_model: String,
    val k: Int,
    val filter_documents: Map<String, String>? = null,
    val max_tokens: Int? = null,
    val temperature: Float? = null
)

@Serializable
data class EdenAiResponse(
    val success: Boolean,
    val response: String? = null,
    val error: String? = null
)
