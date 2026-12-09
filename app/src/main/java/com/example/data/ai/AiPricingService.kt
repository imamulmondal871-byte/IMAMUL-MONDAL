package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.MarketCurrency
import com.example.data.model.PhoneListing
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiPriceSuggestion(
    val providerName: String,
    val suggestedPrice: Long,
    val currencyCode: String,
    val note: String
)

class AiPricingService {
    private val priceSchema = Schema.obj(
        properties = mapOf(
            "suggestedPrice" to Schema.integer(description = "Recommended fair resale price as whole integer in the listing's currency (BDT or INR)"),
            "summaryBn" to Schema.string(description = "Concise 1-2 sentence valuation reasoning in natural Bengali explaining salvage/market value"),
            "summaryEn" to Schema.string(description = "Concise 1-2 sentence valuation reasoning in English explaining salvage/market value")
        )
    )

    private fun geminiConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = priceSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryGeminiModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = geminiConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackGeminiModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = geminiConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val openAiClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runGeminiWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryGeminiModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Gemini primary timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Gemini primary transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackGeminiModel) }
    }

    suspend fun suggestPriceWithGemini(
        listing: PhoneListing,
        language: AppLanguage,
        inspectionNotes: String?
    ): Result<AiPriceSuggestion> {
        return try {
            val promptText = buildValuationPrompt(listing, inspectionNotes)
            val jsonText = runGeminiWithFallback { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(content { text(promptText) }).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                    }
                }
                accumulated.toString()
            }
            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty response."))
            }
            val parsed = JSONObject(jsonText)
            val suggested = parsed.optLong("suggestedPrice", 0L).coerceIn(1L, 50_000_000L)
            val note = when (language) {
                AppLanguage.BN -> parsed.optString("summaryBn").ifBlank { parsed.optString("summaryEn") }
                AppLanguage.EN -> parsed.optString("summaryEn").ifBlank { parsed.optString("summaryBn") }
            }.take(450)
            Result.success(
                AiPriceSuggestion(
                    providerName = "Gemini AI",
                    suggestedPrice = suggested,
                    currencyCode = listing.currency,
                    note = note.ifBlank { "Suggested fair value by Gemini AI." }
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini pricing timed out", e)
            Result.failure(
                IllegalStateException(
                    if (language == AppLanguage.BN) "Gemini AI সময় শেষ হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
                    else "Gemini AI request timed out. Please try again."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini pricing failed", e)
            Result.failure(e)
        }
    }

    suspend fun suggestPriceWithChatGpt(
        listing: PhoneListing,
        language: AppLanguage,
        inspectionNotes: String?
    ): Result<AiPriceSuggestion> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.OPENAI_API_KEY.trim()
        if (apiKey.isEmpty() || apiKey == "YOUR_OPENAI_API_KEY") {
            return@withContext Result.failure(
                IllegalStateException(
                    if (language == AppLanguage.BN) {
                        "ChatGPT AI ব্যবহার করতে AI Studio Secrets প্যানেলে OPENAI_API_KEY সেট করুন।"
                    } else {
                        "Set OPENAI_API_KEY in the AI Studio Secrets panel to enable ChatGPT AI pricing."
                    }
                )
            )
        }

        try {
            val requestJson = JSONObject().apply {
                put("model", "gpt-4o-mini")
                put("temperature", 0.2)
                put("response_format", JSONObject().put("type", "json_object"))
                put(
                    "messages",
                    JSONArray()
                        .put(
                            JSONObject()
                                .put("role", "system")
                                .put(
                                    "content",
                                    "You are a smartphone valuation specialist for Bangladesh (BDT) and India (INR) including dead/faulty phones and spare parts. Return strict JSON with keys: suggestedPrice (integer), summaryBn (concise Bengali explanation), summaryEn (concise English explanation)."
                                )
                        )
                        .put(
                            JSONObject()
                                .put("role", "user")
                                .put("content", buildValuationPrompt(listing, inspectionNotes))
                        )
                )
            }

            val request = Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(requestJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            openAiClient.newCall(request).execute().use { response ->
                val bodyString = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(bodyString).optJSONObject("error")?.optString("message")
                    }.getOrNull().orEmpty().ifBlank { "HTTP ${response.code}" }
                    return@withContext Result.failure(IllegalStateException("ChatGPT API error: $errMsg"))
                }

                val root = JSONObject(bodyString)
                val contentStr = root
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                val parsed = JSONObject(contentStr)
                val suggested = parsed.optLong("suggestedPrice", 0L).coerceIn(1L, 50_000_000L)
                val note = when (language) {
                    AppLanguage.BN -> parsed.optString("summaryBn").ifBlank { parsed.optString("summaryEn") }
                    AppLanguage.EN -> parsed.optString("summaryEn").ifBlank { parsed.optString("summaryBn") }
                }.take(450)

                Result.success(
                    AiPriceSuggestion(
                        providerName = "ChatGPT AI",
                        suggestedPrice = suggested,
                        currencyCode = listing.currency,
                        note = note.ifBlank { "Suggested fair value by ChatGPT AI." }
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "ChatGPT pricing failed", e)
            Result.failure(e)
        }
    }

    private fun buildValuationPrompt(listing: PhoneListing, inspectionNotes: String?): String {
        val currency = MarketCurrency.fromRaw(listing.currency)
        return buildString {
            appendLine("Evaluate a smartphone listing in South Asia (${listing.parsedCountry.displayName}, currency ${currency.code} ${currency.symbol}):")
            appendLine("- Brand & Model: ${listing.brand} ${listing.model}")
            appendLine("- Category: ${listing.listingCategory} (Condition: ${listing.condition})")
            if (!listing.damageType.isNullOrBlank()) {
                appendLine("- Dead Phone Fault Type: ${listing.damageType}")
            }
            appendLine("- Specs: ${listing.ramGb}GB RAM, ${listing.storageGb}GB Storage, Color ${listing.color}")
            appendLine("- Seller Expected Price: ${listing.price} ${currency.code}")
            appendLine("- Seller Description: ${listing.description}")
            if (!inspectionNotes.isNullOrBlank()) {
                appendLine("- Admin Physical Inspection Notes: $inspectionNotes")
            }
            appendLine("Return realistic wholesale/retail resale or dead-phone parts salvage price in ${currency.code}.")
        }
    }

    private companion object {
        const val TAG = "AiPricingService"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable", "overloaded", "high demand", "resource exhausted",
            "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }
}
