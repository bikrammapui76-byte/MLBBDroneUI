package com.ollie.mlbbdroneui

import android.content.Context
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuHelper {
    const val SHIZUKU_PKG = "moe.shizuku.privileged.api"
    const val REQUEST_CODE = 4001

    fun isInstalled(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(SHIZUKU_PKG, 0); true
    } catch (_: Exception) { false }

    fun isBinderAlive(): Boolean = try { Shizuku.pingBinder() } catch (_: Throwable) { false }

    fun hasPermission(): Boolean = try {
        if (isBinderAlive()) Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED else false
    } catch (_: Throwable) { false }

    fun requestPermission() {
        if (!isBinderAlive() || Shizuku.isPreV11()) return
        try { Shizuku.requestPermission(REQUEST_CODE) } catch (_: Throwable) {}
    }

    fun isReady(context: Context): Boolean =
        isInstalled(context) && isBinderAlive() && hasPermission()

    fun statusText(context: Context): String = when {
        !isInstalled(context) -> "Sizuku not installed."
        !isBinderAlive() -> "Sizuku service not running. Open Sizuku app first."
        !hasPermission() -> "Sizuku permission not granted. Tap to request."
        else -> "Sizuku ready. Tap folder icon to paste files."
    }
}
