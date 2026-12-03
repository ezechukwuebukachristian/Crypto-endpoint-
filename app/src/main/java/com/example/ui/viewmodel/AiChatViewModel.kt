package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ChatMessage
import com.example.data.ai.CryptoAiAdvisor
import com.example.data.ai.MessageSender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AiChatViewModel : ViewModel() {

    private val advisor = CryptoAiAdvisor()

    private val initialMessages = listOf(
        ChatMessage(
            sender = MessageSender.AI,
            text = "Hello! I am your Crypto Endpoint AI Assistant. I can assist you with real-time exchange rates (USDT, BTC, ETH, SOL), Mobile Money payouts (MTN, Telecel, AirtelTigo), escrow orders, and network fees. How can I help you today?"
        )
    )

    private val _messages = MutableStateFlow(initialMessages)
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isGenerating.value) return

        val userMsg = ChatMessage(sender = MessageSender.USER, text = trimmed)
        val aiMessageId = java.util.UUID.randomUUID().toString()
        val pendingAiMsg = ChatMessage(id = aiMessageId, sender = MessageSender.AI, text = "...")

        _messages.value = _messages.value + userMsg + pendingAiMsg
        _isGenerating.value = true

        viewModelScope.launch {
            val responseBuilder = StringBuilder()
            advisor.streamChatResponse(trimmed).collect { chunk ->
                responseBuilder.append(chunk)
                val currentList = _messages.value.toMutableList()
                val idx = currentList.indexOfFirst { it.id == aiMessageId }
                if (idx != -1) {
                    currentList[idx] = pendingAiMsg.copy(text = responseBuilder.toString())
                    _messages.value = currentList
                }
            }
            _isGenerating.value = false
        }
    }

    fun clearChat() {
        _messages.value = initialMessages
    }
}
