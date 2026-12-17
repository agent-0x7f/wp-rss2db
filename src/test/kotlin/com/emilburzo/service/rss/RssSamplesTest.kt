package com.emilburzo.service.rss

import com.emilburzo.service.NewsRssUrl
import org.junit.Test
import java.io.File
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The feeds in samples/, as the sites served them (update_samples.sh). */
class RssSamplesTest {

    private val samples = File("samples").listFiles { file -> file.name.endsWith(".xml") }.orEmpty().sorted()

    private val junk = Regex(
        """(?i)ofert[aă] de nerefuz|profită acum|ATP Motors|AGASTIA|apare prima dată (în|pe)|appeared first on|""" +
            """first appeared on|^Sursa:|Source$|(\[…]|\[\.\.\.]|\.\.\.|…)$"""
    )

    @Test
    fun `descriptions come out without ads, footers, credits or excerpt markers`() {
        assertTrue(samples.size >= 10, "samples: $samples")
        for (sample in samples) {
            val source = sample.name.removeSuffix(".xml").replace(Regex("""-\d{4}-\d{2}-\d{2}$"""), "")
            val news = Rss().parseNewsEntries(NewsRssUrl(source, "https://$source/feed/"), sample.readText())

            assertTrue(news.isNotEmpty(), sample.name)
            for (item in news) {
                assertTrue(item.description.isNotBlank(), "${sample.name}: no description for ${item.url}")
                assertNull(junk.find(item.description)?.value, "${sample.name}: ${item.url}\n${item.description}")
            }
        }
    }

    @Test
    fun `the samples hold what the cleaning is for`() {
        val raw = samples.joinToString("\n") { it.readText() }
        val kinds = listOf(
            "Oferta de nerefuzat", "Profită acum", "ATP Motors", "apare prima dată în", "appeared first on",
            "first appeared on", "Sursa: Maramureș NonStop"
        )
        for (kind in kinds) {
            assertTrue(kind in raw, kind)
        }
    }
}
