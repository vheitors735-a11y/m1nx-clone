package com.nyx.injector

import java.io.BufferedInputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

class ProxyServer(private val port: Int = 8080) {

    @Volatile private var server: ServerSocket? = null
    @Volatile var running: Boolean = false
        private set

    fun start(onLog: (String) -> Unit) {
        if (running) return
        running = true
        thread(isDaemon = true, name = "nyx-proxy") {
            try {
                val s = ServerSocket(port)
                server = s
                onLog("proxy ouvindo 127.0.0.1:$port")
                while (running) {
                    val client = s.accept()
                    handle(client, onLog)
                }
            } catch (e: Exception) {
                onLog("proxy erro: ${e.message}")
                running = false
            }
        }
    }

    private fun handle(c: Socket, onLog: (String) -> Unit) {
        thread(isDaemon = true) {
            try {
                val inp = BufferedInputStream(c.getInputStream())
                val out: OutputStream = c.getOutputStream()
                val header = buildString {
                    var b: Int
                    while (true) {
                        b = inp.read()
                        if (b == -1) break
                        append(b.toChar())
                        if (endsWith("\r\n\r\n")) break
                    }
                }
                val first = header.lineSequence().firstOrNull() ?: return@thread
                onLog("req: ${first.take(60)}")
                val resp = "HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\nOK"
                out.write(resp.toByteArray())
                out.flush()
                c.close()
            } catch (_: Throwable) {}
        }
    }

    fun stop() {
        running = false
        runCatching { server?.close() }
        server = null
    }
}
