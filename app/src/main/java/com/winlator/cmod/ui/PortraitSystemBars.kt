package com.winlator.cmod.ui

import android.content.res.Configuration
import android.view.Window
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

object PortraitSystemBars {
    @JvmStatic
    fun isPortrait(window: Window?): Boolean =
        window != null && window.context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE

    @JvmStatic
    fun applyIfPortrait(window: Window?): Boolean {
        if (window == null || !isPortrait(window)) return false
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.statusBars())
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        return true
    }

    @JvmStatic
    fun applyAfterShow(window: Window?) {
        if (window == null) return
        window.decorView.post { applyIfPortrait(window) }
    }
}
