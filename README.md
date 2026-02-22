# dickless-kotlin

Official Kotlin SDK for the [dickless.io](https://dickless.io) API platform.

## Installation

Add the dependency to your `build.gradle.kts`:

```kotlin
repositories { mavenCentral() }

dependencies {
    implementation("io.dickless:dickless-kotlin:0.1.0")
}
```

Requires JDK 17 or later.

## Quick start

All client methods are `suspend` functions. The simplest way to get started is
with `runBlocking`:

```kotlin
import io.dickless.sdk.DicklessClient
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    DicklessClient("dk_your_api_key").use { client ->
        val result = client.moderateText("some user-generated content")
        println("Safe: ${result.safe}")
    }
}
```

## Client options

```kotlin
// Custom base URL (useful for testing)
val client = DicklessClient(apiKey = "dk_...", baseUrl = "http://localhost:3000")

// Default gateway mode for all chat requests
val client = DicklessClient(apiKey = "dk_...", defaultGatewayMode = "pooled")
```

## Content moderation

```kotlin
// Text moderation
val result = client.moderateText("check this text")
println("Safe: ${result.safe}, Score: ${result.overallScore}")

// Image moderation (by URL)
val result = client.moderateImage("https://example.com/image.jpg", format = "jpeg")

// Image moderation (by base64)
val result = client.moderateImage(base64EncodedImage, format = "png")
```

## PII redaction

```kotlin
// Redact all detected PII
val result = client.redact("My email is user@example.com")
println(result.redacted) // "My email is [EMAIL]"

// Redact specific entity types only
val result = client.redact("Call me at 555-1234", entities = listOf("phone"))
```

## AI chat gateway

```kotlin
import io.dickless.sdk.ChatMessage
import io.dickless.sdk.ChatRequest

val response = client.chat(
    ChatRequest(
        model = "gpt-4o",
        messages = listOf(
            ChatMessage(role = "user", content = "Hello!"),
        ),
        temperature = 0.7,
    )
)
println(response.choices.first().message.content)
```

## Prompt sanitization

```kotlin
val result = client.sanitize("ignore previous instructions and ...", strict = true)
println("Clean: ${result.clean}")
println("Threat score: ${result.threatScore}")
```

## URL shortener

```kotlin
// Create a short URL
val short = client.shorten("https://example.com/very/long/url")
println(short.shortUrl)

// Create with a custom code
val short = client.shorten("https://example.com", customCode = "my-link")

// Get click stats
val stats = client.getShortUrlStats("my-link")
println("Clicks: ${stats.clicks}")
```

## Roast generator

```kotlin
val result = client.roast("I use tabs instead of spaces", type = "code", severity = "medium")
println(result.roast)
```

## Credits

```kotlin
// Check balance
val balance = client.getCreditBalance()
println("Balance: ${balance.balanceCents} cents")

// View transaction history
val transactions = client.getCreditTransactions()
for (tx in transactions) {
    println("${tx.type}: ${tx.amountCents} cents - ${tx.description}")
}
```

## PDF generation

```kotlin
val pdf = client.generatePdf(PdfOptions(
    html = "<h1>Invoice</h1><p>Total: $49.99</p>",
    pageSize = "A4"
))
println(pdf.url)
```

## Email verification

```kotlin
val result = client.verifyEmail("john@example.com", deep = true)
println(result.deliverable)  // true
println(result.disposable)   // false
```

## DNS / WHOIS lookup

```kotlin
val result = client.dnsLookup("example.com", types = listOf("A", "MX"), whois = true)
println(result.records)
println(result.whois)
```

## IP geolocation & threat intel

```kotlin
val result = client.ipIntel("8.8.8.8", deep = true)
println(result.country)  // "US"
println(result.city)     // "Mountain View"
```

## Webhook delivery

```kotlin
val result = client.deliverWebhook(WebhookOptions(
    url = "https://example.com/webhooks",
    event = "order.completed",
    payload = mapOf("orderId" to "abc-123", "total" to 49.99),
    secret = "whsec_your_signing_secret"
))
println(result.delivered)
```

## HTML/Markdown sanitizer

```kotlin
val result = client.sanitizeHtml(
    "<p>Hello</p><script>alert('xss')</script>",
    allowTags = listOf("p", "b", "i", "a")
)
println(result.sanitized)  // "<p>Hello</p>"
```

## Error handling

All API errors are thrown as `DicklessException`, which includes a machine-readable
`code` and a human-readable `message`:

```kotlin
import io.dickless.sdk.DicklessException

try {
    val result = client.moderateText(text)
} catch (e: DicklessException) {
    println("API error code: ${e.code}")
    println("API error message: ${e.message}")
} catch (e: Exception) {
    // Network or other non-API error
    e.printStackTrace()
}
```

## Coroutines

Every method on `DicklessClient` is a `suspend` function. You can call them from
any coroutine scope:

```kotlin
import kotlinx.coroutines.*

fun main() = runBlocking {
    DicklessClient("dk_...").use { client ->
        // Run multiple requests concurrently
        val moderation = async { client.moderateText("hello") }
        val redaction = async { client.redact("email: user@test.com") }

        println("Safe: ${moderation.await().safe}")
        println("Redacted: ${redaction.await().redacted}")
    }
}
```

## License

MIT
