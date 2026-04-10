package com.example.supercart.model.local

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.lang.reflect.Type

/**
 * Gson + Kotlin data classes often miss constructor [@SerializedName] (needs @field:).
 * APIs also send `rating` as either a number or a string. This deserializer maps common keys.
 */
class ProductReviewJsonDeserializer : JsonDeserializer<ProductReview> {

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): ProductReview {
        if (json == null || !json.isJsonObject) return ProductReview()
        val o = json.asJsonObject
        return ProductReview(
            user_name = o.firstNonBlankString(
                "user_name", "full_name", "customer_name", "reviewer",
                "name", "customer", "user", "author"
            ),
            rating = o.parseRating(),
            title = o.firstNonBlankString(
                "title", "review_title", "headline", "subject"
            ),
            description = o.firstNonBlankString(
                "description", "review", "review_description", "comment",
                "body", "message", "text", "content"
            )
        )
    }

    private fun JsonObject.firstNonBlankString(vararg keys: String): String {
        for (key in keys) {
            if (!has(key) || get(key).isJsonNull) continue
            val el = get(key)
            if (!el.isJsonPrimitive) continue
            val p = el.asJsonPrimitive
            val s = when {
                p.isString -> p.asString
                p.isNumber -> p.asNumber.toString()
                else -> continue
            }
            if (s.isNotBlank()) return s.trim()
        }
        return ""
    }

    private fun JsonObject.parseRating(): Double {
        val keys = listOf("rating", "stars", "star_rating", "score")
        for (key in keys) {
            if (!has(key) || get(key).isJsonNull) continue
            val e = get(key)
            if (!e.isJsonPrimitive) continue
            val p = e.asJsonPrimitive
            when {
                p.isNumber -> return p.asDouble.coerceIn(0.0, 5.0)
                p.isString -> {
                    val d = p.asString.toDoubleOrNull() ?: continue
                    return d.coerceIn(0.0, 5.0)
                }
            }
        }
        return 0.0
    }
}
