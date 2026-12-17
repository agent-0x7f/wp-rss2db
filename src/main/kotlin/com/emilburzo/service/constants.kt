package com.emilburzo.service

/**
 * Created by emil on 07.12.2019.
 */
val NEWS_RSS_URLS = setOf(
    NewsRssUrl(
        source = "emaramures.ro",
        url = "https://www.emaramures.ro/feed/"
    ),
    NewsRssUrl(
        source = "jurnalmm.ro",
        url = "https://jurnalmm.ro/feed/"
    ),
    NewsRssUrl(
        source = "vasiledale.ro",
        url = "https://vasiledale.ro/feed/"
    ),
    // ZiarMM moved to ziarmaramures.ro and this feed redirects there, so ziarmaramures.ro is this same source: don't
    // add it as another one
    NewsRssUrl(
        source = "ziarmm.ro",
        url = "https://ziarmm.ro/feed/"
    ),
    NewsRssUrl(
        source = "actualmm.ro",
        url = "https://www.actualmm.ro/feed/"
    ),
    NewsRssUrl(
        source = "directmm.ro",
        url = "https://www.directmm.ro/feed/"
    ),
    NewsRssUrl(
        source = "2mnews.ro",
        url = "https://2mnews.ro/feed/"
    ),
    NewsRssUrl(
        source = "graiul.ro",
        url = "https://graiul.ro/feed/"
    ),
    NewsRssUrl(
        source = "ziaruldemaramures.ro",
        url = "https://ziaruldemaramures.ro/feed/"
    ),
    NewsRssUrl(
        source = "24news.ro",
        url = "https://24news.ro/feed/"
    ),
    NewsRssUrl(
        source = "eziarultau.ro",
        url = "https://eziarultau.ro/feed/"
    ),
    NewsRssUrl(
        source = "maramedia.ro",
        url = "https://maramedia.ro/feed/"
    ),
    NewsRssUrl(
        source = "baiamaretv.ro",
        url = "https://baiamaretv.ro/feed/"
    ),
    NewsRssUrl(
        source = "maramuresnonstop.ro",
        url = "https://maramuresnonstop.ro/feed/"
    ),
    NewsRssUrl(
        source = "sasaronline.ro",
        url = "https://sasaronline.ro/feed/"
    ),
    NewsRssUrl(
        source = "bunaziuamaramures.ro",
        url = "https://bunaziuamaramures.ro/feed/"
    ),
    // its server caches the feed for 30 days, keyed by the whole URL: only a new query string gets a live copy
    NewsRssUrl(
        source = "maramuresonline.ro",
        url = "https://maramuresonline.ro/feed/",
        bypassCache = true
    ),
    NewsRssUrl(
        source = "infomm.ro",
        url = "https://infomm.ro/feed/"
    ),
)
