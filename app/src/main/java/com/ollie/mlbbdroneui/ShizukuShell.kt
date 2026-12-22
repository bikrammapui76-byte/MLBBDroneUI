package com.ollie.mlbbdroneui

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import rikka.shizuku.Shizuku

object ShizukuShell {

    data class Result(val exitCode: Int, val stdout: String, val stderr: String) {
        val ok get() = exitCode == 0
    }

    @Volatile private var service: IShellService? = null
    @Volatile private var bound: Boolean = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = IShellService.Stub.asInterface(binder)
            bound = true
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            bound = false
        }
    }

    private val args = Shizuku.UserServiceArgs(
        ComponentName("com.ollie.mlbbdroneui", ShellService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("shell")
        .debuggable(false)
        .version(1)

    @Synchronized
    fun bind() {
        if (bound && service != null) return
        try {
            Shizuku.bindUserService(args, connection)
        } catch (_: Throwable) {}
    }

    @Synchronized
    fun unbind() {
        try {
            Shizuku.unbindUserService(args, connection, true)
        } catch (_: Throwable) {}
        bound = false
        service = null
    }

    private fun ensureBound(timeoutMs: Long = 3000): IShellService? {
        service?.let { return it }
        bind()
        val deadline = System.currentTimeMillis() + timeoutMs
        while (service == null && System.currentTimeMillis() < deadline) {
            try { Thread.sleep(50) } catch (_: InterruptedException) { break }
        }
        return service
    }

    fun run(vararg command: String): Result {
        val svc = ensureBound()
            ?: return Result(-1, "", "Shizuku shell service not bound (bind/UserService failed)")
        val actual = if (command.size >= 3 && command[0] == "sh" && command[1] == "-c") {
            command[2]
        } else {
            command.joinToString(" ")
        }
        return try {
            val out = svc.exec(actual) ?: ""
            val hasErr = out.startsWith("ERROR:") || out.startsWith("STDERR:")
            Result(if (hasErr) 1 else 0, out.trim(), if (hasErr) out.trim() else "")
        } catch (e: Throwable) {
            Result(-1, "", e.message ?: e.javaClass.simpleName)
        }
    }
}
