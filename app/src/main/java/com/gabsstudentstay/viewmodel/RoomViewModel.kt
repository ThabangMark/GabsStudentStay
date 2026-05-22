
package com.gabsstudentstay.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabsstudentstay.model.Room
import com.gabsstudentstay.repository.RoomRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RoomViewModel : ViewModel() {

    private val repo = RoomRepository()

    private val _rooms        = MutableLiveData<List<Room>>()
    val rooms: LiveData<List<Room>> = _rooms

    private val _selectedRoom = MutableLiveData<Room?>()
    val selectedRoom: LiveData<Room?> = _selectedRoom

    private val _loading = MutableLiveData(true)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // keep the last full list for local search
    private var allRooms = listOf<Room>()

    init { observeRooms() }

    fun observeRooms(area: String? = null, type: String? = null) {
        viewModelScope.launch {
            val flow = if (area == null && type == null) repo.observeRooms()
            else repo.observeFilteredRooms(area, type)
            flow.catch { e ->
                _error.value = e.message
                _loading.value = false
            }.collectLatest { rooms ->
                allRooms = rooms
                _rooms.value = rooms
                _loading.value = false
            }
        }
    }

    fun loadRoom(roomId: String) {
        viewModelScope.launch {
            _selectedRoom.value = repo.getRoomById(roomId)
        }
    }

    fun addRoom(room: Room, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try { onSuccess(repo.addRoom(room)) }
            catch (e: Exception) { onError(e.message ?: "Failed to post room") }
        }
    }

    fun searchRooms(query: String) {
        if (query.isBlank()) { _rooms.value = allRooms; return }
        val q = query.lowercase()
        _rooms.value = allRooms.filter {
            it.title.lowercase().contains(q) ||
                    it.area.lowercase().contains(q)  ||
                    it.type.lowercase().contains(q)  ||
                    it.amenities.any { a -> a.lowercase().contains(q) }
        }
    }
}
