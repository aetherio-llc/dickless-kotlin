package io.dickless.sdk

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Client for the [dickless.io](https://dickless.io) API platform.
 *
 * All public methods are `suspend` functions designed for use with Kotlin coroutines.
 * The client implements [AutoCloseable] so it can be used with `use {}` blocks.
 *
 * ```kotlin
 * DicklessClient("dk_...").use { client ->
 *     val result = client.moderateText("hello world")
 *     println(result.safe)
 * }
 * ```
 *
 * @param apiKey   Your dickless.io API key (e.g. `"dk_..."`).
 * @param baseUrl  Override the default API base URL (useful for testing).
 * @param defaultGatewayMode  Gateway mode applied to [chat] requests that do not specify one.
 */
class DicklessClient(
    private val apiKey: String,
    private val baseUrl: String = "https://dickless.io",
    private val defaultGatewayMode: String? = null,
) : AutoCloseable {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }

    private val http = HttpClient(CIO) {
        install(ContentNegotiation) { json(this@DicklessClient.json) }
    }

    // -- Internal helpers ----------------------------------------------------

    /**
     * Sends an HTTP request to the API and decodes the standard response envelope.
     * Returns the typed `data` payload or throws [DicklessException] when the API
     * signals an error.
     */
    private suspend inline fun <reified T> request(
        method: HttpMethod,
        path: String,
        body: Any? = null,
    ): T {
        val response: HttpResponse = http.request(baseUrl + path) {
            this.method = method
            header("Authorization", "Bearer $apiKey")
            if (body != null) {
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }

        val text = response.bodyAsText()
        val root = json.parseToJsonElement(text).jsonObject

        val success = root["success"]?.jsonPrimitive?.boolean ?: false
        if (!success) {
            val error = root["error"]?.jsonObject
            val code = error?.get("code")?.jsonPrimitive?.content ?: "UNKNOWN"
            val message = error?.get("message")?.jsonPrimitive?.content
                ?: "API error: ${response.status.value}"
            throw DicklessException(message, code)
        }

        val dataElement = root["data"]
            ?: throw DicklessException("Missing data in response", "INVALID_RESPONSE")

        return json.decodeFromJsonElement(kotlinx.serialization.serializer(), dataElement)
    }

    // -- Content Moderation --------------------------------------------------

    /**
     * Analyze text for toxicity, hate speech, violence, and other harmful content.
     */
    suspend fun moderateText(text: String): ModerateResponse =
        request(HttpMethod.Post, "/api/v1/moderate/text", mapOf("text" to text))

    /**
     * Analyze an image for NSFW content.
     *
     * @param image  Image URL or base64-encoded string.
     * @param format Optional format hint (e.g. `"png"`, `"jpeg"`, `"webp"`).
     */
    suspend fun moderateImage(image: String, format: String? = null): ModerateResponse {
        val body = buildMap {
            put("image", image)
            if (format != null) put("format", format)
        }
        return request(HttpMethod.Post, "/api/v1/moderate/image", body)
    }

    // -- PII Redaction -------------------------------------------------------

    /**
     * Strip personally identifiable information from text.
     *
     * @param text     The text to redact.
     * @param entities Optional list of entity types to redact (e.g. `["email", "phone"]`).
     *                 Pass `null` to use API defaults.
     */
    suspend fun redact(text: String, entities: List<String>? = null): RedactResponse {
        val body = buildMap {
            put("text", text)
            if (entities != null) put("entities", entities)
        }
        return request(HttpMethod.Post, "/api/v1/redact", body)
    }

    // -- AI Chat Gateway -----------------------------------------------------

    /**
     * Send a chat completion request through the unified AI gateway.
     *
     * If the request does not specify a [ChatRequest.gatewayMode] and this client was
     * created with a [defaultGatewayMode], that default is applied automatically.
     */
    suspend fun chat(chatRequest: ChatRequest): ChatResponse {
        val effective = if (chatRequest.gatewayMode == null && defaultGatewayMode != null) {
            chatRequest.copy(gatewayMode = defaultGatewayMode)
        } else {
            chatRequest
        }
        return request(HttpMethod.Post, "/api/v1/ai/chat", effective)
    }

    // -- Credits -------------------------------------------------------------

    /**
     * Get current credit balance for dedicated mode.
     */
    suspend fun getCreditBalance(): CreditBalance =
        request(HttpMethod.Get, "/api/v1/ai/manage/credits/balance")

    /**
     * Get credit transaction history.
     */
    suspend fun getCreditTransactions(): List<CreditTransaction> =
        request(HttpMethod.Get, "/api/v1/ai/manage/credits/transactions")

    // -- Prompt Sanitization -------------------------------------------------

    /**
     * Detect and neutralize prompt injection attacks.
     *
     * @param prompt The user-supplied prompt to check.
     * @param strict When `true` the API applies stricter detection rules.
     */
    suspend fun sanitize(prompt: String, strict: Boolean = false): SanitizeResponse =
        request(HttpMethod.Post, "/api/v1/sanitize", mapOf("prompt" to prompt, "strict" to strict))

    // -- URL Shortener -------------------------------------------------------

    /**
     * Create a short URL with QR code.
     *
     * @param url        The target URL to shorten.
     * @param customCode Optional custom short code (3-32 alphanumeric characters).
     */
    suspend fun shorten(url: String, customCode: String? = null): ShortenResponse {
        val body = buildMap {
            put("url", url)
            if (customCode != null) put("customCode", customCode)
        }
        return request(HttpMethod.Post, "/api/v1/shorten", body)
    }

    /**
     * Get click analytics for a short URL.
     *
     * @param code The short URL code.
     */
    suspend fun getShortUrlStats(code: String): ShortUrlStats =
        request(HttpMethod.Get, "/api/v1/shorten/$code/stats")

    // -- Roast Generator -----------------------------------------------------

    /**
     * Generate an AI roast for text content.
     *
     * @param text     The content to roast.
     * @param type     Roast type: `"resume"`, `"landing_page"`, `"code"`, `"linkedin"`, or `"general"`.
     * @param severity Roast severity: `"mild"`, `"medium"`, or `"brutal"`.
     */
    suspend fun roast(text: String, type: String = "general", severity: String = "brutal"): RoastResponse =
        request(
            HttpMethod.Post,
            "/api/v1/roast",
            mapOf("text" to text, "type" to type, "severity" to severity),
        )

    // -- Validation ----------------------------------------------------------

    /**
     * Validate a value against a given type.
     *
     * @param type  The validation type (e.g. `"email"`, `"url"`, `"phone"`).
     * @param value The value to validate.
     * @param deep  Optional deep validation flag.
     */
    suspend fun validate(type: String, value: String, deep: Boolean? = null): ValidateResponse {
        val body = buildMap {
            put("type", type)
            put("value", value)
            if (deep != null) put("deep", deep)
        }
        return request(HttpMethod.Post, "/api/v1/validate", body)
    }

    // -- OCR -----------------------------------------------------------------

    /**
     * Extract text from an image using OCR.
     *
     * @param image    Image URL or base64-encoded string.
     * @param format   Optional image format hint (e.g. `"png"`, `"jpeg"`).
     * @param language Optional language hint.
     */
    suspend fun ocr(image: String, format: String? = null, language: String? = null): OcrResponse {
        val body = buildMap {
            put("image", image)
            if (format != null) put("format", format)
            if (language != null) put("language", language)
        }
        return request(HttpMethod.Post, "/api/v1/ocr", body)
    }

    // -- Translation ---------------------------------------------------------

    /**
     * Translate text to a target language.
     *
     * @param text  The text to translate.
     * @param to    Target language code (e.g. `"es"`, `"fr"`, `"de"`).
     * @param from  Optional source language code; pass `null` for auto-detection.
     * @param model Optional translation model.
     */
    suspend fun translate(text: String, to: String, from: String? = null, model: String? = null): TranslateResponse {
        val body = buildMap {
            put("text", text)
            put("to", to)
            if (from != null) put("from", from)
            if (model != null) put("model", model)
        }
        return request(HttpMethod.Post, "/api/v1/translate", body)
    }

    // -- Screenshot ----------------------------------------------------------

    /**
     * Capture a screenshot of a web page.
     *
     * @param url      The URL to capture.
     * @param format   Optional image format (e.g. `"png"`, `"jpeg"`).
     * @param width    Optional viewport width.
     * @param height   Optional viewport height.
     * @param fullPage Optional full-page capture flag.
     * @param waitFor  Optional wait time in milliseconds.
     */
    suspend fun screenshot(
        url: String,
        format: String? = null,
        width: Int? = null,
        height: Int? = null,
        fullPage: Boolean? = null,
        waitFor: Int? = null,
    ): ScreenshotResponse {
        val body = buildMap {
            put("url", url)
            if (format != null) put("format", format)
            if (width != null) put("width", width)
            if (height != null) put("height", height)
            if (fullPage != null) put("fullPage", fullPage)
            if (waitFor != null) put("waitFor", waitFor)
        }
        return request(HttpMethod.Post, "/api/v1/screenshot", body)
    }

    // -- Sentiment Analysis --------------------------------------------------

    /**
     * Analyse text for sentiment.
     *
     * @param text        The text to analyse.
     * @param granularity Optional granularity (e.g. `"sentence"`, `"paragraph"`).
     */
    suspend fun sentiment(text: String, granularity: String? = null): SentimentResponse {
        val body = buildMap {
            put("text", text)
            if (granularity != null) put("granularity", granularity)
        }
        return request(HttpMethod.Post, "/api/v1/sentiment", body)
    }

    // -- Summarization -------------------------------------------------------

    /**
     * Summarize text or a web page.
     *
     * @param text      Optional text to summarize.
     * @param url       Optional URL to summarize.
     * @param maxLength Optional maximum summary length.
     * @param format    Optional output format.
     */
    suspend fun summarize(
        text: String? = null,
        url: String? = null,
        maxLength: Int? = null,
        format: String? = null,
    ): SummarizeResponse {
        val body = buildMap {
            if (text != null) put("text", text)
            if (url != null) put("url", url)
            if (maxLength != null) put("maxLength", maxLength)
            if (format != null) put("format", format)
        }
        return request(HttpMethod.Post, "/api/v1/summarize", body)
    }

    // -- Lifecycle -----------------------------------------------------------

    override fun close() {
        http.close()
    }
}
