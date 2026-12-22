package com.ollie.mlbbdroneui

import android.os.ParcelFileDescriptor
import rikka.shizuku.Shizuku

object ShizukuShell {
    data class Result(val exitCode: Int, val stdout: String, val stderr: String) {
        val ok get() = exitCode == 0
    }

    fun run(vararg command: String): Result {
        var out: ParcelFileDescriptor? = null
        var err: ParcelFileDescriptor? = null
        try {
            val process = Shizuku.newProcess(command, null, null)
            out = ParcelFileDescriptor.dup(process.inputStream)
            err = ParcelFileDescriptor.dup(process.errorStream)
            val so = ParcelFileDescriptor.AutoCloseInputStream(out).bufferedReader().use { it.readText() }
            val se = ParcelFileDescriptor.AutoCloseInputStream(err).bufferedReader().use { it.readText() }
            val exit = process.waitFor()
            return Result(exit, so.trim(), se.trim())
        } catch (e: Throwable) {
            return Result(-1, "", e.message ?: e.javaClass.simpleName)
        } finally {
            try { out?.close() } catch (_: Throwable) {}
            try { err?.close() } catch (_: Throwable) {}
        }
    }
}
