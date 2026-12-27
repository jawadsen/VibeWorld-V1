package com.vibeworld.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.vibeworld.app.R
import com.vibeworld.app.core.LocaleHelper
import com.vibeworld.app.data.model.HostModel
import com.vibeworld.app.data.model.UserModel
import com.vibeworld.app.data.repository.AuthRepository
import com.vibeworld.app.data.repository.HostRepository
import com.vibeworld.app.data.repository.UserRepository
import com.vibeworld.app.ui.earnings.HostEarningsActivity
import com.vibeworld.app.ui.login.LoginActivity
import com.vibeworld.app.ui.wallet.WalletActivity
import kotlinx.coroutines.launch

class AccountFragment : Fragment() {
    private var currentUserModel: UserModel? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val scroll = ScrollView(ctx).apply { setBackgroundColor(ContextCompat.getColor(ctx, R.color.vw_bg)) }
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(40, 56, 40, 40)
        }

        val ivAvatar = ImageView(ctx).apply {
            val size = (104 * resources.displayMetrics.density).toInt()
            layoutParams = LinearLayout.LayoutParams(size, size).apply { bottomMargin = 20 }
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(R.drawable.avatar_male)
            val googlePhoto = AuthRepository.currentUser?.photoUrl?.toString()
            if (!googlePhoto.isNullOrBlank()) {
                load(googlePhoto) {
                    crossfade(true)
                    transformations(CircleCropTransformation())
                }
            }
        }
        box.addView(ivAvatar)

        val tvHeader = TextView(ctx).apply {
            val user = AuthRepository.currentUser
            text = if (user != null) {
                "${user.displayName ?: getString(R.string.app_name)}\n${user.email.orEmpty()}"
            } else {
                "${getString(R.string.app_name)} • ${getString(R.string.role_member)}"
            }
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(ctx, R.color.vw_teal_dark))
            setPadding(0, 0, 0, 32)
        }
        box.addView(tvHeader)

        val uid = AuthRepository.currentUid
        if (uid != null) {
            viewLifecycleOwner.lifecycleScope.launch {
                val u = UserRepository.getUser(uid).getOrNull() ?: return@launch
                currentUserModel = u
                if (u.photoUrl.isNotBlank()) {
                    ivAvatar.load(u.photoUrl) {
                        crossfade(true)
                        transformations(CircleCropTransformation())
                    }
                } else if (u.gender == "female") {
                    ivAvatar.setImageResource(R.drawable.avatar_female)
                }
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
        addBtn("تقديم طلب للعمل كمضيف/ة", R.color.vw_teal_dark) {
            showHostRequestDialog()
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

    private fun showHostRequestDialog() {
        val ctx = requireContext()
        val user = currentUserModel
        val uid = AuthRepository.currentUid
        if (uid.isNullOrBlank()) return

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etCountry = EditText(ctx).apply {
            hint = "البلد (مثال: المغرب)"
            setText(user?.country.orEmpty())
        }
        val etLanguages = EditText(ctx).apply { hint = "اللغات (مثال: العربية، الفرنسية)" }
        val etJob = EditText(ctx).apply { hint = "المهنة أو التخصص" }
        val etBio = EditText(ctx).apply { hint = "نبذة مختصرة عنك" }

        container.addView(etCountry)
        container.addView(etLanguages)
        container.addView(etJob)
        container.addView(etBio)

        AlertDialog.Builder(ctx)
            .setTitle("تقديم طلب كمضيف/ة")
            .setView(container)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("إرسال الطلب") { _, _ ->
                val host = HostModel(
                    uid = uid,
                    name = user?.name ?: AuthRepository.currentUser?.displayName.orEmpty(),
                    age = if ((user?.age ?: 0) >= 18) user!!.age else 18,
                    country = etCountry.text.toString().trim(),
                    languages = etLanguages.text.toString().trim(),
                    job = etJob.text.toString().trim(),
                    bio = etBio.text.toString().trim(),
                    photoUrl = user?.photoUrl.orEmpty()
                )
                viewLifecycleOwner.lifecycleScope.launch {
                    val result = HostRepository.submitHostRequest(host)
                    result.onSuccess {
                        Toast.makeText(ctx, "تم إرسال طلبك بنجاح وهو الآن قيد مراجعة الإدارة", Toast.LENGTH_LONG).show()
                    }.onFailure { err ->
                        Toast.makeText(ctx, "خطأ: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .show()
    }
}
