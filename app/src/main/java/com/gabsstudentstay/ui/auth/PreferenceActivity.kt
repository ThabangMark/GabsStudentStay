package com.gabsstudentstay.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.gabsstudentstay.ui.home.MainActivity
import com.gabsstudentstay.databinding.ActivityPreferencesBinding
import com.gabsstudentstay.util.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PreferencesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreferencesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreferencesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.sliderBudget.addOnChangeListener { _, value, _ ->
            binding.tvBudgetValue.text = "Up to P ${value.toInt().fmtPrice()}"
        }

        binding.btnSavePreferences.setOnClickListener { savePreferences() }
    }

    private fun savePreferences() {
        val budget = binding.sliderBudget.value.toInt()

        val areas = mutableListOf<String>()
        if (binding.chipBlock8.isChecked)       areas.add("Block 8")
        if (binding.chipGWest.isChecked)        areas.add("G-West")
        if (binding.chipBroadhurst.isChecked)   areas.add("Broadhurst")
        if (binding.chipPhakalane.isChecked)    areas.add("Phakalane")
        if (binding.chipMogoditshane.isChecked) areas.add("Mogoditshane")

        val types = mutableListOf<String>()
        if (binding.chipStudio.isChecked) types.add("Studio")
        if (binding.chipSingle.isChecked) types.add("Single")
        if (binding.chip2Bed.isChecked)   types.add("2-Bed")

        val alertOn = binding.switchAlert.isChecked
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        binding.btnSavePreferences.isEnabled = false
        binding.btnSavePreferences.text = "Saving…"

        FirebaseFirestore.getInstance()
            .collection(Constants.COLLECTION_USERS)
            .document(uid)
            .update(mapOf(
                "budgetMax"          to budget,
                "preferredAreas"     to areas,
                "preferredRoomTypes" to types,
                "alertEnabled"       to alertOn
            ))
            .addOnSuccessListener {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Saved — continuing", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
    }

    private fun Int.fmtPrice(): String =
        if (this >= 1000) "${this/1000},${String.format("%03d", this%1000)}"
        else toString()
}