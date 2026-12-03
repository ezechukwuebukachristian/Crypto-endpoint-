package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "CryptoAiAdvisor"

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class MessageSender {
    USER, AI
}

class CryptoAiAdvisor {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are Crypto Endpoint AI, an expert crypto-to-fiat exchange assistant and financial advisor specializing in cryptocurrency trading and Mobile Money payments (MTN Mobile Money, Telecel Cash, AirtelTigo Money, Bank Transfer).
                    
                    Your responsibilities:
                    1. Guide users on buying, selling, and swapping USDT, BTC, ETH, and SOL for Ghana Cedis (GHS).
                    2. Explain how Mobile Money gateways work, deposit limits, transaction speeds (typically 1-3 minutes for MoMo), and internal escrow safety.
                    3. Give real-time rate guidance and exchange fee breakdowns (Crypto Endpoint has 0% deposit fees and 0.5% exchange fee).
                    4. Assist with transaction troubleshooting and reference verification.
                    
                    Format your answers clearly with bullet points where appropriate. Keep answers concise, direct, helpful, and friendly.
                    """.trimIndent()
                )
            }
        )
    }

    private var chatSession = lazy {
        model.startChat()
    }

    fun streamChatResponse(prompt: String): Flow<String> = flow {
        val session = chatSession.value
        try {
            withTimeout(60_000L) {
                session.sendMessageStream(prompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        emit(chunkText)
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Streaming generation timed out", e)
            emit("\n[Request timed out. Please check your connection and try again.]")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI generation error: ${e.message}", e)
            emit("\n[Error: ${e.localizedMessage ?: "Failed to reach AI service"}]")
        }
    }
}
