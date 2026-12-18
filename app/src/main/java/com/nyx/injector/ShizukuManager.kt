package com.nyx.injector

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader

object ShizukuManager {

    private const val REQ_CODE = 4242
    @Volatile var granted: Boolean = false
        private set

    fun init(onReady: (Boolean) -> Unit) {
        val listener = Shizuku.OnRequestPermissionResultListener { _, result ->
            granted = result == PackageManager.PERMISSION_GRANTED
            onReady(granted)
        }
        Shizuku.addRequestPermissionResultListener(listener)
        Shizuku.addBinderReceivedListenerSticky {
            if (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                granted = true
                onReady(true)
            } else {
                Shizuku.requestPermission(REQ_CODE)
            }
        }
    }

    fun ping(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Throwable) { false }

    fun shell(cmd: String): String {
        if (!granted) return "shizuku_not_granted"
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val p = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
            val out = p.inputStream.bufferedReader().use(BufferedReader::readText)
            val err = p.errorStream.bufferedReader().use(BufferedReader::readText)
            p.waitFor()
            (out + err).trim()
        } catch (e: Throwable) {
            "shizuku_err: ${e.message}"
        }
    }

    fun shellAsync(cmd: String, cb: (String) -> Unit) {
        Thread { cb(shell(cmd)) }.start()
    }
}
