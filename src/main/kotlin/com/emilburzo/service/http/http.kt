package com.emilburzo.service.http

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.slf4j.LoggerFactory
import java.util.concurrent.TimeUnit

/**
 * Created by emil on 07.12.2019.
 */

// Wget's: the only user agent tried that every feed answers. graiul.ro's bot check challenges browsers, OkHttp's and
// unknown agents; vasiledale.ro's Cloudflare blocks curl's
const val USER_AGENT = "Wget/1.21.4"

val httpClient = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .build()

class Http {

    private val logger = LoggerFactory.getLogger(javaClass)

    suspend fun getContent(url: String): String? = withContext(Dispatchers.IO) {
        logger.info("getting content for $url")

        val request = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
        val content = httpClient.newCall(request).execute().body?.string()

        logger.info("got content for $url")

        content
    }
}