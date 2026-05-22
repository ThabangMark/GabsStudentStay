package com.gabsstudentstay.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.gabsstudentstay.R
import com.gabsstudentstay.databinding.ActivityRegisterBinding
import com.gabsstudentstay.model.User
import com.gabsstudentstay.ui.provider.ProviderDashboardActivity
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Show/hide Student ID field based on selected role
        binding.rgRole.setOnCheckedChangeListener { _, checkedId ->
            binding.tilStudentId.visibility =
                if (checkedId == R.id.rbProvider) View.GONE else View.VISIBLE
        }

        binding.btnCreateAccount.setOnClickListener {
            val name       = binding.etFullName.text.toString().trim()
            val studentId  = binding.etStudentId.text.toString().trim()
            val email      = binding.etEmail.text.toString().trim()
            val phone      = binding.etPhone.text.toString().trim()
            val password   = binding.etPassword.text.toString()
            val isProvider = binding.rbProvider.isChecked

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isProvider && studentId.isEmpty()) {
                Toast.makeText(this, "Please enter your Student ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 8) {
                Toast.makeText(this, "Password needs at least 8 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = User(
                fullName  = name,
                studentId = if (isProvider) "" else studentId,
                email     = email,
                phone     = phone,
                role      = if (isProvider) Constants.ROLE_PROVIDER else Constants.ROLE_STUDENT
            )
            authViewModel.register(email, password, user)
        }

        binding.tvLoginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        authViewModel.state.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.Loading -> {
                    binding.btnCreateAccount.isEnabled = false
                    binding.btnCreateAccount.text = "Creating account…"
                }
                is AuthViewModel.AuthState.Success -> {
                    binding.btnCreateAccount.isEnabled = true
                    binding.btnCreateAccount.text = "Create Account"
                    if (state.role == Constants.ROLE_PROVIDER) {
                        startActivity(Intent(this, ProviderDashboardActivity::class.java))
                    } else {
                        startActivity(Intent(this, PreferencesActivity::class.java))
                    }
                    finish()
                }
                is AuthViewModel.AuthState.Error -> {
                    binding.btnCreateAccount.isEnabled = true
                    binding.btnCreateAccount.text = "Create Account"
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }
}