package com.winlator.cmod.ui

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.view.Window
import android.view.WindowManager
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.winlator.cmod.OnboardingActivity
import com.winlator.cmod.gog.GogSettingsActivity
import com.winlator.cmod.steam.StoreSettingsActivity
import com.winlator.cmod.steam.StoresActivity
import com.winlator.cmod.stores.StoreSettingsScreen
import com.winlator.cmod.ui.settings.GpuTestsActivity
import com.winlator.cmod.ui.settings.WinlatorLabsActivity

object PortraitSystemBars {
    @JvmStatic
    fun fullImmersive(context: Context?): Boolean {
        var c = context
        while (c is ContextWrapper) {
            if (c is StoresActivity || c is OnboardingActivity || c is WinlatorLabsActivity || c is GpuTestsActivity ||
                c is StoreSettingsScreen || c is StoreSettingsActivity || c is GogSettingsActivity) return true
            c = c.baseContext
        }
        return false
    }

    @JvmStatic
    fun isPortrait(window: Window?): Boolean =
        window != null && window.context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE &&
            !fullImmersive(window.context)

    @JvmStatic
    fun applyIfPortrait(window: Window?, keepFullscreen: Boolean = false): Boolean {
        if (window == null || !isPortrait(window)) return false
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (keepFullscreen && window.attributes.flags and WindowManager.LayoutParams.FLAG_FULLSCREEN != 0) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
            controller.hide(WindowInsetsCompat.Type.navigationBars())
        }
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        return true
    }

    @JvmStatic
    fun reapplyLater(window: Window?) {
        if (window == null) return
        val decor = window.decorView
        decor.post { applyIfPortrait(window) }
        decor.postDelayed({ applyIfPortrait(window) }, 120)
        decor.postDelayed({ applyIfPortrait(window) }, 400)
    }

    @JvmStatic
    fun applyAfterShow(window: Window?) {
        if (window == null) return
        window.decorView.post { applyIfPortrait(window, true) }
    }
}
