package com.opencapture.pocketglance.ui

import android.app.Activity
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

/**
 * 监视直播时保持窗口常亮，并尽量切到显示器支持的最高刷新率。
 * Wi‑Fi `WIFI_MODE_FULL_LOW_LATENCY` 已由 PocketCameraSession 在进 SoftAP 时持有。
 */
@Composable
fun LivePerformanceGate(live: Boolean, immersive: Boolean) {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity, live) {
        val window = activity.window
        val previousModeId =
            if (Build.VERSION.SDK_INT >= 23) {
                window.attributes.preferredDisplayModeId
            } else {
                0
            }
        if (live) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            preferHighestRefreshRate(activity)
        }
        onDispose {
            if (live) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                if (Build.VERSION.SDK_INT >= 23) {
                    val attrs = window.attributes
                    attrs.preferredDisplayModeId = previousModeId
                    window.attributes = attrs
                }
            }
        }
    }
    DisposableEffect(activity, immersive) {
        val window = activity.window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val previousBehavior = controller.systemBarsBehavior
        if (immersive) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (immersive) {
                controller.show(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior = previousBehavior
            }
        }
    }
}

private fun preferHighestRefreshRate(activity: Activity) {
    if (Build.VERSION.SDK_INT < 23) return
    val display = activity.display ?: activity.windowManager.defaultDisplay
    val modes = display?.supportedModes ?: return
    val best = modes.maxByOrNull { it.refreshRate } ?: return
    val attrs = activity.window.attributes
    if (attrs.preferredDisplayModeId != best.modeId) {
        attrs.preferredDisplayModeId = best.modeId
        activity.window.attributes = attrs
    }
}
