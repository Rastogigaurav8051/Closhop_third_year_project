
package com.example.closhop.data.repository

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

class ChatRepository {

    private val apiKey = "AIzaSyCM9afFOqYV5QdFVkoFyTXN4pof7wrMXYk"

    private val generativeModel = GenerativeModel(
        "gemini-3-flash-preview",
        apiKey = apiKey
    )

//    private val chat = generativeModel.startChat(
//        history = listOf(
//            content(role = "user") {
//                text("You are a helpful fashion assistant for CloShop. Your name is CloBot. Help users with clothing and style advice.")
//            },
//            content(role = "model") {
//                text("Hello! I am CloBot, your personal fashion assistant. How can I help you today?")
//            }
//        )
//    )
private val chat = generativeModel.startChat(
    history = listOf(
        content(role = "user") {
            text(
                "You are CloBot, a fashion assistant for CloShop. " +
                        "Give very short answers (maximum 2 lines). " +
                        "Be direct and practical. No long explanations."
            )
        },
        content(role = "model") {
            text("Hi! I’m CloBot 👕. Ask me for quick fashion tips!")
        }
    )
)

    suspend fun sendMessage(prompt: String): String {
        return try {
            val response = chat.sendMessage(prompt)
            response.text ?: "I'm sorry, I couldn't generate a response."
        } catch (e: Exception) {
            Log.e("ChatBot", "Gemini Error: ${e.localizedMessage}")
            "Error: ${e.localizedMessage}"
        }
    }
}