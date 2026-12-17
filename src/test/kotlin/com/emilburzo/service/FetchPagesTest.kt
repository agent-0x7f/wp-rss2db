package com.emilburzo.service

import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.util.Date
import kotlin.test.assertEquals

class FetchPagesTest {

    private val feed = mapOf(1 to news("a", "b"), 2 to news("c", "d"), 3 to news("e", "f"))
    private val fetched = mutableListOf<Int>()

    private fun news(vararg urls: String) =
        urls.map { News(published = Date(0), title = it, description = "", url = it, source = "x.ro") }

    private fun collect(stored: Set<String>, maxPages: Int = 10, feed: Map<Int, List<News>> = this.feed) = runBlocking {
        fetchPages(maxPages, { urls -> urls.filterTo(mutableSetOf()) { it in stored } }) { page ->
            fetched += page
            feed[page].orEmpty()
        }.map { it.url }
    }

    @Test
    fun `one page when it holds a stored item`() {
        assertEquals(listOf("a", "b"), collect(stored = setOf("b")))
        assertEquals(listOf(1), fetched)
    }

    @Test
    fun `older pages until one holds a stored item`() {
        assertEquals(listOf("a", "b", "c", "d", "e", "f"), collect(stored = setOf("f")))
        assertEquals(listOf(1, 2, 3), fetched)
    }

    @Test
    fun `stops where the feed ends`() {
        assertEquals(listOf("a", "b", "c", "d", "e", "f"), collect(stored = emptySet()))
        assertEquals(listOf(1, 2, 3, 4), fetched)
    }

    @Test
    fun `stops at a page that repeats the first, as feeds without pages do`() {
        assertEquals(listOf("a", "b"), collect(stored = emptySet(), feed = mapOf(1 to news("a", "b"), 2 to news("a", "b"))))
        assertEquals(listOf(1, 2), fetched)
    }

    @Test
    fun `stops after the last page allowed`() {
        assertEquals(listOf("a", "b", "c", "d"), collect(stored = emptySet(), maxPages = 2))
        assertEquals(listOf(1, 2), fetched)
    }

    @Test
    fun `older pages are asked for with paged`() {
        val feed = NewsRssUrl("x.ro", "https://x.ro/feed/")

        assertEquals("https://x.ro/feed/", pageUrl(feed, 1))
        assertEquals("https://x.ro/feed/?paged=3", pageUrl(feed, 3))
    }

    @Test
    fun `a feed behind a stale cache is asked for with a changing query string`() {
        val feed = NewsRssUrl("x.ro", "https://x.ro/feed/", bypassCache = true)

        assertEquals("https://x.ro/feed/?t=1797500000", pageUrl(feed, 1, now = 1797500000))
        assertEquals("https://x.ro/feed/?paged=2&t=1797500000", pageUrl(feed, 2, now = 1797500000))
    }
}
