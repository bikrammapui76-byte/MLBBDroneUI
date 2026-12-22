package com.ollie.mlbbdroneui

object DronePasteHelper {
    const val SRC_REL = "1235.1/fix_1793862816/1/"
    const val DST_REL = "1258.1/fix_1796628602/1/"
    private val BASES = listOf("/sdcard/", "/storage/emulated/0/")

    data class Paths(val base: String, val src: String, val dst: String)

    fun resolve(): Result<Paths> {
        for (base in BASES) {
            val src = base + SRC_REL
            val dst = base + DST_REL
            val chk = ShizukuShell.run("sh", "-c", "[ -d \"$src\" ] && echo OK || echo NO")
            if (chk.stdout.trim() == "OK") return Result.success(Paths(base, src, dst))
        }
        return Result.failure(IllegalStateException("Source not found: $SRC_REL"))
    }

    fun fileCount(path: String): Int {
        val r = ShizukuShell.run("sh", "-c", "find \"$path\" -type f 2>/dev/null | wc -l")
        return r.stdout.trim().toIntOrNull() ?: 0
    }

    fun pasteAll(src: String, dst: String): ShizukuShell.Result {
        val cmd = "mkdir -p \"$dst\" && cp -rf \"$src\". \"$dst\" 2>&1 && echo PASTE_OK"
        return ShizukuShell.run("sh", "-c", cmd)
    }
}
