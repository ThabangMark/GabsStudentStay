package com.gabsstudentstay.ui.shared

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.gabsstudentstay.ui.home.MainActivity
import com.gabsstudentstay.databinding.ActivityReceiptBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReceiptActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReceiptBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReceiptBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val refNumber    = intent.getStringExtra("refNumber")    ?: ""
        val roomTitle    = intent.getStringExtra("roomTitle")    ?: ""
        val landlordName = intent.getStringExtra("landlordName") ?: ""
        val amount       = intent.getIntExtra("amount", 0)
        val method       = intent.getStringExtra("method")       ?: ""
        val mobile       = intent.getStringExtra("mobile")       ?: ""
        val studentName  = intent.getStringExtra("studentName")  ?: ""
        val studentId    = intent.getStringExtra("studentId")    ?: ""

        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

        binding.tvReceiptTitle.text    = "GabsStudentStay"
        binding.tvReceiptSubtitle.text = "Deposit receipt"
        binding.tvRefNumber.text       = refNumber
        binding.tvStudentName.text     = studentName
        binding.tvStudentId.text       = studentId
        binding.tvProperty.text        = roomTitle
        binding.tvLandlordName.text    = landlordName
        binding.tvMethod.text          = method
        binding.tvMobile.text          = mobile
        binding.tvDatePaid.text        = dateStr
        binding.tvAmount.text          =
            "P ${String.format(Locale.getDefault(), "%,.2f", amount.toDouble())}"
        binding.tvPaymentStatus.text   = "Payment successful"

        binding.btnShare.setOnClickListener {
            val text = buildReceiptText(
                refNumber, studentName, studentId,
                roomTitle, landlordName, method, mobile, dateStr, amount
            )
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "GabsStudentStay Deposit Receipt")
            shareIntent.putExtra(Intent.EXTRA_TEXT, text)
            startActivity(Intent.createChooser(shareIntent, "Share Receipt"))
        }

        binding.btnDownload.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(
                "Receipt",
                buildReceiptText(
                    refNumber, studentName, studentId,
                    roomTitle, landlordName, method, mobile, dateStr, amount
                )
            )
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Receipt copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        binding.btnBackHome.setOnClickListener {
            goHome()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                goHome()
            }
        })
    }

    private fun goHome() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }

    private fun buildReceiptText(
        ref: String, student: String, studentId: String,
        property: String, landlord: String,
        method: String, mobile: String, date: String, amount: Int
    ): String {
        return "================================\n" +
                "GabsStudentStay - Deposit Receipt\n" +
                "================================\n" +
                "Ref No   : $ref\n" +
                "Student  : $student\n" +
                "ID       : $studentId\n" +
                "Property : $property\n" +
                "Landlord : $landlord\n" +
                "Method   : $method ($mobile)\n" +
                "Date     : $date\n" +
                "Amount   : P $amount\n" +
                "Status   : PAYMENT SUCCESSFUL\n" +
                "================================\n" +
                "Botswana Accountancy College"
    }
}