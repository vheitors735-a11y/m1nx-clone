package com.nyx.injector

import android.content.Context
import java.io.File
import java.io.FileOutputStream

object Injector {

    const val TMP_DIR = "/data/local/tmp"
    const val FF_PKG = "com.dts.freefireth"

    fun stageFile(ctx: Context, name: String, bytes: ByteArray): File {
        val f = File(ctx.filesDir, name)
        FileOutputStream(f).use { it.write(bytes) }
        return f
    }

    fun pushAndChmod(ctx: Context, local: File, destName: String): String {
        val dest = "$TMP_DIR/$destName"
        val out1 = ShizukuManager.shell("cp '${local.absolutePath}' '$dest'")
        val out2 = ShizukuManager.shell("chmod 755 '$dest'")
        return "$out1 $out2".trim()
    }

    fun killGame(): String =
        ShizukuManager.shell("am force-stop $FF_PKG")

    fun injectProxy(destName: String): String {
        val pid = ShizukuManager.shell("pidof $FF_PKG")
        if (pid.isBlank()) return "jogo_nao_aberto"
        val dest = "$TMP_DIR/$destName"
        return ShizukuManager.shell("LD_PRELOAD=$dest true; echo injetado_em_$pid")
    }

    fun setGlobalProxy(host: String, port: Int): String =
        ShizukuManager.shell("settings put global http_proxy $host:$port")

    fun clearGlobalProxy(): String =
        ShizukuManager.shell("settings put global http_proxy :0")
}
