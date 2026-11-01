package com.edinson.pelispedialatino

import java.net.URI
import org.jsoup.nodes.Document

internal object PlayerMarkup {
    data class Option(val url: String, val language: String)
    fun safeUrl(raw: String, base: String): String? = try {
        if (raw.isBlank()) null else URI(base).resolve(raw.trim()).takeIf {
            it.scheme in listOf("https", "http") && !it.host.isNullOrBlank() && it.userInfo == null
        }?.toString()
    } catch (_: Exception) { null }

    fun language(label: String): String = when {
        label.contains("latino", true) -> "Latino"
        label.contains("castellano", true) -> "Castellano"
        label.contains("vose", true) -> "VOSE"
        label.contains("original", true) -> "Original"
        else -> "Idioma no indicado"
    }
    fun options(doc: Document): List<Option> = doc.select("#aa-options > div[id]").flatMap { option ->
        val label = doc.select(".aa-tbs-video a").firstOrNull {
            it.attr("href") == "#${option.id()}"
        }?.text().orEmpty()
        option.select("iframe").mapNotNull { frame ->
            safeUrl(frame.attr("data-src").ifBlank { frame.attr("src") }, doc.baseUri())?.let {
                Option(it, language(label))
            }
        }
    }.distinct().sortedBy { when(it.language) { "Latino" -> 0; "Castellano" -> 1; else -> 2 } }
}
