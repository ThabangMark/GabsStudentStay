package com.gabsstudentstay.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabsstudentstay.model.User
import com.gabsstudentstay.repository.UserRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repo = UserRepository()

    private val _state = MutableLiveData<AuthState>()
    val state: LiveData<AuthState> = _state

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    fun register(email: String, password: String, user: User) {
        _state.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val uid = repo.register(email, password)
                val fullUser = user.copy(uid = uid)   // uid stamped here — correct
                repo.saveUser(fullUser)
                _currentUser.value = fullUser
                _state.value = AuthState.Success(fullUser.role)
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun login(emailOrId: String, password: String) {
        _state.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val email = if (emailOrId.contains("@")) emailOrId
                else "$emailOrId@bac.ac.bw"
                repo.login(email, password)
                val uid  = repo.currentUid!!
                val user = repo.getUser(uid)
                _currentUser.value = user
                _state.value = AuthState.Success(user?.role ?: "student")
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun loadCurrentUser() {
        viewModelScope.launch {
            val uid = repo.currentUid ?: return@launch
            _currentUser.value = repo.getUser(uid)
        }
    }

    fun logout() {
        repo.logout()
        _state.value = AuthState.LoggedOut
    }

    sealed class AuthState {
        object Loading   : AuthState()
        object LoggedOut : AuthState()
        data class Success(val role: String) : AuthState()
        data class Error(val message: String) : AuthState()
    }
}