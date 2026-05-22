
// ── FILE: ui/shared/DepositActivity.kt ──────────────────────────────
package com.gabsstudentstay.ui.shared

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.gabsstudentstay.databinding.ActivityDepositBinding
import com.gabsstudentstay.model.Booking
import com.gabsstudentstay.repository.RoomRepository
import com.gabsstudentstay.repository.UserRepository
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class DepositActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDepositBinding
    private val authViewModel: AuthViewModel by viewModels()
    private val userRepo = UserRepository()
    private val roomRepo = RoomRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDepositBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val roomId       = intent.getStringExtra(Constants.EXTRA_ROOM_ID) ?: run { finish(); return }
        val landlordId   = intent.getStringExtra("landlordId")   ?: ""
        val landlordName = intent.getStringExtra("landlordName") ?: ""
        val roomTitle    = intent.getStringExtra("roomTitle")    ?: ""
        val deposit      = intent.getIntExtra("depositAmount", 0)

        binding.tvPropertyName.text  = roomTitle
        binding.tvLandlord.text      = "Landlord: $landlordName"
        binding.tvDepositAmount.text = "Deposit: P $deposit"
        binding.tvTotal.text         =
            "P ${String.format(Locale.getDefault(), "%,.2f", deposit.toDouble())}"

        binding.ivBack.setOnClickListener { finish() }
        authViewModel.loadCurrentUser()

        // Show / hide mobile number field based on payment method
        binding.rgPaymentMethod.setOnCheckedChangeListener { _, checkedId ->
            binding.tilMobileNumber.hint = when (checkedId) {
                binding.rbOrangeMoney.id -> "Orange Money number"
                binding.rbSmega.id       -> "Smega card number"
                binding.rbMyZaka.id      -> "MyZaka number"
                else                     -> "Mobile number"
            }
        }

        binding.btnConfirmPayment.setOnClickListener {
            val mobile = binding.etMobileNumber.text.toString().trim()
            if (mobile.isEmpty()) {
                Toast.makeText(this, "Enter your mobile / card number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val method = when (binding.rgPaymentMethod.checkedRadioButtonId) {
                binding.rbOrangeMoney.id -> "Orange Money"
                binding.rbSmega.id       -> "Smega"
                binding.rbMyZaka.id      -> "MyZaka"
                else                     -> "Orange Money"
            }
            simulatePayment(roomId, landlordId, landlordName, roomTitle, deposit, method, mobile)
        }
    }

    private fun simulatePayment(
        roomId: String, landlordId: String, landlordName: String,
        roomTitle: String, amount: Int, method: String, mobile: String
    ) {
        // Show processing UI
        binding.btnConfirmPayment.isEnabled = false
        binding.btnConfirmPayment.text      = "Processing…"
        binding.progressPayment.visibility  = View.VISIBLE

        // Simulate network delay (2 seconds) then confirm
        Handler(Looper.getMainLooper()).postDelayed({
            processPayment(roomId, landlordId, landlordName, roomTitle, amount, method, mobile)
        }, 2000)
    }

    private fun processPayment(
        roomId: String, landlordId: String, landlordName: String,
        roomTitle: String, amount: Int, method: String, mobile: String
    ) {
        val ref = "GSS-${System.currentTimeMillis()}"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val user = userRepo.getUser(userRepo.currentUid ?: return@launch)

                val booking = Booking(
                    roomId          = roomId,
                    studentId       = userRepo.currentUid ?: "",
                    studentName     = user?.fullName ?: "",
                    landlordId      = landlordId,
                    roomTitle       = roomTitle,
                    depositAmount   = amount,
                    paymentMethod   = method,
                    mobileNumber    = mobile,
                    referenceNumber = ref,
                    status          = "confirmed",
                    paidAt          = Timestamp.now()
                )

                val bookingId = userRepo.saveBooking(booking)
                roomRepo.updateRoomStatus(roomId, Constants.STATUS_RESERVED)

                withContext(Dispatchers.Main) {
                    binding.progressPayment.visibility = View.GONE
                    // Go to receipt screen
                    startActivity(
                        Intent(this@DepositActivity, ReceiptActivity::class.java).apply {
                            putExtra("bookingId",    bookingId)
                            putExtra("refNumber",    ref)
                            putExtra("roomTitle",    roomTitle)
                            putExtra("landlordName", landlordName)
                            putExtra("amount",       amount)
                            putExtra("method",       method)
                            putExtra("mobile",       mobile)
                            putExtra("studentName",  user?.fullName ?: "")
                            putExtra("studentId",    user?.studentId ?: "")
                        }
                    )
                    finish()
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressPayment.visibility  = View.GONE
                    binding.btnConfirmPayment.isEnabled = true
                    binding.btnConfirmPayment.text      = "Confirm payment"
                    Toast.makeText(
                        this@DepositActivity,
                        "Payment failed: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
