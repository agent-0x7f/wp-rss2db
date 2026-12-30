package com.emilburzo.db

import com.emilburzo.service.News
import org.junit.Assume.assumeNotNull
import org.junit.Before
import org.junit.Test
import java.sql.DriverManager
import java.sql.Timestamp
import java.util.Date
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Against an empty PostgreSQL at TEST_DB_HOST (user and password "postgres"); skipped without one. */
class DbTest {

    private val host: String? = System.getenv("TEST_DB_HOST")

    private fun db() = Db(host = host!!, port = "5432", user = "postgres", pass = "postgres", name = "postgres")

    private fun <T> sql(block: (java.sql.Statement) -> T): T =
        DriverManager.getConnection("jdbc:postgresql://$host/postgres", "postgres", "postgres").use { connection ->
            connection.createStatement().use(block)
        }

    private fun news(url: String, published: Date = Date(1797500000000), title: String = "Știri „noi”") =
        News(published = published, title = title, description = "ă".repeat(5000), url = url, source = "x.ro")

    @Before
    fun emptyDatabase() {
        assumeNotNull(host)
        sql { it.execute("DROP TABLE IF EXISTS news") }
    }

    @Test
    fun `creates the table and stores every field`() {
        db().persist(listOf(news("https://x.ro/a")))

        sql { statement ->
            val row = statement.executeQuery("SELECT * FROM news")
            assertTrue(row.next())
            assertEquals("https://x.ro/a", row.getString("url"))
            assertEquals("Știri „noi”", row.getString("title"))
            assertEquals("ă".repeat(5000), row.getString("description"))
            assertEquals("x.ro", row.getString("source"))
            assertEquals(Timestamp(1797500000000), row.getTimestamp("publish_date"))
            assertTrue(System.currentTimeMillis() - row.getTimestamp("ingest_date").time in 0..60_000)
            assertTrue(!row.next())
        }
    }

    @Test
    fun `an article is stored once, as it first came`() {
        db().persist(listOf(news("https://x.ro/a", title = "primul"), news("https://x.ro/a", title = "al doilea")))
        // another run, on the table that's there now
        db().persist(listOf(news("https://x.ro/a", title = "al treilea"), news("https://x.ro/b", title = "altul")))

        val titles = sql { statement ->
            val rows = statement.executeQuery("SELECT title FROM news ORDER BY url")
            generateSequence { if (rows.next()) rows.getString(1) else null }.toList()
        }
        assertEquals(listOf("primul", "altul"), titles)
    }

    @Test
    fun `a publish date in the future becomes now`() {
        db().persist(listOf(news("https://x.ro/a", published = Date(System.currentTimeMillis() + 86_400_000))))

        val published = sql { it.executeQuery("SELECT publish_date FROM news").run { next(); getTimestamp(1) } }
        assertTrue(System.currentTimeMillis() - published.time in 0..60_000)
    }

    @Test
    fun `knows which urls are stored`() {
        val db = db()
        db.persist(listOf(news("https://x.ro/a"), news("https://x.ro/b")))

        assertEquals(setOf("https://x.ro/b"), db.knownUrls(listOf("https://x.ro/b", "https://x.ro/c")))
        assertEquals(emptySet(), db.knownUrls(emptyList()))
    }
}
