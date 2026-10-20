package pe.inicteluni.appalta2.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.AuthRepository
import pe.inicteluni.appalta2.data.LoginResponseLocal
import pe.inicteluni.appalta2.data.apiErrorMessage

sealed class AuthState {
    object Idle: AuthState()
    object Loading : AuthState()
    data class Success(val message: String): AuthState()
    data class Error(val message: String): AuthState()
    data class Info(val message: String): AuthState()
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
                _state.value = AuthState.Success("Registro Exitoso")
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
                    is LoginResponseLocal.Remote -> _state.value = AuthState.Success("Crendiales Validas")
                    is LoginResponseLocal.Local -> _state.value = AuthState.Success("Crendiales Validas")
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

    fun resendVerification(email: String){
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val res = repo.resendVerification(email)
                if (res.isSuccessful) {
                    _state.value = AuthState.Info(res.message())
                }else{
                    _state.value = AuthState.Error("No se pudo reenviar el correo")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Error al reenviar el correo")
            }
        }
    }

    fun forgotPassword(email: String){
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = repo.forgotPassword(email)
                if (response.isSuccessful) {
                    _state.value = AuthState.Success("Solicitud de recuperación enviada.")
                } else {
                    _state.value = AuthState.Error(
                        apiErrorMessage(response.errorBody()?.string()) ?: "Error al enviar correo."
                    )
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}