package com.emilburzo.service.rss

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

/**
 * An item's description from its feed HTML, without what sites put around their text.
 *
 * Paragraphs that go:
 * - [Junk.AD]: (nearly) all of its text links to another site, like the ads some sites put in their articles;
 * - [Junk.FOOTER]: after the first paragraph, one that links to the article itself: "The post X appeared first
 *   on Y", "Articolul X apare prima dată în Y", "Source".
 *
 * The site's excerpt (`<description>`) is kept without those, unless it holds an ad's text (some sites excerpt the
 * article with its tags stripped, ads and all): then it is rebuilt from the article (`content:encoded`).
 * Text that has no paragraphs loses a leading credit ([Junk.CREDIT], "Sursa: X - https://...") and a trailing feed
 * footer by their wording. A trailing excerpt marker (`[…]`, `[...]`, `...`, `…`) goes too.
 */
object Description {

    enum class Junk { AD, FOOTER, CREDIT }

    class Cleaned(val text: String, val dropped: Set<Junk>, val rebuilt: Boolean)

    private const val LINKED_SHARE = 0.9
    private const val AD_HEAD_LENGTH = 20
    private const val MIN_REBUILT_LENGTH = 200

    private val BLOCK_TAGS = setOf(
        "p", "div", "li", "ul", "ol", "dl", "dt", "dd", "h1", "h2", "h3", "h4", "h5", "h6", "blockquote", "pre",
        "section", "article", "header", "footer", "aside", "nav", "main", "address", "table", "thead", "tbody",
        "tfoot", "tr", "td", "th", "br", "hr"
    )
    private val SKIPPED_TAGS = setOf(
        "script", "style", "noscript", "template", "iframe", "object", "embed", "svg", "video", "audio", "figure",
        "figcaption", "form", "button", "select", "textarea"
    )
    private val SPACES = Regex("""[\s   ]+""")
    private val URL = Regex("""^\s*(?:[a-zA-Z][a-zA-Z0-9+.-]*:)?//(?:[^/?#@\s]*@)?([^/?#:\s]+)(?::\d*)?([^?#\s]*)""")
    private val LEADING_CREDIT = Regex("""^(?:Sursa|Source)\s*:.{0,60}?https?://\S+\s*""")
    private val TRAILING_FOOTER = Regex(
        """\s*(?:The post|Articolul|Post-ul) .{1,300}? (?:appeared first on|first appeared on|apare prima dată (?:în|pe)) .{1,80}$"""
    )
    private val TRAILING_MARKER = Regex("""\s*(?:\[…]|\[\.\.\.]|\.\.\.|…)$""")

    fun clean(descriptionHtml: String, contentHtml: String?, articleUrl: String?, feedUrl: String): Cleaned {
        val site = Site(articleUrl, feedUrl)
        val excerpt = Paragraphs(descriptionHtml, site)
        val article = contentHtml?.let { Paragraphs(it, site) }

        return if (article != null && article.text.isNotEmpty() && holdsAd(excerpt.text, article.ads)) {
            val length = maxOf(excerpt.text.withoutMarker().length, MIN_REBUILT_LENGTH)
            finish(cut(article.text, length), article.dropped, rebuilt = true)
        } else {
            finish(excerpt.text, excerpt.dropped, rebuilt = false)
        }
    }

    private fun finish(text: String, dropped: Set<Junk>, rebuilt: Boolean): Cleaned {
        var result = text
        val junk = dropped.toMutableSet()
        LEADING_CREDIT.find(result)?.let {
            result = result.substring(it.range.last + 1)
            junk += Junk.CREDIT
        }
        TRAILING_FOOTER.find(result)?.let {
            result = result.substring(0, it.range.first)
            junk += Junk.FOOTER
        }
        return Cleaned(result.withoutMarker(), junk, rebuilt)
    }

