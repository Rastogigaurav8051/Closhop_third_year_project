package com.example.closhop.home

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.closhop.data.repository.ChatRepository
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

class ChatViewModel : ViewModel() {
    private val repository = ChatRepository()

    private val _messages = mutableStateListOf<ChatMessage>()
    val messages: List<ChatMessage> = _messages

    var isLoading by mutableStateOf(false)
        private set

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        _messages.add(ChatMessage(text, isUser = true))
        isLoading = true

        viewModelScope.launch {
            try {
                val response = repository.sendMessage(text)
                _messages.add(ChatMessage(response, isUser = false))
            } catch (e: Exception) {
                _messages.add(ChatMessage("Something went wrong", false))
            }

            isLoading = false
        }
    }
}
