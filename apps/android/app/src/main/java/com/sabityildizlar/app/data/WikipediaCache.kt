package com.sabityildizlar.app.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class WikipediaPageSummary(
    val title: String,
    val extract: String,
    val url: String,
    val lang: String
)

@Serializable
private data class WikipediaPageDto(
    val title: String,
    val extract: String,
    val url: String
)

@Serializable
private data class WikipediaStarDto(
    val id: String? = null,
    val nameLatin: String? = null,
    val preferred: String? = null,
    val pages: Map<String, WikipediaPageDto> = emptyMap()
)

@Serializable
private data class WikipediaCacheFile(
    val stars: Map<String, WikipediaStarDto> = emptyMap()
)

/**
 * Offline Wikipedia REST summaries bundled under assets.
 * Prefer UI language when that page exists; otherwise preferred (TR→EN) cache order.
 */
class WikipediaCache(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Volatile
    private var cached: WikipediaCacheFile? = null

    private fun load(): WikipediaCacheFile {
        cached?.let { return it }
        return try {
            val text = context.assets.open("catalog/wikipedia_summaries.json")
                .bufferedReader()
                .use { it.readText() }
            json.decodeFromString(WikipediaCacheFile.serializer(), text).also { cached = it }
        } catch (_: Exception) {
            WikipediaCacheFile().also { cached = it }
        }
    }

    fun summaryFor(starId: String, languageCode: String): WikipediaPageSummary? {
        val entry = load().stars[starId] ?: return null
        val pages = entry.pages
        if (pages.isEmpty()) return null
        val ui = if (languageCode == "en") "en" else "tr"
        val order = buildList {
            add(ui)
            entry.preferred?.let { add(it) }
            add("tr")
            add("en")
            addAll(pages.keys)
        }.distinct()
        var chosen: WikipediaPageSummary? = null
        for (lang in order) {
            val page = pages[lang] ?: continue
            if (page.extract.isBlank() || page.url.isBlank()) continue
            chosen = WikipediaPageSummary(
                title = page.title,
                extract = page.extract,
                url = page.url,
                lang = lang
            )
            break
        }
        // Prefer English Wikipedia URL as the citable source when both exist.
        val en = pages["en"]
        if (chosen != null && en != null && en.url.isNotBlank()) {
            return chosen.copy(url = en.url)
        }
        return chosen
    }
}
