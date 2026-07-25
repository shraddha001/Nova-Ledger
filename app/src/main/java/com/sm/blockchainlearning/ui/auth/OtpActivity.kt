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
import com.sm.blockchainlearning.R
import com.sm.blockchainlearning.databinding.ActivityOtpBinding
import com.sm.blockchainlearning.ui.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    private val viewModel: OtpViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top + 24, bars.right, bars.bottom + 16)
            insets
        }

        binding.etOtp.doAfterTextChanged {
            viewModel.onOtpChanged(it?.toString().orEmpty())
        }
        binding.btnVerify.setOnClickListener { viewModel.verifyOtp() }
        binding.btnResend.setOnClickListener { viewModel.resendOtp(this) }
        binding.btnChangeNumber.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.tvSubtitle.text = getString(R.string.otp_subtitle, state.phoneDisplay)

                    if (binding.etOtp.text?.toString() != state.otp) {
                        binding.etOtp.setText(state.otp)
                        binding.etOtp.setSelection(state.otp.length)
                    }

                    binding.progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    binding.btnVerify.isEnabled = !state.isLoading
                    binding.btnVerify.alpha = if (state.isLoading) 0.4f else 1f

                    binding.tvError.visibility =
                        if (state.errorMessage != null) View.VISIBLE else View.GONE
                    binding.tvError.text = state.errorMessage

                    binding.btnResend.isEnabled = state.canResend && !state.isLoading
                    binding.btnResend.text = if (state.canResend) {
                        getString(R.string.resend_otp)
                    } else {
                        getString(R.string.resend_otp_in, state.resendSecondsLeft)
                    }

                    if (state.navigateToHome) {
                        viewModel.onNavigatedHome()
                        startActivity(
                            Intent(this@OtpActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                        )
                        finish()
                    }
                }
            }
        }
    }
}
