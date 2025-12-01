package com.example.mobvzadanie.viewmodels

import android.content.Context
import android.util.Log
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.data.model.User
import com.example.mobvzadanie.utils.PasswordUtils
import kotlinx.coroutines.launch

class AuthViewModel(private val dataRepository: DataRepository) : ViewModel() {

    // --- REGISTRATION ---
    private val _registrationResult = MutableLiveData<Pair<String, User?>>()
    val registrationResult: LiveData<Pair<String, User?>> get() = _registrationResult

    fun registerUser(username: String, email: String, password: String) {
        val hashedPassword = PasswordUtils.hashPassword(password)
        viewModelScope.launch {
            _registrationResult.postValue(
                dataRepository.apiRegisterUser(username, email, hashedPassword)
            )
        }
    }


    // --- LOGIN ---
    private val _loginResult = MutableLiveData<Pair<String, User?>>()
    val loginResult: LiveData<Pair<String, User?>> get() = _loginResult

    fun resetLoginResult() {
        _loginResult.postValue("" to null)
    }

    fun clear() {
        _loginResult.value = "" to null
        _registrationResult.value = "" to  null
        _changePasswordResult.value = "" to  false
        _resetPasswordResult.value = "" to  false
    }


    fun loginUser(username: String, password: String, context: Context) {
        viewModelScope.launch {
            val sendPassword = if (PreferenceData.getInstance().isPasswordResetRequested(context)) {
                // Posiela sa plain text heslo pri resetovanom hesle
                password
            } else {
                // Normálne sa posiela zahashované heslo
                PasswordUtils.hashPassword(password)
            }

            val result = dataRepository.apiLoginUser(username, sendPassword)
            _loginResult.postValue(result)

            Log.d("isPasswordResetRequested", PreferenceData.getInstance().isPasswordResetRequested(context).toString())
        }
    }

    // AuthViewModel.kt
    private val _changePasswordResult = MutableLiveData<Pair<String, Boolean>>()
    val changePasswordResult: LiveData<Pair<String, Boolean>> = _changePasswordResult

    fun changePassword(oldPassword: String, newPassword: String, context: Context) {
        viewModelScope.launch {
            // Staré heslo sa hashuje len, ak nebolo resetované
            val oldToSend = if (PreferenceData.getInstance().isPasswordResetRequested(context)) {
                oldPassword // plain text pri resetovanom hesle
            } else {
                PasswordUtils.hashPassword(oldPassword)
            }

            // Nové heslo sa vždy hashuje
            val newHashed = PasswordUtils.hashPassword(newPassword)

            val result = dataRepository.apiChangePassword(oldToSend, newHashed)
            _changePasswordResult.postValue(result)

            // Po úspešnej zmene hesla sa flag resetuje
            if (PreferenceData.getInstance().isPasswordResetRequested(context)) {
                PreferenceData.getInstance().setPasswordResetRequested(context, false)
            }
            Log.d("isPasswordResetRequested", PreferenceData.getInstance().isPasswordResetRequested(context).toString())
        }
    }

    private val _resetPasswordResult = MutableLiveData<Pair<String, Boolean>>()
    val resetPasswordResult: LiveData<Pair<String, Boolean>> get() = _resetPasswordResult
    fun resetPassword(email: String, context: Context) {
        viewModelScope.launch {
            val result = dataRepository.apiResetPassword(email)
            if (result.second) {
                PreferenceData.getInstance().setPasswordResetRequested(context, true)
            }
            _resetPasswordResult.postValue(result)
        }
    }

}
