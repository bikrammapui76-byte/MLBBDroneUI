package com.ollie.mlbbdroneui

import android.app.Service
import android.content.Intent
import android.os.IBinder

class ShellService : Service() {

    private val stub = object : IShellService.Stub() {
        override fun exec(command: String): String {
            return try {
                val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
                val out = p.inputStream.bufferedReader().readText()
                val err = p.errorStream.bufferedReader().readText()
                p.waitFor()
                if (err.isNotBlank()) "STDERR: $err\n$out" else out
            } catch (e: Throwable) {
                "ERROR: ${e.message}"
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = stub
}
