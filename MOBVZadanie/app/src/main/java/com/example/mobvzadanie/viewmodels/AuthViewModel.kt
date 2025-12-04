package com.example.mobvzadanie.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.model.User
import kotlinx.coroutines.launch

class AuthViewModel(private val dataRepository: DataRepository) : ViewModel() {
    private val _registrationResult = MutableLiveData<Pair<String, User?>>()
    val registrationResult: LiveData<Pair<String, User?>> get() = _registrationResult

    private val _loginResult = MutableLiveData<String>()
    val loginResult: LiveData<String> get() = _loginResult

    private val _userResult = MutableLiveData<User?>()
    val userResult: LiveData<User?> get() = _userResult

    val email = MutableLiveData<String?>()
    val resetStatus : MutableLiveData<String?> get() = _resetStatus
    private val _resetStatus = MutableLiveData<String?>()
    val resetMessage : MutableLiveData<String?> get() = _resetMessage
    private val _resetMessage = MutableLiveData<String?>()
    val username = MutableLiveData<String?>()
    val password = MutableLiveData<String?>()
    val oldPassword = MutableLiveData<String>()
    val newPassword = MutableLiveData<String>()
    val passwordResult : MutableLiveData<String?> get() = _passwordResult
    private val _passwordResult = MutableLiveData<String?>()

    fun registerUser(username: String, email: String, password: String) {
        viewModelScope.launch {
            _registrationResult.postValue(dataRepository.apiRegisterUser(username, email, password))
        }
    }

    fun loginUser() {
        viewModelScope.launch {
            val result = dataRepository.apiLoginUser(username.value ?: "", password.value ?: "")
            _loginResult.postValue(result.first ?: "")
            _userResult.postValue(result.second)
        }
    }

    fun resetUserResult() {
        _userResult.value = null;
        password.value = "";
        username.value = "";
    }

    fun changePassword(){
        viewModelScope.launch {
            val result= dataRepository.changePassword(oldPassword.value ?: "",newPassword.value?:"");
            _passwordResult.postValue(result)
        }
    }

    fun resetPassword() {
        viewModelScope.launch {
            val result= dataRepository.resetPassword(email.value?:"");
            _resetStatus.postValue(result.first)
            _resetMessage.postValue(result.second ?: "")
        }
    }
}