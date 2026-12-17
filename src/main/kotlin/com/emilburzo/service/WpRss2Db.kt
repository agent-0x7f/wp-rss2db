package com.emilburzo.service

import com.emilburzo.db.Db
import com.emilburzo.service.http.Http
import com.emilburzo.service.rss.Rss
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.slf4j.LoggerFactory


/**
 * Created by emil on 01.12.2019.
 */
class WpRss2Db(
    private val db: Db,
    private val http: Http,
    private val rss: Rss
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun run() = runBlocking {
        val news = NEWS_RSS_URLS
            .map { async { getNews(it) } }
            .awaitAll()
            .flatten()

        db.persist(news)
    }

    private suspend fun getNews(newsRssUrl: NewsRssUrl): List<News> {
        logger.info("parsing news from $newsRssUrl")

        return fetchPages(MAX_PAGES, db::knownUrls) { page ->
            val url = pageUrl(newsRssUrl, page)
            if (page > 1) {
                logger.info("${newsRssUrl.source}: none of page ${page - 1}'s items are stored, fetching page $page")
                // spaced out: graiul.ro's bot check challenges pages fetched a few seconds apart
                delay(PAGE_PAUSE_MS)
            }
            try {
                http.getContent(url)?.let { rss.parseNewsEntries(newsRssUrl, it) }.orEmpty()
            } catch (e: Exception) {
                logger.warn("error for $url: ${e.message}")
                emptyList()
            }
        }
    }

    companion object {
        private const val MAX_PAGES = 10
        private const val PAGE_PAUSE_MS = 5000L
    }
}

/**
 * A feed's items, page by page from the newest, for as long as none of a page's items are stored: the feed has moved
 * past what the last run saw (after an outage, or for a new feed). Stops at a page that brings nothing new (feeds
 * without pages repeat the first) and after [maxPages].
 */
internal suspend fun fetchPages(
    maxPages: Int,
    stored: (List<String>) -> Set<String>,
    fetch: suspend (page: Int) -> List<News>
): List<News> {
    val news = mutableListOf<News>()
    for (page in 1..maxPages) {
        val seen = news.mapTo(mutableSetOf()) { it.url }
        val unseen = fetch(page).filter { it.url !in seen }
        news += unseen
        if (unseen.isEmpty() || stored(unseen.map { it.url }).isNotEmpty()) break
    }
    return news
}

/** WordPress feeds serve their older items at ?paged=2, 3, ...; [NewsRssUrl.bypassCache] adds a changing t=. */
internal fun pageUrl(newsRssUrl: NewsRssUrl, page: Int, now: Long = System.currentTimeMillis() / 1000): String {
    if (page == 1 && !newsRssUrl.bypassCache) return newsRssUrl.url
    return newsRssUrl.url.toHttpUrl().newBuilder()
        .apply { if (page > 1) addQueryParameter("paged", "$page") }
        .apply { if (newsRssUrl.bypassCache) addQueryParameter("t", "$now") }
        .build().toString()
}
