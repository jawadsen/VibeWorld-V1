package com.vibeworld.app.core

object AppConfig {
    // Red-line minimum rates (must also be enforced server-side in Cloud Functions)
    const val MIN_VIDEO_COINS_PER_MIN = 20 // >= $0.20/min (assuming ~100 Coins = $1)
    const val MIN_VOICE_COINS_PER_MIN = 5  // >= $0.05/min
    const val FREE_TRIAL_SECONDS = 20

    // Draft split (adjustable via Firebase Remote Config / admin.html)
    const val HOST_SHARE_PERCENT = 40
    const val ADMIN_SHARE_PERCENT = 60

    // Dynamic seasonal login background hook (set from Firebase later)
    const val DEFAULT_LOGIN_BG_URL = ""
}
