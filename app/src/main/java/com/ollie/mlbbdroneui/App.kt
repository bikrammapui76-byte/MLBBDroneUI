package com.ollie.mlbbdroneui

import android.app.Application
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val text = "CRASH ON THREAD ${thread.name}\n\n${sw}"
                val dir = getExternalFilesDir(null) ?: filesDir
                File(dir, "crash.txt").writeText(text)
                File("/sdcard/MLBBDroneUI_crash.txt").writeText(text)
            } catch (_: Throwable) {}
            previous?.uncaughtException(thread, throwable)
        }
    }
}
