package io.dickless.sdk

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------------------------------------------------------------------------
// Content Moderation
// ---------------------------------------------------------------------------

@Serializable
data class ModerationCategory(val label: String, val confidence: Double, val flagged: Boolean)

@Serializable
data class ModerateResponse(val safe: Boolean, val categories: List<ModerationCategory>, val overallScore: Double)

// ---------------------------------------------------------------------------
// PII Redaction
// ---------------------------------------------------------------------------

@Serializable
data class RedactedEntity(val type: String, val original: String, val start: Int, val end: Int)

@Serializable
data class RedactResponse(val redacted: String, val entities: List<RedactedEntity>, val entityCount: Int)

// ---------------------------------------------------------------------------
// AI Chat Gateway
// ---------------------------------------------------------------------------

@Serializable
data class ChatMessage(val role: String, val content: String)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val provider: String? = null,
    val temperature: Double? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val stream: Boolean? = null,
    @SerialName("gateway_mode") val gatewayMode: String? = null,
)

@Serializable
data class ChatChoice(val message: ChatMessage, @SerialName("finish_reason") val finishReason: String? = null)

@Serializable
data class ChatUsage(
    @SerialName("prompt_tokens") val promptTokens: Int,
    @SerialName("completion_tokens") val completionTokens: Int,
    @SerialName("total_tokens") val totalTokens: Int,
)

@Serializable
data class ChatResponse(val id: String, val model: String, val provider: String, val choices: List<ChatChoice>, val usage: ChatUsage)

// ---------------------------------------------------------------------------
// Prompt Sanitization
// ---------------------------------------------------------------------------

@Serializable
data class ThreatSpan(val start: Int, val end: Int)

@Serializable
data class DetectedThreat(val type: String, val pattern: String, val confidence: Double, val span: ThreatSpan? = null)

@Serializable
data class SanitizeResponse(val clean: Boolean, val sanitized: String, val threatScore: Double, val threats: List<DetectedThreat>)

// ---------------------------------------------------------------------------
// URL Shortener
// ---------------------------------------------------------------------------

@Serializable
data class ShortenResponse(val code: String, val shortUrl: String, val targetUrl: String, val qrCode: String? = null)

@Serializable
data class ShortUrlStats(val code: String, val targetUrl: String, val clicks: Int, val createdAt: String)

// ---------------------------------------------------------------------------
// Roast Generator
// ---------------------------------------------------------------------------

@Serializable
data class RoastResponse(val roast: String, val type: String, val severity: String)

// ---------------------------------------------------------------------------
// Credits
// ---------------------------------------------------------------------------

@Serializable
data class CreditBalance(val balanceCents: Int, val lifetimePurchasedCents: Int, val lifetimeUsedCents: Int, val lastToppedUp: String? = null)

@Serializable
data class CreditTransaction(val id: String, val type: String, val amountCents: Int, val balanceAfterCents: Int, val description: String, val aiProvider: String? = null, val model: String? = null, val tokensUsed: Int? = null, val createdAt: String)

// ---------------------------------------------------------------------------
// Validation
// ---------------------------------------------------------------------------

@Serializable
data class ValidateResponse(val valid: Boolean, val type: String, val value: String, val errors: List<String> = emptyList())

// ---------------------------------------------------------------------------
// OCR
// ---------------------------------------------------------------------------

@Serializable
data class OcrResponse(val text: String, val confidence: Double, val language: String, val pageCount: Int)

// ---------------------------------------------------------------------------
// Translation
// ---------------------------------------------------------------------------

@Serializable
data class TranslateResponse(val translatedText: String, val detectedLanguage: String, val targetLanguage: String, val model: String)

// ---------------------------------------------------------------------------
// Screenshot
// ---------------------------------------------------------------------------

@Serializable
data class ScreenshotResponse(val image: String, val format: String, val width: Int, val height: Int, val url: String)

// ---------------------------------------------------------------------------
// Sentiment Analysis
// ---------------------------------------------------------------------------

@Serializable
data class SentimentResponse(val sentiment: String, val score: Double, val positive: Double, val negative: Double, val neutral: Double)

// ---------------------------------------------------------------------------
// Summarization
// ---------------------------------------------------------------------------

@Serializable
data class SummarizeResponse(val summary: String, val originalLength: Int, val summaryLength: Int, val format: String)

// ---------------------------------------------------------------------------
// Internal API Envelope
// ---------------------------------------------------------------------------

@Serializable
internal data class ApiResponse<T>(val success: Boolean, val data: T? = null, val error: ApiError? = null)

@Serializable
internal data class ApiError(val code: String, val message: String)
