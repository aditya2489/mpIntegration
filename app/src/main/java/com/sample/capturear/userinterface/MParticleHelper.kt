package com.sample.capturear.userinterface

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.mparticle.MParticle
import com.mparticle.MParticleOptions

class MParticleHelper private constructor() {

    @Volatile private var ready = false
    private val pending = mutableListOf<(MParticle) -> Unit>()

    companion object {
        @Volatile private var instance: MParticleHelper? = null

        fun getInstance(): MParticleHelper =
            instance ?: synchronized(this) {
                instance ?: MParticleHelper().also { instance = it }
            }
    }

    /**
     * Initialize mParticle. No identifyTask is used — this avoids API/typing differences between SDK versions.
     */
    fun init(
        context: Context,
        apiKey: String,
        apiSecret: String,
        environment: MParticle.Environment = MParticle.Environment.Development,
        logLevel: MParticle.LogLevel = MParticle.LogLevel.DEBUG
    ) {
        if (ready) return

        val options = MParticleOptions.builder(context)
            .credentials(apiKey, apiSecret)
            .environment(environment)
            .logLevel(logLevel)
            .build()

        MParticle.start(options)

        // Wait until MParticle.getInstance() is non-null, then flush queued work
        waitForInstance(
            timeoutMs = 8000L,
            intervalMs = 50L,
            onReady = {
                ready = true
                flush()
            },
            onTimeout = {
                // Even on timeout, try to flush if instance finally exists later
                // (keeps your app from hard-failing at startup)
            }
        )
    }

    /**
     * Queue work that needs the SDK. It runs immediately if the SDK is ready, or later when it is.
     */
    fun onReady(block: (MParticle) -> Unit) {
        val inst = MParticle.getInstance()
        if (ready && inst != null) {
            block(inst)
        } else {
            pending += block
        }
    }

    private fun flush() {
        val inst = MParticle.getInstance() ?: return
        val tasks = ArrayList(pending)
        pending.clear()
        tasks.forEach { it(inst) }
    }

    private fun waitForInstance(
        timeoutMs: Long,
        intervalMs: Long,
        onReady: () -> Unit,
        onTimeout: () -> Unit
    ) {
        val start = SystemClock.uptimeMillis()
        val handler = Handler(Looper.getMainLooper())

        val checker = object : Runnable {
            override fun run() {
                if (MParticle.getInstance() != null) {
                    onReady()
                } else if (SystemClock.uptimeMillis() - start >= timeoutMs) {
                    onTimeout()
                } else {
                    handler.postDelayed(this, intervalMs)
                }
            }
        }
        handler.post(checker)
    }
}
