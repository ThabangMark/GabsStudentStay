package com.gabsstudentstay.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.gabsstudentstay.ui.home.MainActivity
import com.gabsstudentstay.databinding.ActivityLoginBinding
import com.gabsstudentstay.ui.provider.ProviderDashboardActivity
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val id = binding.etStudentId.text.toString().trim()
            val pw = binding.etPassword.text.toString()
            if (id.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            authViewModel.login(id, pw)
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Password reset email sent", Toast.LENGTH_SHORT).show()
        }

        binding.tvProviderLogin.setOnClickListener {
            binding.etStudentId.hint = "Provider email address"
            Toast.makeText(this, "Enter your provider email", Toast.LENGTH_SHORT).show()
        }

        authViewModel.state.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.Loading -> setLoading(true)
                is AuthViewModel.AuthState.Success -> {
                    setLoading(false)
                    val dest = if (state.role == Constants.ROLE_PROVIDER)
                        ProviderDashboardActivity::class.java
                    else
                        MainActivity::class.java
                    startActivity(Intent(this, dest))
                    finish()
                }
                is AuthViewModel.AuthState.Error -> {
                    setLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                else -> setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnLogin.isEnabled = !loading
        binding.btnLogin.text = if (loading) "Signing in…" else "Sign In"
    }
}