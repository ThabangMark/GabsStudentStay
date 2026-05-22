package com.gabsstudentstay.ui.home

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.gabsstudentstay.R
import com.gabsstudentstay.databinding.ActivityMainBinding
import com.gabsstudentstay.util.DataSeeder
import com.gabsstudentstay.util.NotificationHelper
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NotificationHelper.createChannels(this)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHost.navController

        binding.bottomNav.setupWithNavController(navController)

        // ── Seed data once ──────────────────────────────────────────────
        val prefs = getSharedPreferences("seed", MODE_PRIVATE)
        if (!prefs.getBoolean("seeded", false)) {
            val db = FirebaseFirestore.getInstance()
            Log.d("SEED", "Starting seeding...")
            DataSeeder.seedRooms(db) { msg ->
                Log.d("SEED", msg)
                DataSeeder.seedStudents(db) { msg2 ->
                    Log.d("SEED", msg2)
                    prefs.edit().putBoolean("seeded", true).apply()
                    Log.d("SEED", "Seeding complete!")
                }
            }
        }
        // ── Remove the block above after seeding ────────────────────────
    }
}