package edu.northeastern.pawpal.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.usecase.auth.LoginUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val userRepository: IUserRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<User>?>(null)
    val loginState: StateFlow<Resource<User>?> = _loginState.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    fun onEmailChanged(newEmail: String) {
        _email.value = newEmail
    }

    fun onPasswordChanged(newPassword: String) {
        _password.value = newPassword
    }

    fun login() {
        val emailValue = _email.value
        val passwordValue = _password.value

        _loginState.value = Resource.Loading

        viewModelScope.launch {
            when (val result = loginUseCase(emailValue, passwordValue)) {
                is Resource.Success -> {
                    // Fetch user data after successful login
                    when (val userResult = userRepository.getUser(result.data)) {
                        is Resource.Success -> {
                            _loginState.value = Resource.Success(userResult.data)
                        }
                        is Resource.Error -> {
                            _loginState.value = Resource.Error(userResult.message)
                        }
                        is Resource.Loading -> {}
                    }
                }
                is Resource.Error -> {
                    _loginState.value = Resource.Error(result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun resetState() {
        _loginState.value = null
    }
}