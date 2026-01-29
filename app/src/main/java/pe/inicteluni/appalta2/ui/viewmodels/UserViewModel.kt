package pe.inicteluni.appalta2.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.UserRepository
import pe.inicteluni.appalta2.data.models.User

class UserViewModel(
    private val repo: UserRepository
): ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    fun loadUserByEmail(email: String){
        viewModelScope.launch(Dispatchers.IO){
            _user.value = repo.getLocalUserByEmail(email)
        }
    }

    fun loadActiveUser(){
        viewModelScope.launch(Dispatchers.IO) {
            _user.value = repo.getActiveUser()
        }
    }

    fun clearUser(){
        _user.value = null
    }
}