    /** The excerpt holds an ad's start, or ends in one, as "…sunetului.Oferta de nerefuzat la President Hotel*..." */
    private fun holdsAd(excerpt: String, ads: List<String>): Boolean {
        val text = excerpt.withoutMarker()
        return ads.any { ad ->
            ad.take(AD_HEAD_LENGTH) in text || (minOf(ad.length, AD_HEAD_LENGTH) downTo 1).any { n ->
                text.endsWith(ad.take(n)) && text.getOrNull(text.length - n - 1)?.isLetterOrDigit() != true
            }
        }
    }

    private fun cut(text: String, length: Int): String {
        if (text.length <= length) return text
        val head = text.take(length + 1)
        val end = head.lastIndexOf(' ')
        return (if (end > 0) head.take(end) else text.take(length)).trimEnd(' ', ',', ';', ':', '–', '-')
    }

    private fun String.withoutMarker() = replace(TRAILING_MARKER, "").trim()

    private fun normalize(text: String) = text.replace(SPACES, " ").trim()

    private fun hostOf(url: String) = URL.find(url)?.groupValues?.get(1)?.lowercase()?.removePrefix("www.")

    private fun pageOf(url: String) =
        URL.find(url)?.let { it.groupValues[1].lowercase().removePrefix("www.") + it.groupValues[2].trimEnd('/') }

    private class Site(articleUrl: String?, feedUrl: String) {
        private val host = articleUrl?.let(::hostOf) ?: hostOf(feedUrl)
        private val article = articleUrl?.let(::pageOf)

        fun isArticle(url: String) = article != null && pageOf(url) == article

        fun isElsewhere(url: String): Boolean {
            val other = hostOf(url) ?: return false
            return host != null && other != host && !other.endsWith(".$host")
        }
    }

    private class Run(val text: String, val href: String?)

    private class Paragraphs(html: String, site: Site) {
        private val all = mutableListOf<String>()
        private val kept = mutableListOf<String>()
        private val junk = mutableListOf<Pair<Junk, String>>()

        init {
            for (runs in leafBlocks(Jsoup.parseBodyFragment(html).body())) {
                val text = normalize(runs.joinToString("") { it.text })
                if (text.isEmpty()) continue
                when (val kind = classify(runs, text, site, first = all.isEmpty())) {
                    null -> kept += text
                    else -> junk += kind to text
                }
                all += text
            }
        }

        /** All of it when nothing looks like text: better some junk than no description. */
        val text: String get() = kept.ifEmpty { all }.joinToString(" ")

        val dropped: Set<Junk> get() = if (kept.isEmpty()) emptySet() else junk.mapTo(mutableSetOf()) { it.first }

        val ads: List<String> get() = junk.filter { it.first == Junk.AD }.map { it.second }

        private fun classify(runs: List<Run>, text: String, site: Site, first: Boolean): Junk? {
            val links = runs.filter { it.href != null }
            if (!first && links.any { site.isArticle(it.href!!) }) return Junk.FOOTER
            val linkedText = normalize(links.joinToString("") { it.text })
            val elsewhere = links.any { it.text.isNotBlank() && site.isElsewhere(it.href!!) }
            return if (elsewhere && linkedText.length >= LINKED_SHARE * text.length) Junk.AD else null
        }
    }

    /** The text of each paragraph, as runs of text with the link they are in, if any. */
    private fun leafBlocks(root: Element): List<List<Run>> {
        val blocks = mutableListOf<List<Run>>()
        var runs = mutableListOf<Run>()

        fun flush() {
            if (runs.isNotEmpty()) {
                blocks += runs
                runs = mutableListOf()
            }
        }

        fun walk(node: Node, href: String?) {
            for (child in node.childNodes()) {
                when {
                    child is TextNode -> runs += Run(child.wholeText, href)
                    child !is Element || child.normalName() in SKIPPED_TAGS -> Unit
                    child.normalName() in BLOCK_TAGS -> {
                        flush()
                        walk(child, href)
                        flush()
                    }
                    child.normalName() == "a" -> walk(child, child.attr("href").takeIf { it.isNotBlank() })
                    else -> walk(child, href)
                }
            }
        }

        walk(root, null)
        flush()
        return blocks
    }
}
