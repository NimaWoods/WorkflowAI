package org.nimawoods.workflowai

import com.google.gson.Gson
import com.google.gson.JsonObject
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

data class ChatMessage(val role: String, val content: String)

class AIClient {
    private val client = HttpClient.newBuilder().build()
    private val gson = Gson()

    fun sendMessage(messages: List<ChatMessage>, settings: WorkflowAISettings.State): String {
        return when (settings.provider) {
            "Ollama" -> sendOllamaRequest(messages, settings)
            "OpenAI" -> sendOpenAIRequest(messages, settings)
            else -> "Unknown provider"
        }
    }

    private fun sendOllamaRequest(messages: List<ChatMessage>, settings: WorkflowAISettings.State): String {
        val url = "${settings.ollamaUrl}/api/chat"
        val body = mapOf(
            "model" to settings.ollamaModel,
            "messages" to messages,
            "stream" to false
        )
        
        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
            .build()

        return try {
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            val jsonResponse = gson.fromJson(response.body(), JsonObject::class.java)
            jsonResponse.getAsJsonObject("message").get("content").asString
        } catch (e: Exception) {
            "Error connecting to Ollama: ${e.message}"
        }
    }

    private fun sendOpenAIRequest(messages: List<ChatMessage>, settings: WorkflowAISettings.State): String {
        val url = "https://api.openai.com/v1/chat/completions"
        val body = mapOf(
            "model" to settings.openAiModel,
            "messages" to messages
        )

        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer ${settings.openAiApiKey}")
            .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
            .build()

        return try {
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            val jsonResponse = gson.fromJson(response.body(), JsonObject::class.java)
            if (jsonResponse.has("error")) {
                return "OpenAI Error: ${jsonResponse.getAsJsonObject("error").get("message").asString}"
            }
            jsonResponse.getAsJsonArray("choices")
                .get(0).asJsonObject
                .getAsJsonObject("message")
                .get("content").asString
        } catch (e: Exception) {
            "Error connecting to OpenAI: ${e.message}"
        }
    }
}
