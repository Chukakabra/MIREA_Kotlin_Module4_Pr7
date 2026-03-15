package com.example.module4_7

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*

class RandomNumberService : Service() {

    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var listeners = mutableListOf<NumberUpdateListener>()
    private var currentNumber = 0
    private var isGenerating = false

    interface NumberUpdateListener {
        fun onNumberUpdated(number: Int)
    }

    inner class LocalBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    override fun onCreate() {
        super.onCreate()
        startGenerating()
    }

    private fun startGenerating() {
        if (isGenerating) return
        isGenerating = true

        serviceScope.launch {
            while (isGenerating) {
                delay(1000)
                currentNumber = (0..100).random()

                listeners.forEach { it.onNumberUpdated(currentNumber) }
            }
        }
    }

    fun subscribe(listener: NumberUpdateListener) {
        listeners.add(listener)
        listener.onNumberUpdated(currentNumber)
    }

    fun unsubscribe(listener: NumberUpdateListener) {
        listeners.remove(listener)
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onUnbind(intent: Intent?): Boolean {
        if (listeners.isEmpty()) {
            isGenerating = false
        }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        isGenerating = false
        serviceScope.cancel()
        listeners.clear()
    }
}