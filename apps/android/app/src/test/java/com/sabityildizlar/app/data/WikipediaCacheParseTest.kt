package com.sabityildizlar.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WikipediaCacheParseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun parsesCacheIgnoringMetaExtras() {
        val raw = """
            {
              "meta": {"starCount": 2, "withAnyPage": 1},
              "stars": {
                "deneb": {
                  "id": "deneb",
                  "preferred": "tr",
                  "pages": {
                    "tr": {"title": "Deneb", "extract": "TR özet", "url": "https://tr.wikipedia.org/wiki/Deneb"},
                    "en": {"title": "Deneb", "extract": "EN extract", "url": "https://en.wikipedia.org/wiki/Deneb"}
                  }
                }
              }
            }
        """.trimIndent()
        val file = json.decodeFromString(WikiFile.serializer(), raw)
        assertEquals("TR özet", file.stars["deneb"]!!.pages["tr"]!!.extract)
        assertTrue(file.stars["deneb"]!!.pages.containsKey("en"))
    }
}

@Serializable
private data class WikiPage(
    val title: String,
    val extract: String,
    val url: String
)

@Serializable
private data class WikiStar(
    val id: String? = null,
    val preferred: String? = null,
    val pages: Map<String, WikiPage> = emptyMap()
)

@Serializable
private data class WikiFile(
    val stars: Map<String, WikiStar> = emptyMap()
)
