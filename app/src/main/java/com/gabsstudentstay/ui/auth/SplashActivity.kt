package com.gabsstudentstay.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.gabsstudentstay.databinding.ActivitySplashBinding
import com.gabsstudentstay.ui.auth.LoginActivity
import com.gabsstudentstay.ui.auth.RegisterActivity
import com.gabsstudentstay.ui.home.MainActivity
import com.gabsstudentstay.ui.provider.ProviderDashboardActivity
import com.gabsstudentstay.util.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser != null) {
            FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_USERS)
                .document(firebaseUser.uid)
                .get()
                .addOnSuccessListener { doc ->
                    val role = doc.getString("role") ?: Constants.ROLE_STUDENT
                    if (role == Constants.ROLE_PROVIDER) {
                        startActivity(Intent(this, ProviderDashboardActivity::class.java))
                    } else {
                        startActivity(Intent(this, MainActivity::class.java))
                    }
                    finish()
                }
                .addOnFailureListener {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            return
        }

        binding.btnGetStarted.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnSignIn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}