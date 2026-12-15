package com.opencapture.pocketglance.connection

import com.opencapture.opencine.vocabulary.TrackingBox
import com.opencapture.pocketglance.monitor.PictureRotation

enum class FocusGesture { Tap, Track, Hold, Unlock, StopTracking }

enum class MonitorFocusLock { Native, SingleAf, PreviouslySingleAf }

data class MonitorFocus(
    val available: Boolean = false,
    val point: Pair<Float, Float>? = null,
    val lock: MonitorFocusLock? = null,
    val pending: Boolean = false,
    val trackBox: TrackingBox? = null,
    val tracking: Boolean = false,
    val notice: String? = null,
)

enum class ConnectionMode {
    Wireless,
    Wired,
}

/** What the next cold start should attempt. */
enum class StartupPreference {
    Wireless,
    Wired,
    Last,
}

enum class ConnectionPhase {
    Idle,
    Connecting,
    Live,
    Failed,
}

enum class PocketState(val label: String) {
    Unknown("未知"),
    Discovering("寻找中"),
    ConnectingBluetooth("连接蓝牙"),
    Waking("唤醒中"),
    Pairing("唤醒／配对中"),
    JoiningWifi("加入相机 Wi‑Fi"),
    OpeningLink("打开监视通道"),
    Awake("已唤醒"),
    Monitoring("监视中"),
    Recovering("恢复连接中"),
    NeedsRetry("等待手动重试"),
    TakenOver("相机被其他设备接管"),
    Failed("连接失败"),
}

data class FoundCameraRow(
    val id: String,
    val title: String,
)

/**
 * Live monitor chrome from OpenCine CameraStatus.
 * Defaults when wired or not yet reporting.
 */
data class MonitorChrome(
    val shootingModeLabel: String = "—",
    val formatChip: String = "—",
    val colorChip: String = "—",
    val isoChip: String = "—",
    val evChip: String = "—",
    val wbChip: String = "—",
    val supportsPreviewLut: Boolean = false,
    val isRecording: Boolean = false,
    val recordElapsedSec: Int = 0,
    val isPhoto: Boolean = false,
    val photoTimerRemainingSeconds: Int = 0,
)

data class ConnectionState(
    val mode: ConnectionMode? = null,
    val phase: ConnectionPhase = ConnectionPhase.Idle,
    val message: String = "",
    val cameraVertical: Boolean = false,
    val cameraPoseRotation: PictureRotation = PictureRotation.Upright,
    val pictureWidth: Int = 1280,
    val pictureHeight: Int = 720,
    val pictureReady: Boolean = false,
    val pocketState: PocketState = PocketState.Unknown,
    val foundCameras: List<FoundCameraRow> = emptyList(),
    val chrome: MonitorChrome = MonitorChrome(),
    val focus: MonitorFocus = MonitorFocus(),
    // Latest stream dimensions prepare GPU buffers; pictureWidth/Height follow presented frames.
    val sourceWidth: Int = pictureWidth,
    val sourceHeight: Int = pictureHeight,
    /** 失败后仍有暖目标，界面应显示「重试连接」而不是只写「即将自动重试」。 */
    val canManualRetry: Boolean = false,
)
