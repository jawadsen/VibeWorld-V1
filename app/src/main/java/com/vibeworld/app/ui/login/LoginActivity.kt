package com.vibeworld.app.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.vibeworld.app.R
import com.vibeworld.app.core.LocaleHelper
import com.vibeworld.app.data.repository.AuthRepository
import com.vibeworld.app.data.repository.UserRepository
import com.vibeworld.app.databinding.ActivityLoginBinding
import com.vibeworld.app.ui.main.MainActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var googleSignInClient: GoogleSignInClient

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken.isNullOrBlank()) {
                Toast.makeText(this, "Missing Google ID token", Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }
            firebaseAuthWithGoogle(idToken)
        } catch (e: ApiException) {
            Toast.makeText(this, "Google sign-in failed (${e.statusCode})", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // إذا كان المستخدم ديجا مسجل الدخول، دوزو مباشرة للرئيسية
        if (AuthRepository.currentUser != null) {
            goToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        binding.btnGoogleSignIn.setOnClickListener {
            googleSignInLauncher.launch(googleSignInClient.signInIntent)
        }

        binding.btnLangAr.setOnClickListener { switchLanguage("ar") }
        binding.btnLangEn.setOnClickListener { switchLanguage("en") }
        binding.btnLangFr.setOnClickListener { switchLanguage("fr") }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        binding.btnGoogleSignIn.isEnabled = false
        lifecycleScope.launch {
            val authResult = AuthRepository.signInWithGoogle(idToken)
            authResult.onSuccess { firebaseUser ->
                val userResult = UserRepository.getOrCreateUser(firebaseUser)
                userResult.onSuccess {
                    goToMain()
                }.onFailure { err ->
                    binding.btnGoogleSignIn.isEnabled = true
                    Toast.makeText(
                        this@LoginActivity,
                        "Firestore error: ${err.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }.onFailure { err ->
                binding.btnGoogleSignIn.isEnabled = true
                Toast.makeText(
                    this@LoginActivity,
                    "Auth error: ${err.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun switchLanguage(lang: String) {
        LocaleHelper.setLocale(this, lang)
        recreate()
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
