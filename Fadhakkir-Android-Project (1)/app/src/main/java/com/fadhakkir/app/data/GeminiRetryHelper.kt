package com.fadhakkir.app.data

import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.pow

/**
 * أداة مساعدة لمعالجة استدعاءات Gemini API (عند استخدامها اختياريًا)
 * تدعم التخزين المؤقت للاستجابات وإعادة المحاولة بتأخير أُسّي عند خطأ 429 RESOURCE_EXHAUSTED.
 */
object GeminiRetryHelper {
    private val responseCache = ConcurrentHashMap<String, String>()

    suspend fun fetchWithExponentialBackoff(
        cacheKey: String,
        maxRetries: Int = 4,
        initialDelayMs: Long = 1500L,
        executeRequest: suspend () -> Pair<Int, String>
    ): Result<String> {
        responseCache[cacheKey]?.let { cached ->
            return Result.success(cached)
        }

        var lastError = "تعذّر الاتصال بالخدمة"
        repeat(maxRetries) { attempt ->
            val (httpCode, body) = executeRequest()
            if (httpCode in 200..299) {
                responseCache[cacheKey] = body
                return Result.success(body)
            }
            if (httpCode != 429) {
                return Result.failure(IllegalStateException("خطأ API برمز: $httpCode"))
            }
            lastError = "تم تجاوز الحد المسموح مؤقتًا (429 RESOURCE_EXHAUSTED)"
            val backoffMs = (initialDelayMs * 2.0.pow(attempt)).toLong()
            delay(backoffMs)
        }
        return Result.failure(IllegalStateException(lastError))
    }

    fun clearCache() {
        responseCache.clear()
    }
}
