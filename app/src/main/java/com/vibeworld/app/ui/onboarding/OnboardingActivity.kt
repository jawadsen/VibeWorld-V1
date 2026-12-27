package com.vibeworld.app.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.vibeworld.app.R
import com.vibeworld.app.data.repository.AuthRepository
import com.vibeworld.app.data.repository.UserRepository
import com.vibeworld.app.databinding.ActivityOnboardingBinding
import com.vibeworld.app.ui.main.MainActivity
import kotlinx.coroutines.launch
import java.util.Calendar

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private var currentStep = 1
    private var selectedGender = ""
    private var selectedAge = 24
    private var selectedPhotoUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPhotoUri = uri
            binding.ivAvatarPreview.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDatePicker()

        binding.cardMale.setOnClickListener {
            selectedGender = "male"
            binding.ivAvatarPreview.setImageResource(R.drawable.avatar_male)
            goToStep(2)
        }

        binding.cardFemale.setOnClickListener {
            selectedGender = "female"
            binding.ivAvatarPreview.setImageResource(R.drawable.avatar_female)
            goToStep(2)
        }

        binding.btnPickPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnBack.setOnClickListener {
            if (currentStep > 1) {
                goToStep(currentStep - 1)
            }
        }

        binding.btnNext.setOnClickListener {
            when (currentStep) {
                2 -> {
                    val age = calculateAge(
                        binding.datePickerBirth.year,
                        binding.datePickerBirth.month,
                        binding.datePickerBirth.dayOfMonth
                    )
                    if (age < 18) {
                        Toast.makeText(this, "يجب أن يكون عمرك 18 سنة أو أكثر", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    selectedAge = age
                    goToStep(3)
                }
                3 -> saveAndContinue()
            }
        }

        goToStep(1)
    }

    private fun setupDatePicker() {
        val defaultYear = Calendar.getInstance().get(Calendar.YEAR) - 24
        val maxCalendar = Calendar.getInstance().apply {
            add(Calendar.YEAR, -18)
        }
        binding.datePickerBirth.maxDate = maxCalendar.timeInMillis
        binding.datePickerBirth.init(defaultYear, 0, 1) { _, year, month, day ->
            val age = calculateAge(year, month, day)
            selectedAge = age
            binding.tvAgePreview.text = "العمر: $age سنة"
        }
        binding.tvAgePreview.text = "العمر: ${calculateAge(defaultYear, 0, 1)} سنة"
    }

    private fun calculateAge(year: Int, month: Int, day: Int): Int {
        val today = Calendar.getInstance()
        val birth = Calendar.getInstance().apply { set(year, month, day) }
        var age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
            age--
        }
        return age
    }

    private fun goToStep(step: Int) {
        currentStep = step
        binding.tvStepIndicator.text = "$step / 3"

        binding.stepGender.visibility = if (step == 1) View.VISIBLE else View.GONE
        binding.stepAge.visibility = if (step == 2) View.VISIBLE else View.GONE
        binding.stepPhoto.visibility = if (step == 3) View.VISIBLE else View.GONE

        binding.btnBack.visibility = if (step > 1) View.VISIBLE else View.GONE
        binding.btnNext.visibility = if (step > 1) View.VISIBLE else View.GONE

        when (step) {
            1 -> binding.tvTitle.text = "اختر جنسك"
            2 -> {
                binding.tvTitle.text = "ما هو تاريخ ميلادك؟"
                binding.btnNext.text = "التالي"
            }
            3 -> {
                binding.tvTitle.text = "أضف صورتك الشخصية"
                binding.btnNext.text = "دخول إلى VibeWorld"
            }
        }
    }

    private fun saveAndContinue() {
        val uid = AuthRepository.currentUid
        if (uid.isNullOrBlank()) {
            finish()
            return
        }

        binding.btnNext.isEnabled = false
        lifecycleScope.launch {
            val result = UserRepository.completeOnboarding(
                uid = uid,
                gender = selectedGender,
                age = selectedAge,
                photoUrl = selectedPhotoUri?.toString() ?: AuthRepository.currentUser?.photoUrl?.toString()
            )
            result.onSuccess {
                startActivity(Intent(this@OnboardingActivity, MainActivity::class.java))
                finish()
            }.onFailure { err ->
                binding.btnNext.isEnabled = true
                Toast.makeText(
                    this@OnboardingActivity,
                    "خطأ في حفظ البيانات: ${err.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
