package pl.velvet.recipes

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class Kcal(
    val total: Int,
    val weight: Int?,
    val unit: String,
    val per100: Int?,
    val each: Int?,
    val eachLabel: String?,
    val note: String?,
)

data class Recipe(
    val id: String,
    val title: String,
    val category: String?,
    val tags: List<String>,
    val rating: Int,
    val time: String?,
    val servings: String?,
    val image: String?,
    val ingredients: List<String>,
    val steps: List<String>,
    val notes: String?,
    val remarks: String?,
    val source: String?,
    val kcal: Kcal?,
    val num: Int?,
)

object Repo {
    /** Zmień, jeśli repozytorium ma inną nazwę lub gałąź. */
    const val BASE = "https://raw.githubusercontent.com/witoldaksamit-ui/VelvetRecipes/main/"

    private fun JSONObject.str(key: String): String? =
        if (isNull(key)) null else optString(key, "").trim().ifEmpty { null }

    private fun JSONObject.list(key: String): List<String> {
        val a = optJSONArray(key) ?: return emptyList()
        return (0 until a.length()).mapNotNull { a.optString(it, "").ifBlank { null } }
    }

    fun parse(json: String): List<Recipe> {
        val arr = JSONArray(json)
        return (0 until arr.length()).map { n ->
            val o = arr.getJSONObject(n)
            val img = o.str("image")
            Recipe(
                id = o.optString("id", "r$n"),
                title = o.optString("title", ""),
                category = o.str("category"),
                tags = o.list("tags"),
                rating = o.optInt("rating", 0).coerceIn(0, 3),
                time = o.str("time"),
                servings = o.str("servings"),
                image = img?.let { if (it.startsWith("https://")) it else BASE + it },
                ingredients = o.list("ingredients"),
                steps = o.list("steps"),
                notes = o.str("notes"),
                remarks = o.str("remarks"),
                source = o.str("source")?.takeIf { it.startsWith("https://") },
                num = o.optInt("num", 0).takeIf { it > 0 },
                kcal = o.optJSONObject("kcal")?.let { k ->
                    val total = k.optInt("total", 0)
                    if (total <= 0) null else Kcal(
                        total = total,
                        weight = k.optInt("weight", 0).takeIf { it > 0 },
                        unit = k.str("unit") ?: "g",
                        per100 = k.optInt("per100", 0).takeIf { it > 0 },
                        each = k.optInt("each", 0).takeIf { it > 0 },
                        eachLabel = k.str("eachLabel"),
                        note = k.str("note"),
                    )
                },
            )
        }
    }

    private fun cacheFile(ctx: Context) = File(ctx.filesDir, "recipes.json")

    fun cached(ctx: Context): List<Recipe> =
        runCatching { parse(cacheFile(ctx).readText()) }.getOrDefault(emptyList())

    /** Pobiera najnowszą listę; zapisuje ją lokalnie tylko wtedy, gdy da się ją poprawnie odczytać. */
    suspend fun fetch(ctx: Context): List<Recipe> = withContext(Dispatchers.IO) {
        val conn = URL(BASE + "recipes.json").openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 15_000
        conn.useCaches = false
        try {
            val text = conn.inputStream.bufferedReader(Charsets.UTF_8).readText()
            val list = parse(text)
            cacheFile(ctx).writeText(text)
            list
        } finally {
            conn.disconnect()
        }
    }
}
