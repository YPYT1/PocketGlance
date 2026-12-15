package com.opencapture.pocketglance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.opencapture.pocketglance.connection.ConnectionMode
import com.opencapture.pocketglance.connection.ConnectionPhase
import com.opencapture.pocketglance.connection.ConnectionState
import com.opencapture.pocketglance.connection.FoundCameraRow
import com.opencapture.pocketglance.connection.PocketState
import com.opencapture.pocketglance.connection.StartupPreference
import com.opencapture.pocketglance.monitor.MonitorOrientation

@Composable
fun HomeScreen(
    connection: ConnectionState,
    permissionHint: String?,
    onConnectWireless: () -> Unit,
    onConnectWired: () -> Unit,
    wiredCameraPermissionHint: String? = null,
    onPickCamera: (String) -> Unit,
    onDisconnect: () -> Unit,
    onRetryRecovery: () -> Unit,
    onOpenMonitor: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestPermission: () -> Unit,
    startup: StartupPreference,
    onStartup: (StartupPreference) -> Unit,
    monitorOrientation: MonitorOrientation,
    onMonitorOrientation: (MonitorOrientation) -> Unit,
) {
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .background(GlanceColors.canvas)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        // 平板一律左右分栏（本机竖屏约 787dp，旧门槛 840 会整栏空白）。
        val twoColumns = tablet
        Column(
            modifier =
                Modifier
                    .widthIn(max = if (twoColumns) 1280.dp else 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (connection.phase == ConnectionPhase.Live) MonitorBackButton(onOpenMonitor)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Pocket 监视器", style = MaterialTheme.typography.displayLarge)
                    Text(
                        "连接相机 · 实时监视",
                        style = MaterialTheme.typography.bodyLarge,
                        color = GlanceColors.inkMuted,
                    )
                }
                // 诊断日志只在独立设置页；平板首页右侧只保留显示／连接偏好。
                TextButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = GlanceColors.azure, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(7.dp))
                    Text("设置", color = GlanceColors.azure)
                }
            }

            val statusPanel: @Composable () -> Unit = {
                StatusPanel(
                    connection = connection,
                    permissionHint = permissionHint,
                    onPickCamera = onPickCamera,
                    onDisconnect = onDisconnect,
                    onRetryRecovery = onRetryRecovery,
                    onConnectWired = onConnectWired,
                    onRequestPermission = onRequestPermission,
                )
            }

            val connectPanel: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    wiredCameraPermissionHint?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = GlanceColors.coral)
                    }
                    Text("现在连接", style = MaterialTheme.typography.titleLarge)
                    ConnectTile(
                        title = "无线连接",
                        subtitle = "蓝牙配对后加入相机热点",
                        accent = GlanceColors.pear,
                        icon = Icons.Default.Wifi,
                        onClick = onConnectWireless,
                    )
                    ConnectTile(
                        title = "有线连接",
                        subtitle = "Pocket 选择「网络摄像头」(2秒)，再用 USB/OTG 连接",
                        accent = GlanceColors.azure,
                        icon = Icons.Default.Cable,
                        onClick = onConnectWired,
                    )
                }
            }

            val settingsPanel: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("常用设置", style = MaterialTheme.typography.titleLarge)
                    SettingsContent(
                        startup = startup,
                        onStartup = onStartup,
                        monitorOrientation = monitorOrientation,
                        onMonitorOrientation = onMonitorOrientation,
                        showDiagnostics = false,
                        showAbout = false,
                    )
                    Text(
                        "版本与诊断日志请点右上角「设置」",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlanceColors.inkMuted,
                    )
                }
            }

            if (twoColumns) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        connectPanel()
                        statusPanel()
                    }
                    Column(Modifier.weight(1f)) { settingsPanel() }
                }
            } else {
                statusPanel()
                connectPanel()
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatusPanel(
    connection: ConnectionState,
    permissionHint: String?,
    onPickCamera: (String) -> Unit,
    onDisconnect: () -> Unit,
    onRetryRecovery: () -> Unit,
    onConnectWired: () -> Unit,
    onRequestPermission: () -> Unit,
) {
    val show =
        permissionHint != null ||
            connection.phase != ConnectionPhase.Idle ||
            connection.message.isNotBlank()
    if (!show) return

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(GlanceColors.surface)
                .border(1.dp, GlanceColors.hairline, RoundedCornerShape(20.dp))
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (permissionHint != null) {
            Text(permissionHint, style = MaterialTheme.typography.bodyLarge)
            Button(
                onClick = onRequestPermission,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = GlanceColors.coral,
                        contentColor = GlanceColors.surface,
                    ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("授予附近设备权限")
            }
        }

        if (connection.mode == ConnectionMode.Wireless || connection.mode == ConnectionMode.Wired) {
            Text("Pocket 状态：${connection.pocketState.label}", style = MaterialTheme.typography.labelLarge)
        }

        when (connection.phase) {
            ConnectionPhase.Connecting -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(
                        color = GlanceColors.azure,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(connection.message, style = MaterialTheme.typography.bodyLarge)
                }
                FoundList(connection.foundCameras, onPickCamera)
                TextButton(onClick = onDisconnect) {
                    Text("取消", color = GlanceColors.coral)
                }
            }
            ConnectionPhase.Live -> {
                Text(connection.message.ifBlank { "已连接" }, style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDisconnect) {
                        Text("断开", color = GlanceColors.coral)
                    }
                }
                if (connection.mode == ConnectionMode.Wired) {
                    Text("有线模式只显示 UVC 画面。对焦、参数控制和相册请改用无线连接。", style = MaterialTheme.typography.bodySmall)
                }
                if (connection.mode == ConnectionMode.Wireless &&
                    (connection.canManualRetry ||
                        connection.pocketState == PocketState.NeedsRetry ||
                        connection.pocketState == PocketState.TakenOver)
                ) {
                    TextButton(onClick = onRetryRecovery) { Text("重试连接") }
                }
            }
            ConnectionPhase.Failed -> {
                Text(connection.message, style = MaterialTheme.typography.bodyLarge, color = GlanceColors.coral)
                if (connection.mode == ConnectionMode.Wired) {
                    TextButton(onClick = onConnectWired) { Text("重试 UVC 连接") }
                }
                if (connection.mode == ConnectionMode.Wireless &&
                    (connection.canManualRetry || connection.pocketState == PocketState.NeedsRetry)
                ) {
                    TextButton(onClick = onRetryRecovery) { Text("重试连接") }
                }
                TextButton(onClick = onDisconnect) {
                    Text("返回")
                }
            }
            ConnectionPhase.Idle -> Unit
        }
    }
}

@Composable
private fun FoundList(cameras: List<FoundCameraRow>, onPick: (String) -> Unit) {
    if (cameras.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("发现的相机", style = MaterialTheme.typography.labelLarge)
        cameras.forEach { cam ->
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlanceColors.canvas)
                        .clickable { onPick(cam.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(cam.title, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ConnectTile(
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(GlanceColors.surface)
                .border(1.dp, GlanceColors.hairline, RoundedCornerShape(22.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(accent), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = if (accent == GlanceColors.pear) GlanceColors.ink else GlanceColors.surface)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = GlanceColors.ink)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
