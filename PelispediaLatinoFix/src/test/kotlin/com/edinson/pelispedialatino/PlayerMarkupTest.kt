package com.edinson.pelispedialatino

import org.jsoup.Jsoup
import org.junit.Assert.*
import org.junit.Test

class PlayerMarkupTest {
    @Test fun deferredOptionsKeepLanguagesAndLatinoFirst() {
        val doc = Jsoup.parse("""
            <iframe src="https://ads.invalid/"></iframe>
            <div id="aa-options">
              <div id="options-1"><iframe data-src="/?trembed=1&amp;trid=42"></iframe></div>
              <div id="options-2"><iframe src="//server.invalid/embed"></iframe></div>
              <div id="options-0"><iframe src="/?wrong=1" data-src="/?trembed=0&amp;trid=42"></iframe></div>
            </div>
            <ul class="aa-tbs-video">
              <li><a href="#options-0">OPCIÓN 1 -Latino</a></li>
              <li><a href="#options-1">OPCIÓN 2 -Castellano</a></li>
              <li><a href="#options-2">OPCIÓN 3 -VOSE</a></li>
            </ul>
        """, "https://catalog.invalid/episode/")
        val options = PlayerMarkup.options(doc)
        assertEquals(listOf("Latino", "Castellano", "VOSE"), options.map { it.language })
        assertEquals("https://catalog.invalid/?trembed=0&trid=42", options[0].url)
        assertEquals("https://server.invalid/embed", options[2].url)
    }
    @Test fun invalidAndCredentialUrlsAreRejected() {
        for (url in listOf("", "javascript:alert(1)", "data:text/html,x", "https://user:pass@server.invalid/", "http://[")) {
            assertNull(PlayerMarkup.safeUrl(url, "https://catalog.invalid/"))
        }
        assertEquals("Idioma no indicado", PlayerMarkup.language("Servidor 1"))
        assertEquals("Original", PlayerMarkup.language("Idioma ORIGINAL"))
    }
    @Test fun emptyMarkupDoesNotInventLinks() {
        assertTrue(PlayerMarkup.options(Jsoup.parse("<p>Unavailable</p>", "https://catalog.invalid/")).isEmpty())
    }
}
