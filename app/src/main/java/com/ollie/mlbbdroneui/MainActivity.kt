package com.ollie.mlbbdroneui

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private lateinit var tvSizukuStatus: TextView
    private lateinit var slideToOpen: SlideToOpenView

    private val mlbbPackages = listOf(
        "com.mobilelegends.mi", "com.mobilelegends.moonton", "com.vng.mlbbvn"
    )

    private val binderReceived = Shizuku.OnBinderReceivedListener { refreshShizuku() }
    private val binderDead = Shizuku.OnBinderDeadListener { refreshShizuku() }
    private val permissionResult =
        Shizuku.OnRequestPermissionResultListener { code, _ ->
            if (code == ShizukuHelper.REQUEST_CODE) refreshShizuku()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSizukuStatus = findViewById(R.id.tvSizukuStatus)
        slideToOpen = findViewById(R.id.slideToOpen)

        setupDroneCards()
        setupSizukuCard()
        setupStopButton()
        slideToOpen.onSlideComplete = { launchMobileLegends() }

        registerShizukuSafely()
        refreshShizuku()
    }

    private fun registerShizukuSafely() {
        if (!ShizukuHelper.isInstalled(this)) return
        try {
            Shizuku.addBinderReceivedListenerSticky(binderReceived)
            Shizuku.addBinderDeadListener(binderDead)
            Shizuku.addRequestPermissionResultListener(permissionResult)
        } catch (_: Throwable) {}
    }

    private fun setupDroneCards() {
        val cards = listOf(
            R.id.cardDroneX1 to R.id.tvDroneX1, R.id.cardDroneX2 to R.id.tvDroneX2,
            R.id.cardDroneX3 to R.id.tvDroneX3, R.id.cardDroneX4 to R.id.tvDroneX4
        )
        for ((cardId, statusId) in cards) {
            val card = findViewById<LinearLayout>(cardId)
            val status = findViewById<TextView>(statusId)
            card.isSelected = false
            card.setOnClickListener {
                val on = !card.isSelected
                card.isSelected = on
                status.text = if (on) "Active" else "Ready"
                status.setTextColor(if (on) 0xFFFFFFFF.toInt() else 0xFF39FF88.toInt())
            }
        }
    }

    private fun setupSizukuCard() {
        findViewById<ImageView>(R.id.btnPaste4x).setOnClickListener {
            if (!ShizukuHelper.isReady(this)) {
                refreshShizuku()
                if (ShizukuHelper.isBinderAlive() && !ShizukuHelper.hasPermission())
                    ShizukuHelper.requestPermission()
                else Toast.makeText(this, ShizukuHelper.statusText(this), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            pasteDroneFiles()
        }
    }

    private fun setupStopButton() {
        findViewById<LinearLayout>(R.id.btnStopDrone).setOnClickListener {
            val cards = listOf(
                R.id.cardDroneX1 to R.id.tvDroneX1, R.id.cardDroneX2 to R.id.tvDroneX2,
                R.id.cardDroneX3 to R.id.tvDroneX3, R.id.cardDroneX4 to R.id.tvDroneX4
            )
            for ((c, s) in cards) {
                findViewById<LinearLayout>(c).isSelected = false
                val st = findViewById<TextView>(s)
                st.text = "Ready"
                st.setTextColor(0xFF39FF88.toInt())
            }
            tvSizukuStatus.text = "Drone stopped. All cards reset."
        }
    }

    private fun refreshShizuku() {
        tvSizukuStatus.text = ShizukuHelper.statusText(this)
    }

    private fun pasteDroneFiles() {
        tvSizukuStatus.text = "Resolving source and destination…"
        Thread {
            val r = DronePasteHelper.resolve()
            if (r.isFailure) {
                runOnUiThread { tvSizukuStatus.text = "ERROR: ${r.exceptionOrNull()?.message}" }
                return@Thread
            }
            val p = r.getOrThrow()
            val res = DronePasteHelper.pasteAll(p.src, p.dst)
            runOnUiThread {
                tvSizukuStatus.text =
                    if (res.stdout.contains("PASTE_OK")) "PASTE OK\nSRC: ${p.src}\nDST: ${p.dst}"
                    else "PASTE ERROR\n${res.stderr}"
            }
        }.start()
    }

    private fun launchMobileLegends() {
        for (pkg in mlbbPackages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent); return
            }
        }
        Toast.makeText(this, "Mobile Legends: Bang Bang is not installed", Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        try {
            Shizuku.removeBinderReceivedListener(binderReceived)
            Shizuku.removeBinderDeadListener(binderDead)
            Shizuku.removeRequestPermissionResultListener(permissionResult)
        } catch (_: Throwable) {}
        super.onDestroy()
    }
}
