package pe.inicteluni.appalta2.ui.viewmodels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.CropFieldRepository
import pe.inicteluni.appalta2.data.models.CropFieldOverview

data class CropFieldsUiState(
    val isLoading: Boolean = false,
    val cropFields: List<CropFieldOverview> = emptyList(),
    val error: String? = null
)

class CropFieldsViewModel(
    private val repository: CropFieldRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CropFieldsUiState())
    val uiState: StateFlow<CropFieldsUiState> = _uiState.asStateFlow()

    fun loadCropFields() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            repository.getCropFieldsOverview()
                .onSuccess { cropFields ->
                    _uiState.value = CropFieldsUiState(
                        cropFields = cropFields
                    )
                }
                .onFailure { error ->
                    _uiState.value = CropFieldsUiState(
                        error = error.message ?: "No se pudieron cargar las parcelas."
                    )
                }
        }
    }
}