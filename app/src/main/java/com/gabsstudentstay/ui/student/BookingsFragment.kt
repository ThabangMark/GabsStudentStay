
package com.gabsstudentstay.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.gabsstudentstay.R
import com.gabsstudentstay.databinding.FragmentBookingsBinding
import com.gabsstudentstay.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class BookingsFragment : Fragment() {

    private var _binding: FragmentBookingsBinding? = null
    private val binding get() = _binding!!
    private val userRepo = UserRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, b: Bundle?
    ): View {
        _binding = FragmentBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadBookings()
    }

    private fun loadBookings() {
        binding.progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            val bookings = userRepo.getMyBookings()
            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE
                if (bookings.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    return@withContext
                }
                binding.tvEmpty.visibility = View.GONE
                binding.llBookingsList.removeAllViews()

                bookings.forEach { booking ->
                    val card = layoutInflater.inflate(
                        R.layout.item_booking_card,
                        binding.llBookingsList, false
                    )
                    card.findViewById<TextView>(R.id.tvBookingTitle).text  = booking.roomTitle
                    card.findViewById<TextView>(R.id.tvBookingRef).text    = "Ref: ${booking.referenceNumber}"
                    card.findViewById<TextView>(R.id.tvBookingMethod).text = booking.paymentMethod
                    card.findViewById<TextView>(R.id.tvBookingAmount).text = "P ${booking.depositAmount}"

                    val date = booking.paidAt?.toDate()?.let {
                        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it)
                    } ?: "Pending"
                    card.findViewById<TextView>(R.id.tvBookingDate).text = date

                    val tvStatus = card.findViewById<TextView>(R.id.tvBookingStatus)
                    tvStatus.text = booking.status.replaceFirstChar { it.uppercase() }
                    tvStatus.setTextColor(
                        if (booking.status == "confirmed")
                            ContextCompat.getColor(requireContext(), R.color.status_available)
                        else
                            ContextCompat.getColor(requireContext(), R.color.status_pending)
                    )
                    binding.llBookingsList.addView(card)
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
