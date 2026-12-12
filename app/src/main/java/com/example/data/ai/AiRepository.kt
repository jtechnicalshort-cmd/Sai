package com.example.data.ai

import android.util.Log
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.preferences.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withTimeout
import kotlin.math.roundToInt

private const val TAG = "FirebaseAiRepository"

data class AiTutorResponse(
    val text: String,
    val isPlaceholder: Boolean = false
)

interface AiRepository {
    val isLiveAiConnected: Boolean
    fun streamTutorReply(
        prompt: String,
        classLevel: String,
        language: AppLanguage,
        history: List<ChatMessageEntity> = emptyList()
    ): Flow<String>
}

/**
 * Live AI Tutor powered by Firebase AI Logic (App Check attested).
 * Uses Dispatchers.IO, ultra-fast Gemini 3.5 Flash-Lite with minimal thinking,
 * concise step-by-step instructions, and streaming for near-instant answers.
 */
class FirebaseAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = true

    private val tutorSystemInstruction by lazy {
        content {
            text(
                """
                You are SAKSHAR AI, a fast, friendly school tutor for students (Class 1 to Graduation & Competitive Exams).
                Rules:
                1. Answer ONLY the exact question asked—get straight to the point with no filler.
                2. Use very simple words any student can understand immediately.
                3. Format concisely step-by-step:
                   Step 1: ...
                   Step 2: ...
                   Step 3: ...
                   Final Answer: ...
                4. Match Class Level (very short & easy for Class 1-5; textbook clear for 6-12; exam-focused for Graduation/UPSC/NEET/JEE).
                5. Language: If preferred language is Hindi or the question is in Hindi/Hinglish, reply in simple everyday Devanagari Hindi. Otherwise reply in simple English.
                6. Avoid messy markdown like ### or excessive asterisks.
                """.trimIndent()
            )
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            maxTokens = 700
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        buildModel(
            modelName = "gemini-3.8-flash",
            level = ThinkingLevel.LOW,
            maxTokens = 1024
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel, maxTokens: Int): GenerativeModel {
        return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.3f
                topP = 0.9f
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = tutorSystemInstruction
        )
    }

    override fun streamTutorReply(
        prompt: String,
        classLevel: String,
        language: AppLanguage,
        history: List<ChatMessageEntity>
    ): Flow<String> = flow {
        val sanitizedHistory = mutableListOf<ChatMessageEntity>()
        for (msg in history.filter { !it.isPlaceholder && it.text.isNotBlank() }.takeLast(8)) {
            if (sanitizedHistory.isEmpty() && !msg.isFromUser) continue
            if (sanitizedHistory.isNotEmpty() && sanitizedHistory.last().isFromUser == msg.isFromUser) {
                if (msg.isFromUser) {
                    sanitizedHistory[sanitizedHistory.lastIndex] = msg
                }
            } else {
                sanitizedHistory.add(msg)
            }
        }
        if (sanitizedHistory.lastOrNull()?.isFromUser == true) {
            sanitizedHistory.removeAt(sanitizedHistory.lastIndex)
        }

        val chatHistory: List<Content> = sanitizedHistory
            .takeLast(4)
            .map { msg ->
                content(role = if (msg.isFromUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val langInstruction = if (language == AppLanguage.HI || containsDevanagari(prompt)) {
            "Simple everyday Hindi (Devanagari), step-by-step"
        } else {
            "Simple clear English (or simple Hindi if question is Hinglish/Hindi), step-by-step"
        }

        val contextualPrompt = "Class Level: $classLevel | Language: $langInstruction\nQuestion: $prompt"

        val accumulated = StringBuilder()
        try {
            streamOrUnaryWithModel(primaryModel, chatHistory, contextualPrompt, accumulated) { partial ->
                emit(partial)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (accumulated.isEmpty() && !isAppCheckOrAuthError(e)) {
                Log.w(TAG, "Primary fast model failed; falling back to gemini-3.8-flash", e)
                streamOrUnaryWithModel(fallbackModel, chatHistory, contextualPrompt, accumulated) { partial ->
                    emit(partial)
                }
            } else {
                throw e
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun streamOrUnaryWithModel(
        generativeModel: GenerativeModel,
        chatHistory: List<Content>,
        contextualPrompt: String,
        accumulated: StringBuilder,
        onAccumulated: suspend (String) -> Unit
    ) {
        try {
            withTimeout(30_000L) {
                val responseFlow = if (chatHistory.isEmpty()) {
                    generativeModel.generateContentStream(contextualPrompt)
                } else {
                    generativeModel.startChat(history = chatHistory)
                        .sendMessageStream(contextualPrompt)
                }
                responseFlow.collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        onAccumulated(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("AI returned an empty response. Please try again.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI streaming timed out", e)
            throw IllegalStateException("Request timed out. Please check your internet and try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (streamError: Exception) {
            if (accumulated.isEmpty() && !isAuthOrQuotaOrModelError(streamError)) {
                Log.w(TAG, "Streaming failed, attempting unary generateContent fallback", streamError)
                try {
                    val unaryResponse = withTimeout(30_000L) {
                        if (chatHistory.isEmpty()) {
                            generativeModel.generateContent(contextualPrompt)
                        } else {
                            generativeModel.startChat(history = chatHistory)
                                .sendMessage(contextualPrompt)
                        }
                    }
                    val text = unaryResponse.text.orEmpty().trim()
                    if (text.isNotEmpty()) {
                        accumulated.append(text)
                        onAccumulated(text)
                        return
                    }
                } catch (unaryError: CancellationException) {
                    throw unaryError
                } catch (unaryError: Exception) {
                    Log.e(TAG, "Unary fallback also failed", unaryError)
                    throw unaryError
                }
            }
            Log.e(TAG, "Firebase AI generation failed", streamError)
            throw streamError
        }
    }

    private fun isModelUnavailableError(e: Exception): Boolean {
        val msg = listOfNotNull(e.message, e.cause?.message).joinToString(" ").lowercase()
        return msg.contains("404") ||
            msg.contains("not found") ||
            msg.contains("is not supported") ||
            msg.contains("unsupported model")
    }

    private fun isAppCheckOrAuthError(e: Exception): Boolean {
        val msg = listOfNotNull(e.message, e.cause?.message).joinToString(" ").lowercase()
        return msg.contains("403") ||
            msg.contains("401") ||
            msg.contains("app check") ||
            msg.contains("permission_denied") ||
            msg.contains("unauthenticated")
    }

    private fun isAuthOrQuotaOrModelError(e: Exception): Boolean {
        val msg = listOfNotNull(e.message, e.cause?.message).joinToString(" ").lowercase()
        return isAppCheckOrAuthError(e) ||
            msg.contains("429") ||
            msg.contains("quota") ||
            isModelUnavailableError(e)
    }

    private fun containsDevanagari(text: String): Boolean {
        return text.any { it in '\u0900'..'\u097F' }
    }
}

/**
 * Offline placeholder fallback (retained only for unit tests or when explicitly injected).
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override fun streamTutorReply(
        prompt: String,
        classLevel: String,
        language: AppLanguage,
        history: List<ChatMessageEntity>
    ): Flow<String> = flow {
        delay(200)
        val cleanPrompt = prompt.trim()
        val normalized = cleanPrompt.lowercase()
        val isHindi = language == AppLanguage.HI || cleanPrompt.any { it in '\u0900'..'\u097F' }
        val mathAnswer = trySolveSimpleMath(normalized, isHindi)
        if (mathAnswer != null) {
            emit(mathAnswer)
            return@flow
        }
        emit(
            if (isHindi) {
                "[सैंपल उत्तर]\nसवाल: $cleanPrompt\nStep 1: मुख्य विषय पहचानें।\nStep 2: आसान उदाहरण से समझें।"
            } else {
                "[Sample Answer]\nQuestion: $cleanPrompt\nStep 1: Identify the core concept.\nStep 2: Practice with a simple example."
            }
        )
    }

    private fun trySolveSimpleMath(q: String, isHindi: Boolean): String? {
        Regex("(-?\\d+(?:\\.\\d+)?)\\s*([+\\-*/×÷x])\\s*(-?\\d+(?:\\.\\d+)?)").find(q)?.let { m ->
            val a = m.groupValues[1].toDoubleOrNull() ?: return null
            val op = m.groupValues[2]
            val b = m.groupValues[3].toDoubleOrNull() ?: return null
            val ans = when (op) {
                "+" -> a + b
                "-" -> a - b
                "*", "×", "x" -> a * b
                "/", "÷" -> if (b != 0.0) a / b else return null
                else -> return null
            }
            val ansStr = ans.roundToInt().let { if (kotlin.math.abs(ans - it) < 1e-6) it.toString() else "%.2f".format(ans) }
            return if (isHindi) "Step 1: गणना करें\nStep 2: सही उत्तर = $ansStr" else "Step 1: Calculate\nStep 2: Answer = $ansStr"
        }
        return null
    }
}
