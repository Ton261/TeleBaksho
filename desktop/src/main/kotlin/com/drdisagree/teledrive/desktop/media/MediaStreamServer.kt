package com.drdisagree.teledrive.desktop.media

import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.core.media.MediaByteSource
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.Executors
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.withLock

/**
 * Players probe with parallel connections, so one source is shared and reads serialized; separate
 * sources would fight over TDLib's single ranged download.
 */
class MediaStreamServer {

    private var server: HttpServer? = null
    private var active: ActiveStream? = null
    private val secureRandom = SecureRandom()

    @Synchronized
    fun serve(fileName: String, fileMimeType: String, factory: () -> MediaByteSource): String {
        val running = server ?: HttpServer.create(InetSocketAddress(LOOPBACK, 0), 0).also {
            it.createContext(CONTEXT) { exchange -> handle(exchange) }
            it.executor = Executors.newFixedThreadPool(STREAM_THREADS) { task ->
                Thread(task, "media-stream").apply { isDaemon = true }
            }
            it.start()
            server = it
        }
        active?.shutdown()
        val token = ByteArray(16).also(secureRandom::nextBytes)
            .joinToString("") { b -> "%02x".format(b) }
        active = ActiveStream(token, factory(), fileMimeType.ifBlank { FALLBACK_MIME })
        val encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
            .replace("+", "%20")
        return "http://$LOOPBACK:${running.address.port}$CONTEXT/$token/$encodedName"
    }

    @Synchronized
    fun stopStream(url: String) {
        val current = active ?: return
        if ("/${current.token}/" in url) {
            current.shutdown()
            active = null
        }
    }

    @Synchronized
    fun stop() {
        active?.shutdown()
        active = null
        server?.stop(0)
        server = null
    }

    private fun handle(exchange: HttpExchange) {
        val stream = synchronized(this) { active }
        if (stream == null || stream.closed) {
            exchange.sendResponseHeaders(404, -1)
            exchange.close()
            return
        }
        val path = exchange.requestURI?.rawPath.orEmpty().removePrefix("$CONTEXT/")
        val providedToken = path.substringBefore('/')
        if (providedToken.isEmpty() ||
            !MessageDigest.isEqual(providedToken.toByteArray(), stream.token.toByteArray())
        ) {
            exchange.sendResponseHeaders(403, -1)
            exchange.close()
            return
        }
        runCatching { respond(exchange, stream) }
            .onFailure {
                SafeLog.d(TAG, "stream connection ended: ${it::class.simpleName}")
            }
        exchange.close()
    }

    private fun respond(exchange: HttpExchange, stream: ActiveStream) {
        val size = runCatching { lockedRead(stream) { stream.source.size() } }.getOrElse { error ->
            SafeLog.w(TAG, "Failed to resolve stream size", error)
            exchange.sendResponseHeaders(503, -1)
            return
        }
        if (size <= 0L) {
            exchange.sendResponseHeaders(404, -1)
            return
        }
        val range = parseRange(exchange.requestHeaders.getFirst("Range"), size)
        val start = range?.first ?: 0L
        val end = range?.second ?: (size - 1)
        val length = end - start + 1

        exchange.responseHeaders.add("Content-Type", stream.mimeType)
        exchange.responseHeaders.add("Accept-Ranges", "bytes")
        if (range != null) {
            exchange.responseHeaders.add("Content-Range", "bytes $start-$end/$size")
        }
        if (exchange.requestMethod.equals("HEAD", ignoreCase = true)) {
            exchange.sendResponseHeaders(if (range != null) 206 else 200, -1)
            return
        }
        exchange.sendResponseHeaders(if (range != null) 206 else 200, length)

        exchange.responseBody.use { output ->
            var position = start
            while (position <= end && !stream.closed) {
                val toRead = minOf(CHUNK.toLong(), end - position + 1).toInt()
                val data = lockedRead(stream) { stream.source.read(position, toRead) }
                if (data.isEmpty()) break
                output.write(data)
                position += data.size
            }
            output.flush()
        }
    }

    private fun <T> lockedRead(stream: ActiveStream, block: suspend () -> T): T =
        runBlocking {
            stream.scope.async {
                stream.readLock.withLock { block() }
            }.await()
        }

    private fun parseRange(header: String?, size: Long): Pair<Long, Long>? {
        val value = header?.trim()?.takeIf { it.startsWith(PREFIX) } ?: return null
        val spec = value.removePrefix(PREFIX).split(",").first().trim()
        val dash = spec.indexOf('-')
        if (dash < 0) return null
        val startText = spec.take(dash)
        val endText = spec.substring(dash + 1)
        return when {
            startText.isEmpty() -> {
                val suffix = endText.toLongOrNull()?.takeIf { it > 0L } ?: return null
                (size - suffix).coerceAtLeast(0) to size - 1
            }

            else -> {
                val start = startText.toLongOrNull()?.takeIf { it >= 0L } ?: return null
                val end = endText.toLongOrNull()?.coerceAtMost(size - 1) ?: (size - 1)
                if (start > end) return null
                start to end
            }
        }
    }

    private companion object {
        const val LOOPBACK = "127.0.0.1"
        const val CONTEXT = "/stream"
        const val PREFIX = "bytes="
        const val CHUNK = 256 * 1024
        const val STREAM_THREADS = 8
        const val FALLBACK_MIME = "application/octet-stream"
        const val TAG = "MediaStreamServer"
    }
}
