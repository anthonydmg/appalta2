package pe.inicteluni.appalta2.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.StationRepository
import pe.inicteluni.appalta2.network.StationResponse

class StationViewModel(
    private val repository: StationRepository
) : ViewModel() {

    private val _stations =
        MutableStateFlow<List<StationResponse>>(emptyList())

    val stations = _stations.asStateFlow()

    init {
        loadStations()
    }

    fun loadStations() {

        viewModelScope.launch {

            _stations.value =
                repository.getStations()
        }

    }

}