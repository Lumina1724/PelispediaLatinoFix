package com.edinson.pelispedialatino

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.CancellationException

class PelispediaLatinoProvider : MainAPI() {
    override var mainUrl = "https://pelispedia.is"
    override var name = "Pelispedia Latino Fix"
    override var lang = "es"
    override val hasMainPage = true
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
    override val mainPage = mainPageOf(
        "$mainUrl/cartelera-peliculas/" to "Películas",
        "$mainUrl/cartelera-series/" to "Series",
        "$mainUrl/category/accion/" to "Acción",
        "$mainUrl/category/comedia/" to "Comedia",
        "$mainUrl/category/animacion/" to "Animación",
        "$mainUrl/category/terror/" to "Terror"
    )

    private fun safeUrl(raw: String, base: String) = PlayerMarkup.safeUrl(raw, base)

    private fun onSite(url: String) = URI(url).host.equals(URI(mainUrl).host, true)
    private suspend fun page(url: String): Document {
        val response = app.get(url, timeout = 20)
        if (response.code !in 200..299) throw ErrorLoadingException("HTTP ${response.code}: no se pudo cargar Pelispedia")
        return Jsoup.parse(response.text, url)
    }
    private fun Element.image(base: String): String? {
        val image: Element = selectFirst("img") ?: return null
        return safeUrl(image.attr("data-src").ifBlank { image.attr("src") }, base)
    }
    private fun cards(doc: Document): List<SearchResponse> = doc.select("article.post").mapNotNull { card ->
        val a = card.selectFirst("a[href*=/pelicula/], a[href*=/serie/]") ?: return@mapNotNull null
        val url = safeUrl(a.attr("href"), doc.baseUri()) ?: return@mapNotNull null
        val title = card.selectFirst(".entry-title")?.text()?.ifBlank { null } ?: return@mapNotNull null
        newMovieSearchResponse(title, url, if (url.contains("/serie/")) TvType.TvSeries else TvType.Movie) {
            posterUrl = card.image(doc.baseUri())
        }
    }.distinctBy { it.url }

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = page(if (page == 1) request.data else "${request.data}page/$page/")
        return newHomePageResponse(listOf(HomePageList(request.name, cards(doc))), doc.select("a.next, a.next.page-numbers").isNotEmpty())
    }
    override suspend fun search(query: String): List<SearchResponse> =
        cards(page("$mainUrl/?s=${URLEncoder.encode(query, "UTF-8")}"))

    private fun episodes(doc: Document, seasonNumber: Int? = null): List<Episode> =
        doc.select("article.episodes").mapNotNull { card ->
            val a = card.selectFirst("a[href*=/capitulo/]") ?: return@mapNotNull null
            val url = safeUrl(a.attr("href"), mainUrl) ?: return@mapNotNull null
            val title = card.selectFirst(".entry-title")?.text() ?: a.text()
            newEpisode(url) {
                name = title
                season = Regex("temporada[ -]+(\\d+)", RegexOption.IGNORE_CASE).find(url)?.groupValues?.get(1)?.toIntOrNull() ?: seasonNumber
                episode = Regex("capitulo[ -]+(\\d+)", RegexOption.IGNORE_CASE).find(url)?.groupValues?.get(1)?.toIntOrNull()
                posterUrl = card.image(mainUrl)
            }
        }

    override suspend fun load(url: String): LoadResponse {
        require(onSite(url))
        val doc = page(url)
        val title = doc.selectFirst("h1.entry-title")?.text() ?: throw ErrorLoadingException("Título no encontrado")
        val poster = doc.selectFirst("article.single")?.image(url)
        val description = doc.selectFirst("article.single .description")?.text()
        val yearValue = doc.selectFirst("article.single .year")?.text()?.toIntOrNull()
        val genres = doc.select("article.single .genres a").map { it.text() }
        if (url.contains("/serie/")) {
            val all = episodes(doc).toMutableList()
            val initialSeason = doc.selectFirst(".n_s")?.text()?.toIntOrNull()
            for (option in doc.select(".sel-temp a[data-season][data-post]")) {
                val season = option.attr("data-season").toIntOrNull() ?: continue
                if (season == initialSeason && all.isNotEmpty()) continue
                val response = app.post("$mainUrl/wp-admin/admin-ajax.php", referer = url, timeout = 20,
                    data = mapOf("action" to "action_select_season", "season" to season.toString(), "post" to option.attr("data-post")))
                if (response.code !in 200..299) throw ErrorLoadingException("No se pudo cargar la temporada $season")
                val found = episodes(Jsoup.parse(response.text, mainUrl), season)
                if (found.isEmpty()) throw ErrorLoadingException("Temporada $season sin episodios accesibles")
                all.addAll(found)
            }
            if (all.isEmpty()) throw ErrorLoadingException("No se encontraron episodios")
            return newTvSeriesLoadResponse(title, url, TvType.TvSeries, all.distinctBy { it.data }.sortedWith(compareBy({ it.season }, { it.episode }))) {
                posterUrl = poster; plot = description; year = yearValue; tags = genres
            }
        }
        return newMovieLoadResponse(title, url, TvType.Movie, url) {
            posterUrl = poster; plot = description; year = yearValue; tags = genres
        }
    }


    override suspend fun loadLinks(data: String, isCasting: Boolean, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit): Boolean {
        if (!onSite(data)) return false
        val doc = page(data)
        val options = PlayerMarkup.options(doc)
        val seen = mutableSetOf<String>()
        var count = 0
        suspend fun resolve(url: String, referer: String, label: String, depth: Int) {
            if (depth > 3 || !seen.add("$label|$url")) return
            if (onSite(url)) {
                // Only public embed wrappers; never follow login, download or advertising links.
                if (!URI(url).rawQuery.orEmpty().split('&').any { it.startsWith("trembed=") }) return
                val wrapper = page(url)
                for (frame in wrapper.select(".Video iframe, iframe[data-src]")) {
                    val next = safeUrl(frame.attr("data-src").ifBlank { frame.attr("src") }, url) ?: continue
                    resolve(next, url, label, depth + 1)
                }
            } else {
                val links = mutableListOf<ExtractorLink>()
                loadExtractor(url, referer, subtitleCallback) { links.add(it) }
                for (link in links.distinctBy { it.url }) {
                    // DRM extractors are deliberately not forwarded.
                    if (link is DrmExtractorLink) continue
                    callback(newExtractorLink(link.source, "[$label] ${link.name}", link.url, link.type) {
                        this.referer = link.referer; quality = link.quality; headers = link.headers
                        extractorData = link.extractorData; audioTracks = link.audioTracks
                    })
                    count++
                }
            }
        }
        for ((url, label) in options) {
            try { resolve(url, data, label, 0) }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { /* Continue with the remaining servers. */ }
        }
        return count > 0
    }
}
