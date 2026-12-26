package com.vibeworld.app.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.vibeworld.app.R
import com.vibeworld.app.core.LocaleHelper
import com.vibeworld.app.databinding.ActivityLoginBinding
import com.vibeworld.app.ui.main.MainActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLangAr.setOnClickListener { LocaleHelper.applyLanguage("ar") }
        binding.btnLangEn.setOnClickListener { LocaleHelper.applyLanguage("en") }
        binding.btnLangFr.setOnClickListener { LocaleHelper.applyLanguage("fr") }

        binding.btnGoogleSignIn.setOnClickListener {
            Toast.makeText(this, getString(R.string.demo_google_notice), Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
