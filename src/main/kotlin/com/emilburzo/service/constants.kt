package com.emilburzo.service

/**
 * Created by emil on 07.12.2019.
 */
val NEWS_RSS_URLS = setOf(
    NewsRssUrl(
        source = "emaramures.ro",
        url = "https://www.emaramures.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "jurnalmm.ro",
        url = "https://jurnalmm.ro/feed/",
        spamSeparator = " Profită acum "
    ),
    NewsRssUrl(
        source = "vasiledale.ro",
        url = "https://vasiledale.ro/feed/",
        spamSeparator = "[…]"
    ),
    // ZiarMM moved to ziarmaramures.ro and this feed redirects there, so ziarmaramures.ro is this same source: don't
    // add it as another one
    NewsRssUrl(
        source = "ziarmm.ro",
        url = "https://ziarmm.ro/feed/",
        spamSeparator = " The post "
    ),
    NewsRssUrl(
        source = "actualmm.ro",
        url = "https://www.actualmm.ro/feed/",
        spamSeparator = " The post "
    ),
    NewsRssUrl(
        source = "directmm.ro",
        url = "https://www.directmm.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "2mnews.ro",
        url = "https://2mnews.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "graiul.ro",
        url = "https://graiul.ro/feed/",
        spamSeparator = " Post-ul "
    ),
    NewsRssUrl(
        source = "ziaruldemaramures.ro",
        url = "https://ziaruldemaramures.ro/feed/",
        spamSeparator = " The post "
    ),
    NewsRssUrl(
        source = "24news.ro",
        url = "https://24news.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "eziarultau.ro",
        url = "https://eziarultau.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "maramedia.ro",
        url = "https://maramedia.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "baiamaretv.ro",
        url = "https://baiamaretv.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "maramuresnonstop.ro",
        url = "https://maramuresnonstop.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "sasaronline.ro",
        url = "https://sasaronline.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "bunaziuamaramures.ro",
        url = "https://bunaziuamaramures.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "maramuresonline.ro",
        url = "https://maramuresonline.ro/feed/",
        spamSeparator = "[…]"
    ),
    NewsRssUrl(
        source = "infomm.ro",
        url = "https://infomm.ro/feed/",
        spamSeparator = "[…]"
    ),
)
