package com.sm.blockchainlearning.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.sm.blockchainlearning.databinding.ActivityLoginBinding
import com.sm.blockchainlearning.ui.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top + 24, bars.right, bars.bottom + 16)
            insets
        }

        binding.etCountryCode.doAfterTextChanged {
            viewModel.onCountryCodeChanged(it?.toString().orEmpty())
        }
        binding.etPhone.doAfterTextChanged {
            viewModel.onPhoneChanged(it?.toString().orEmpty())
        }
        binding.btnContinue.setOnClickListener {
            viewModel.sendOtp(this)
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (binding.etCountryCode.text?.toString() != state.countryCode) {
                        binding.etCountryCode.setText(state.countryCode)
                        binding.etCountryCode.setSelection(state.countryCode.length)
                    }
                    if (binding.etPhone.text?.toString() != state.phoneNumber) {
                        binding.etPhone.setText(state.phoneNumber)
                        binding.etPhone.setSelection(state.phoneNumber.length)
                    }

                    binding.progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    binding.btnContinue.isEnabled = !state.isLoading
                    binding.btnContinue.alpha = if (state.isLoading) 0.4f else 1f

                    binding.tvError.visibility =
                        if (state.errorMessage != null) View.VISIBLE else View.GONE
                    binding.tvError.text = state.errorMessage

                    when {
                        state.navigateToOtp -> {
                            viewModel.onNavigated()
                            startActivity(Intent(this@LoginActivity, OtpActivity::class.java))
                        }

                        state.navigateToHome -> {
                            viewModel.onNavigated()
                            goHome()
                        }
                    }
                }
            }
        }
    }

    private fun goHome() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }
}
