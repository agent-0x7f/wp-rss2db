package com.emilburzo.service.rss

import com.emilburzo.service.rss.Description.Junk
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DescriptionTest {

    private val article = "https://jurnalmm.ro/mapn-explica-bubuiturile/"
    private val ads = """
        <p><a href="https://www.baile-felix.ro/ro/"><strong>Oferta de nerefuzat&nbsp; la President Hotel &amp; Resort**** din Băile Felix</strong></a></p>
        <p><a href="https://eurobac.ro/"><strong>Oferta de nerefuzat:&nbsp;</strong><b>Eurobac România</b></a></p>
    """
    private val content = """
        <p><strong>Ministerul a venit cu explicații.</strong></p>
        $ads
        <p>Potrivit MApN, zgomotul a fost provocat de două aeronave F-16.</p>
    """

    private fun clean(description: String, content: String? = null, articleUrl: String = article) =
        Description.clean(description, content, articleUrl, "https://jurnalmm.ro/feed/")

    @Test
    fun `an excerpt holding ads is rebuilt from the article without them`() {
        val cleaned = clean(
            "Ministerul a venit cu explicații.Oferta de nerefuzat&nbsp; la President Hotel &amp; Resort*...",
            content
        )

        assertEquals("Ministerul a venit cu explicații. Potrivit MApN, zgomotul a fost provocat de două aeronave F-16.", cleaned.text)
        assertEquals(setOf(Junk.AD), cleaned.dropped)
        assertTrue(cleaned.rebuilt)
    }

    @Test
    fun `an excerpt cut inside an ad's first word is rebuilt too`() {
        for (excerpt in listOf("Ministerul a venit cu explicații.Ofer...", "Ministerul a venit cu explicații.O...")) {
            assertTrue(clean(excerpt, content).rebuilt, excerpt)
        }
    }

    @Test
    fun `an excerpt without ads is kept as the site wrote it`() {
        val cleaned = clean("Ministerul a venit cu explicații, arătând de ce aeronavele F-16 pot zbura...", content)

        assertEquals("Ministerul a venit cu explicații, arătând de ce aeronavele F-16 pot zbura", cleaned.text)
        assertFalse(cleaned.rebuilt)
    }

    @Test
    fun `a hand-written excerpt is kept when the article has no ads in it`() {
        val cleaned = clean(
            """<p>Rezumat scris de redacție.</p>
               <p>Articolul <a href="$article">Titlu</a> apare prima dată în <a href="https://jurnalmm.ro">JURNAL MM</a>.</p>""",
            "<p>Primul paragraf al articolului.</p>$ads<p>Al doilea.</p>"
        )

        assertEquals("Rezumat scris de redacție.", cleaned.text)
        assertFalse(cleaned.rebuilt)
    }

    @Test
    fun `paragraphs that only link to other sites go`() {
        val cleaned = clean("<p>Primul paragraf.</p>$ads<p>Al doilea.</p>")

        assertEquals("Primul paragraf. Al doilea.", cleaned.text)
        assertEquals(setOf(Junk.AD), cleaned.dropped)
    }

    @Test
    fun `a paragraph that only links to the same site stays`() {
        val cleaned = clean("""<p>Primul paragraf.</p><p><a href="https://jurnalmm.ro/alt-articol/">Citește și: alt articol</a></p>""")

        assertEquals("Primul paragraf. Citește și: alt articol", cleaned.text)
    }

    @Test
    fun `feed footers go, whatever their wording`() {
        val footers = listOf(
            """<p>Primul paragraf [&#8230;]</p>
               <p>Articolul <a href="$article">Titlu</a> apare prima dată în <a href="https://jurnalmm.ro">24News</a>.</p>""",
            """<p>Primul paragraf [&#8230;]</p>
               <p>The post <a href="$article">Titlu</a> first appeared on <a href="https://jurnalmm.ro">eZiarultău</a>.</p>""",
            """Primul paragraf [&#8230;]
               <p><a href="${article.removeSuffix("/")}" rel="nofollow" data-wpel-link="internal">Source</a></p>"""
        )
        for (description in footers) {
            val cleaned = clean(description)
            assertEquals("Primul paragraf", cleaned.text, description)
            assertEquals(setOf(Junk.FOOTER), cleaned.dropped, description)
        }
    }

    @Test
    fun `a first paragraph linking to the article stays`() {
        assertEquals("Tot rezumatul e un link.", clean("""<p><a href="$article">Tot rezumatul e un link.</a></p>""").text)
    }

    @Test
    fun `a credit line before the text goes`() {
        val cleaned = clean(
            """<p>Sursa: Maramureș NonStop - https://maramuresnonstop.ro</p>
               <p>Zi cu dublă semnificație pentru Episcopie [...]</p>""",
            articleUrl = "https://maramuresnonstop.ro/zi-cu-dubla-semnificatie/"
        )

        assertEquals("Zi cu dublă semnificație pentru Episcopie", cleaned.text)
        assertEquals(setOf(Junk.CREDIT), cleaned.dropped)
    }

    @Test
    fun `footers in plain text go by their wording`() {
        assertEquals("Primul paragraf.", clean("Primul paragraf. Articolul Titlu apare prima dată în ZiarMM.").text)
        assertEquals("Primul paragraf.", clean("Primul paragraf. Post-ul Titlu apare prima dată pe Graiul Maramureșului.").text)
        assertEquals("Primul paragraf.", clean("Primul paragraf. The post Titlu appeared first on ActualMM.ro - Știri.").text)
    }

    @Test
    fun `trailing excerpt markers go`() {
        for (description in listOf("Text […]", "Text [...]", "Text...", "Text…", "Text [&hellip;]")) {
            assertEquals("Text", clean(description).text, description)
        }
    }

    @Test
    fun `when every paragraph looks like junk, all of it stays`() {
        val cleaned = clean("""<p><a href="https://www.youtube.com/watch?v=x">Video: concert de colinde</a></p>""")

        assertEquals("Video: concert de colinde", cleaned.text)
        assertEquals(emptySet(), cleaned.dropped)
    }
}
