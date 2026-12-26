package com.vibeworld.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.vibeworld.app.R
import com.vibeworld.app.core.LocaleHelper
import com.vibeworld.app.ui.earnings.HostEarningsActivity
import com.vibeworld.app.ui.login.LoginActivity
import com.vibeworld.app.ui.wallet.WalletActivity

class AccountFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val scroll = ScrollView(ctx).apply { setBackgroundColor(ContextCompat.getColor(ctx, R.color.vw_bg)) }
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 48, 40, 40)
        }

        box.addView(TextView(ctx).apply {
            text = "${getString(R.string.app_name)} • ${getString(R.string.role_member)}"
            textSize = 22f
            setTextColor(ContextCompat.getColor(ctx, R.color.vw_teal_dark))
            setPadding(0, 0, 0, 32)
        })

        fun addBtn(label: String, tintRes: Int, action: () -> Unit) {
            box.addView(Button(ctx).apply {
                text = label
                setBackgroundColor(ContextCompat.getColor(ctx, tintRes))
                setTextColor(ContextCompat.getColor(ctx, android.R.color.white))
                val lp = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 20 }
                layoutParams = lp
                setOnClickListener { action() }
            })
        }

        addBtn(getString(R.string.my_wallet), R.color.vw_teal) {
            startActivity(Intent(ctx, WalletActivity::class.java))
        }
        addBtn(getString(R.string.host_earnings), R.color.vw_teal_dark) {
            startActivity(Intent(ctx, HostEarningsActivity::class.java))
        }
        addBtn("العربية (RTL)", R.color.vw_teal) { LocaleHelper.applyLanguage("ar") }
        addBtn("English (LTR)", R.color.vw_teal) { LocaleHelper.applyLanguage("en") }
        addBtn("Français (LTR)", R.color.vw_teal) { LocaleHelper.applyLanguage("fr") }
        addBtn(getString(R.string.sign_out), R.color.vw_coral) {
            startActivity(Intent(ctx, LoginActivity::class.java))
            requireActivity().finish()
        }

        scroll.addView(box)
        return scroll
    }
}
