package pe.inicteluni.appalta2.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.AuthRepository
import pe.inicteluni.appalta2.data.LoginResponseLocal

sealed class AuthState {
    object Idle: AuthState()
    object Loading : AuthState()
    data class Success(val email: String, val name: String): AuthState()
    data class Error(val message: String): AuthState()
}

class AuthViewModel(private val repo: AuthRepository): ViewModel() {
    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun register(email: String,
                 password: String,
                 firstname: String,
                 father_lastname: String = "",
                 mother_lastname: String = "",
                 doi: String = "",
                 cellphone: String = "") {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            val res = repo.registerUser(
                email,
                password,
                firstname,
                father_lastname,
                mother_lastname,
                doi,
                cellphone
            )

            if (res.isSuccess) {
                _state.value = AuthState.Success(email, firstname)
            } else {
                _state.value = AuthState.Error(res.exceptionOrNull()?.message?: "Error en registro")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            val res = repo.login(email, password)
            if (res.isSuccess) {
                when (val r = res.getOrNull()) {
                    is LoginResponseLocal.Remote -> _state.value = AuthState.Success(r.email, r.name)
                    is LoginResponseLocal.Local -> _state.value = AuthState.Success(r.email, r.name)
                    else -> _state.value = AuthState.Error("Respuesta inesperada")
                }
            }else {
                _state.value = AuthState.Error(res.exceptionOrNull()?.message ?: "Error en login")
            }
        }
    }

    fun logout(){
        repo.logout()
        _state.value = AuthState.Idle
    }

    fun resetState() {
        _state.value = AuthState.Idle
    }
}