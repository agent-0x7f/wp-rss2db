package com.emilburzo.service.rss

import com.emilburzo.service.News
import com.emilburzo.service.NewsRssUrl
import com.emilburzo.service.rss.Description.Junk
import com.rometools.rome.io.SyndFeedInput
import com.rometools.rome.io.XmlReader
import org.slf4j.LoggerFactory


/**
 * Created by emil on 07.12.2019.
 */
class Rss {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun parseNewsEntries(newsRssUrl: NewsRssUrl, content: String): List<News> {
        val result = SyndFeedInput().build(XmlReader(content.byteInputStream()))

        val entries = result.entries.map {
            val description = Description.clean(
                descriptionHtml = it.description.value,
                contentHtml = it.contents.firstOrNull()?.value,
                articleUrl = it.link,
                feedUrl = newsRssUrl.url
            )
            val news = News(
                title = it.title.trim().take(512),
                description = description.text,
                url = it.link,
                published = it.publishedDate,
                source = newsRssUrl.source
            )
            news to description
        }

        val descriptions = entries.map { it.second }
        fun count(junk: Junk) = descriptions.count { junk in it.dropped }
        logger.info(
            "${newsRssUrl.source}: ${entries.size} items, dropped ads from ${count(Junk.AD)}, " +
                "footers from ${count(Junk.FOOTER)}, credits from ${count(Junk.CREDIT)}, " +
                "${descriptions.count { it.rebuilt }} rebuilt from the article"
        )

        return entries.map { it.first }
    }
}
