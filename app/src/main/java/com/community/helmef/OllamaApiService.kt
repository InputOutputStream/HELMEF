package com.community.helmef

/**
 * Here is the client, normally it should send requests to the ollama
 * server un background turning to obtain a response for that is generated text
 * */

import com.google.ai.client.generativeai.type.UsageMetadata
import com.google.ai.client.generativeai.type.content
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.cancel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json

import com.opencsv.CSVReader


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


    suspend fun callOllama(request: OllamaRequest): Result<List<OllamaResponse>> = runCatching {
        val responseChannel = client.post("http://37.60.244.227:11434/api/generate") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body<ByteReadChannel>()

        val responses = mutableListOf<OllamaResponse>()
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
                                val response = Json.decodeFromString<OllamaResponse>(line)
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
                    val response = Json.decodeFromString<OllamaResponse>(remaining)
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
    fun streamOllama(request: OllamaRequest): Flow<OllamaResponse> = flow {
        val responseChannel = client.post("http://37.60.244.227:11434/api/generate") {
            contentType(ContentType.Application.Json)
            setBody(request)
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
                                val response = Json.decodeFromString<OllamaResponse>(line)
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


    /*  suspend fun callGemini(request: GeminiRequest, apiKey: String): GeminiResponse {
        // Initialisation du client Ktor
        val client = HttpClient(CIO) {
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000 // Timeout de 30 secondes
            }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; prettyPrint = true })
            }
        }

        val url =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"

        return try {
            // Effectuer la requête HTTP POST
            val response: GeminiResponse = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()

            // Fermer le client après utilisation
            client.close()
            response
        } catch (e: Exception) {
            // Gestion des erreurs
            client.close()
            GeminiResponse(error = "Error: ${e.message}")
        }
    }*/


    fun streamGemini(request: GeminiRequest, apiKey: String): Flow<GeminiResult> = flow {
        val client = HttpClient(CIO) {
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
            }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; prettyPrint = true })
            }
        }

        val responseChannel =
            client.post("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body<ByteReadChannel>()

        val buffer = ByteArray(1024)
        val fullResponse = StringBuilder()

        try {
            while (!responseChannel.isClosedForRead) {
                val bytesRead = responseChannel.readAvailable(buffer, 0, buffer.size)
                if (bytesRead == -1) break

                val chunk = buffer.decodeToString(endIndex = bytesRead)
                fullResponse.append(chunk)


            }
            val response = Json.decodeFromString<GeminiResponse>(fullResponse.toString())

            emit(GeminiResult.success(response))
        } catch (e: Exception) {
            while (!responseChannel.isClosedForRead) {
                val bytesRead = responseChannel.readAvailable(buffer, 0, buffer.size)
                if (bytesRead == -1) break

                val chunk = buffer.decodeToString(endIndex = bytesRead)
                fullResponse.append(chunk)

            }
            val response = Json.decodeFromString<GeminiError>(fullResponse.toString())
            emit(GeminiResult.Error(response))
            //emit(GeminiResponse(error = response.error))/*candidates.content.parts.forEach { part ->
                //emit(GeminiResponse(candidates = response.candidates, modelVersion = response.modelVersion, usageMetadata = response.usageMetadata))*/
        }
        catch(innerException : Exception) {
            emit(GeminiResult.two(error = "Erreur lors du décodage"))
        }
        finally {
            responseChannel.cancel()
            client.close()
        }
    }
}


// Updated data classes to handle streaming responses
@Serializable
data class OllamaRequest(
    val model: String,
    val prompt: String,
    val stream: Boolean = true, // Set to true for streaming
    val options: OllamaOptions? = null
)

@Serializable
data class OllamaResponse(
    val model: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    val response: String? = null,
    val done: Boolean = false
) {
    override fun toString(): String {
        return response ?: ""
    }
}

@Serializable
data class OllamaOptions(
    val temperature: Float? = null,
    val top_p: Float? = null,
    val top_k: Int? = null,
    val num_predict: Int? = null
)



//voici Gemini gata ici

@Serializable
data class GeminiRequest(
    val contents: List<Content>
) {
    @Serializable
    data class Content(
        val parts: List<Part>
    ) {
        @Serializable
        data class Part(
            val text: String
        )
    }
}

@Serializable
data class candidates(
    val finishReason : String,
    val avgLogprobs : Double,
    val content : Content
) {
    @Serializable
    data class Content(
        val parts : List<Part>,
        val role : String
    ){
        @Serializable
        data class Part(
            val text : String
        )
    }
}


@Serializable
data class GeminiResponse(
    val candidates : List<candidates>,
    val modelVersion : String,
    val usageMetadata : usageMetadatas,
){
    @Serializable
    data class usageMetadatas(
        val promptTokenCount: Int,
        val candidatesTokenCount: Int,
        val totalTokenCount : Int
    )
}




@Serializable
data class GeminiError(
    val error : Error
){
    @Serializable
    data class Error(
        val code : Int,
        val message : String,
        val status : String,
        val details : List<Details>
    ) {
        @Serializable
        data class Details(
            val details1 : Details1,
            val details2 : Details2
        ){
            @Serializable
            data class Details2(
                val type : String,
                val locale : String,
                val message : String,
            )

        }
    }
}
@Serializable
data class  Details1(
    val type: String,
    val reason : String,
    val domain : String,
    val Metadata : metadatas
){
    @Serializable
    data class metadatas(
        val service : String
    )
}


sealed class GeminiResult{
    data class success(val response : GeminiResponse):GeminiResult()
    data class Error(val error : GeminiError) : GeminiResult()
    data class two(val error : String): GeminiResult()
}





// val lines = fullResponse.toString().split("\n")
/*if (lines.size > 1) {
    lines.dropLast(1).forEach { line ->
        if (line.isNotBlank()) {
            try {
                val response = Json.decodeFromString<GeminiResponse>(line)
                emit(response)
            } catch (e: Exception) {
                println("Error parsing line: $line")
            }
        }
    }
    stringBuilder.clear()
    stringBuilder.append(lines.last())
}*/




// val lines = fullResponse.toString().split("\n")
/*if (lines.size > 1) {
    lines.dropLast(1).forEach { line ->
        if (line.isNotBlank()) {
            try {
                val response = Json.decodeFromString<GeminiResponse>(line)
                emit(response)
            } catch (e: Exception) {
                println("Error parsing line: $line")
            }
        }
    }
    stringBuilder.clear()
    stringBuilder.append(lines.last())
}*/