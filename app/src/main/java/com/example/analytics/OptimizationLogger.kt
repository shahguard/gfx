package com.example.analytics

import android.util.Log

object OptimizationLogger {
    private const val TAG = "GfxOptimizer"

    fun logInfo(message: String) {
        Log.i(TAG, "[INFO] $message")
    }

    fun logError(message: String, throwable: Throwable? = null) {
        Log.e(TAG, "[ERROR] $message", throwable)
    }

    fun logDebug(message: String) {
        Log.d(TAG, "[DEBUG] $message")
    }
}
