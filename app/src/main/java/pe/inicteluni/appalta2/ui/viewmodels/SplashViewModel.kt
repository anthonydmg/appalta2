package pe.inicteluni.appalta2.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.AuthRepository
import pe.inicteluni.appalta2.data.SessionResult

class SplashViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow<Result<SessionResult>?>(null)
    val state: StateFlow<Result<SessionResult>?> = _state

    fun checkSession(){
        viewModelScope.launch {
            try {
                val res = repo.restoreSession()
                _state.value = Result.success(res)
            } catch (e: Exception) {
                _state.value = Result.failure(e)
            }
        }
    }
}