package com.gabsstudentstay.ui.student

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.gabsstudentstay.R
import com.gabsstudentstay.ui.auth.PreferencesActivity
import com.gabsstudentstay.databinding.FragmentAlertsBinding
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.AuthViewModel
import com.gabsstudentstay.viewmodel.RoomViewModel

class AlertsFragment : Fragment() {

    private var _binding: FragmentAlertsBinding? = null
    private val binding get() = _binding!!
    private val roomViewModel: RoomViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, b: Bundle?
    ): View {
        _binding = FragmentAlertsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authViewModel.loadCurrentUser()

        authViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user ?: return@observe
            binding.tvPrefPrice.text    = "P ${user.budgetMax}"
            binding.tvPrefLocation.text = user.preferredAreas.joinToString(", ").ifEmpty { "Any" }
        }

        roomViewModel.rooms.observe(viewLifecycleOwner) { rooms ->
            authViewModel.currentUser.value?.let { user ->
                val matches = rooms.filter { room ->
                    room.status == Constants.STATUS_AVAILABLE &&
                            room.price  <= user.budgetMax &&
                            (user.preferredAreas.isEmpty() || user.preferredAreas.contains(room.area)) &&
                            (user.preferredRoomTypes.isEmpty() || user.preferredRoomTypes.contains(room.type))
                }

                binding.llAlertsList.removeAllViews()

                if (matches.isEmpty()) {
                    binding.tvNoAlerts.visibility = View.VISIBLE
                    return@observe
                }
                binding.tvNoAlerts.visibility = View.GONE

                matches.take(10).forEach { room ->
                    val card = layoutInflater.inflate(
                        R.layout.item_alert_card,
                        binding.llAlertsList, false
                    )
                    card.findViewById<TextView>(R.id.tvAlertTitle).text =
                        "New match for your alert!"
                    card.findViewById<TextView>(R.id.tvAlertSubtitle).text =
                        "${room.type} · ${room.area}"
                    card.findViewById<TextView>(R.id.tvAlertPrice).text =
                        "P${room.price}/mo · Available now"

                    card.setOnClickListener {
                        startActivity(
                            Intent(requireContext(), RoomDetailActivity::class.java)
                                .putExtra(Constants.EXTRA_ROOM_ID, room.id)
                        )
                    }
                    binding.llAlertsList.addView(card)
                }
            }
        }

        binding.btnUpdatePreferences.setOnClickListener {
            startActivity(Intent(requireContext(), PreferencesActivity::class.java))
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}