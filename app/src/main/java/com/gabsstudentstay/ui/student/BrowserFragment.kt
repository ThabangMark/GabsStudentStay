
package com.gabsstudentstay.ui.student

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.gabsstudentstay.adapter.RoomGridAdapter
import com.gabsstudentstay.databinding.FragmentBrowseBinding
import com.gabsstudentstay.util.Constants
import com.gabsstudentstay.viewmodel.RoomViewModel

class BrowseFragment : Fragment() {

    private var _binding: FragmentBrowseBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RoomViewModel by viewModels()
    private lateinit var adapter: RoomGridAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Navigate to RoomDetailActivity when a card is tapped
        adapter = RoomGridAdapter { room ->
            startActivity(
                Intent(requireContext(), RoomDetailActivity::class.java)
                    .putExtra(Constants.EXTRA_ROOM_ID, room.id)
            )
        }

        // 2-column grid matching the screenshots
        binding.rvRooms.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvRooms.adapter = adapter

        // Real-time Firestore updates
        viewModel.rooms.observe(viewLifecycleOwner) { rooms ->
            adapter.submitList(rooms)
            binding.tvListingCount.text = "Gaborone · ${rooms.size} listings"
            binding.swipeRefresh.isRefreshing = false
        }

        // Pull to refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.observeRooms()
        }

        // Live search
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {
                viewModel.searchRooms(s.toString())
            }
        })

        // Filter chips
        binding.chipAll.setOnClickListener {
            viewModel.observeRooms()
        }
        binding.chipFilterStudio.setOnClickListener {
            viewModel.observeRooms(type = "Studio")
        }
        binding.chipFilterSingle.setOnClickListener {
            viewModel.observeRooms(type = "Single")
        }
        binding.chipFilter2Bed.setOnClickListener {
            viewModel.observeRooms(type = "2-Bed")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
