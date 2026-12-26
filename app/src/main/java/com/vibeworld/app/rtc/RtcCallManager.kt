package com.vibeworld.app.rtc

/**
 * Isolated RTC layer so ZEGOCLOUD (or Agora) can be plugged in or replaced
 * without modifying any Activity or UI screen.
 * NOTE: Tokens MUST be generated server-side inside Firebase Cloud Functions.
 */
interface RtcCallManager {
    fun joinOneOnOneCall(roomId: String, token: String, isVideo: Boolean)
    fun leaveCall()
    fun setMicMuted(muted: Boolean)
    fun setCameraEnabled(enabled: Boolean)
}

class DemoRtcCallManager : RtcCallManager {
    override fun joinOneOnOneCall(roomId: String, token: String, isVideo: Boolean) {
        // Plug in ZEGOCLOUD SDK here once keys & Cloud Function token endpoint are ready
    }

    override fun leaveCall() {}
    override fun setMicMuted(muted: Boolean) {}
    override fun setCameraEnabled(enabled: Boolean) {}
}
