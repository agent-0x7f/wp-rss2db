package com.emilburzo.service.http

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.assertEquals

class HttpTest {

    private val agents = mutableListOf<String?>()
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/") { exchange ->
            agents += exchange.requestHeaders.getFirst("User-Agent")
            if (exchange.requestURI.path == "/moved") {
                exchange.responseHeaders.add("Location", "/feed/")
                exchange.sendResponseHeaders(301, -1)
            } else {
                val body = "<rss>${exchange.requestURI} Știri</rss>".toByteArray()
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.write(body)
            }
            exchange.close()
        }
        start()
    }
    private val address = "http://localhost:${server.address.port}"

    @After
    fun stop() = server.stop(0)

    @Test
    fun `gets a feed with the user agent the sites answer`() = runBlocking {
        assertEquals("<rss>/feed/?paged=2 Știri</rss>", Http().getContent("$address/feed/?paged=2"))
        assertEquals(listOf<String?>(USER_AGENT), agents)
    }

    @Test
    fun `follows a feed that moved`() = runBlocking {
        assertEquals("<rss>/feed/ Știri</rss>", Http().getContent("$address/moved"))
    }
}
