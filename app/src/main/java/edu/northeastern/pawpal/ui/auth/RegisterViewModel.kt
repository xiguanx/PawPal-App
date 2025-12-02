package edu.northeastern.pawpal.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.northeastern.pawpal.data.model.UserRole
import edu.northeastern.pawpal.domain.usecase.auth.RegisterUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _registerState = MutableStateFlow<Resource<String>?>(null)
    val registerState: StateFlow<Resource<String>?> = _registerState.asStateFlow()

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _selectedRole = MutableStateFlow(UserRole.OWNER)
    val selectedRole: StateFlow<UserRole> = _selectedRole.asStateFlow()

    fun onNameChanged(newName: String) {
        _name.value = newName
    }

    fun onEmailChanged(newEmail: String) {
        _email.value = newEmail
    }

    fun onPhoneChanged(newPhone: String) {
        _phone.value = newPhone
    }

    fun onPasswordChanged(newPassword: String) {
        _password.value = newPassword
    }

    fun onConfirmPasswordChanged(newConfirmPassword: String) {
        _confirmPassword.value = newConfirmPassword
    }

    fun onRoleSelected(role: UserRole) {
        _selectedRole.value = role
    }

    fun register() {
        val nameValue = _name.value
        val emailValue = _email.value
        val phoneValue = _phone.value
        val passwordValue = _password.value
        val confirmPasswordValue = _confirmPassword.value
        val roleValue = _selectedRole.value

        // Validate password match
        if (passwordValue != confirmPasswordValue) {
            _registerState.value = Resource.Error("Passwords do not match")
            return
        }

        _registerState.value = Resource.Loading

        viewModelScope.launch {
            _registerState.value = registerUseCase(
                email = emailValue,
                password = passwordValue,
                name = nameValue,
                phone = phoneValue,
                role = roleValue
            )
        }
    }

    fun resetState() {
        _registerState.value = null
    }
}