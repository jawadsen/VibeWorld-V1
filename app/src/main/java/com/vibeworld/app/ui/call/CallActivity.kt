package com.vibeworld.app.ui.call

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.vibeworld.app.R
import com.vibeworld.app.core.AppConfig
import com.vibeworld.app.core.DeviceGuard
import com.vibeworld.app.databinding.ActivityCallBinding
import com.vibeworld.app.rtc.DemoRtcCallManager
import com.vibeworld.app.ui.wallet.WalletActivity

class CallActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCallBinding
    private val rtcManager = DemoRtcCallManager()
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val isVideo = intent.getBooleanExtra("is_video", true)

        // Anti-abuse check for 20s free trial (server-side check added with Firebase Cloud Functions)
        if (DeviceGuard.isVpnActive(this)) {
            Toast.makeText(this, getString(R.string.vpn_blocked), Toast.LENGTH_LONG).show()
            finish()
            return
        }

        if (DeviceGuard.isLocalTrialUsed(this)) {
            Toast.makeText(this, getString(R.string.trial_used), Toast.LENGTH_LONG).show()
            startActivity(Intent(this, WalletActivity::class.java))
            finish()
            return
        }

        DeviceGuard.markLocalTrialUsed(this)
        rtcManager.joinOneOnOneCall(roomId = "demo_room", token = "", isVideo = isVideo)

        timer = object : CountDownTimer(AppConfig.FREE_TRIAL_SECONDS * 1000L, 1000L) {
            override fun onTick(ms: Long) {
                val sec = (ms / 1000L).toInt()
                binding.tvCallTimer.text = "00:%02d".format(sec)
            }

            override fun onFinish() {
                rtcManager.leaveCall()
                Toast.makeText(this@CallActivity, getString(R.string.recharge_needed), Toast.LENGTH_LONG).show()
                startActivity(Intent(this@CallActivity, WalletActivity::class.java))
                finish()
            }
        }.start()

        binding.btnEndCall.setOnClickListener {
            rtcManager.leaveCall()
            finish()
        }
    }

    override fun onDestroy() {
        timer?.cancel()
        rtcManager.leaveCall()
        super.onDestroy()
    }
}
