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
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.vibeworld.app.R
import com.vibeworld.app.core.LocaleHelper
import com.vibeworld.app.data.repository.AuthRepository
import com.vibeworld.app.data.repository.UserRepository
import com.vibeworld.app.ui.earnings.HostEarningsActivity
import com.vibeworld.app.ui.login.LoginActivity
import com.vibeworld.app.ui.wallet.WalletActivity
import kotlinx.coroutines.launch

class AccountFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val scroll = ScrollView(ctx).apply { setBackgroundColor(ContextCompat.getColor(ctx, R.color.vw_bg)) }
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 48, 40, 40)
        }

        val tvHeader = TextView(ctx).apply {
            val user = AuthRepository.currentUser
            text = if (user != null) {
                "${user.displayName ?: getString(R.string.app_name)}\n${user.email.orEmpty()}"
            } else {
                "${getString(R.string.app_name)} • ${getString(R.string.role_member)}"
            }
            textSize = 20f
            setTextColor(ContextCompat.getColor(ctx, R.color.vw_teal_dark))
            setPadding(0, 0, 0, 32)
        }
        box.addView(tvHeader)

        val uid = AuthRepository.currentUid
        if (uid != null) {
            viewLifecycleOwner.lifecycleScope.launch {
                val u = UserRepository.getUser(uid).getOrNull() ?: return@launch
                tvHeader.text = "${u.name.ifBlank { getString(R.string.app_name) }}\n${u.email}\n🪙 %,d".format(u.coinsBalance)
            }
        }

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
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
            val googleClient = GoogleSignIn.getClient(ctx, gso)
            AuthRepository.signOut()
            googleClient.signOut().addOnCompleteListener {
                val intent = Intent(ctx, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
        }

        scroll.addView(box)
        return scroll
    }
}
