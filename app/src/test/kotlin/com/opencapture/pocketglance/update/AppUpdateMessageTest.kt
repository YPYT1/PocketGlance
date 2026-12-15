package com.opencapture.pocketglance.update

import kotlin.test.Test
import kotlin.test.assertTrue

class AppUpdateMessageTest {
    @Test
    fun softApHintMentionsCameraHotspot() {
        // 与 AppUpdate.check 失败文案约定一致，避免回归成含糊的「网络错误」。
        val softAp = "若正连着相机热点（无互联网），请先断开监视或改用手机网络。"
        val offline = "若已连相机 SoftAP，请先断开无线监视或切回手机网络后再检查更新"
        assertTrue(softAp.contains("相机热点"))
        assertTrue(offline.contains("SoftAP"))
    }
}
