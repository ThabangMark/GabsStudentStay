package com.gabsstudentstay.ui.student

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.gabsstudentstay.ui.auth.LoginActivity
import com.gabsstudentstay.databinding.FragmentProfileBinding
import com.gabsstudentstay.viewmodel.AuthViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, b: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authViewModel.loadCurrentUser()

        authViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user ?: return@observe
            binding.tvUserName.text     = user.fullName
            binding.tvStudentId.text    = user.studentId
            binding.tvCourse.text       = "Botswana Accountancy College"
            binding.tvEmail.text        = user.email
            binding.tvPhone.text        = user.phone
            binding.tvLocationPref.text = user.preferredAreas.joinToString(", ")
                .ifEmpty { "Not set" }
            binding.tvBudgetMax.text    = "P ${user.budgetMax} / month"
        }

        binding.btnSignOut.setOnClickListener {
            authViewModel.logout()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.llNotifications.setOnClickListener {
            // future: open notification prefs screen
        }

        binding.llChangePassword.setOnClickListener {
            // future: open change password screen
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}