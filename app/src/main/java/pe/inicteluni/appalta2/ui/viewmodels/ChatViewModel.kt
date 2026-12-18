package pe.inicteluni.appalta2.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.ChatRepository
import pe.inicteluni.appalta2.data.ChatStreamEvent
import pe.inicteluni.appalta2.network.QuickCommandGroup
import java.util.UUID

const val MAX_QUESTION_LENGTH = 500

data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    // Respuestas sugeridas que se muestran como botones bajo la respuesta (p. ej. "Suelo")
    val quickReplies: List<String> = emptyList()
)

data class ChatUiState(
    val stationCode: String = "",
    val stationName: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val sending: Boolean = false,
    val consultingData: Boolean = false,
    // Consultas rápidas de la estación (panel ⚡)
    val commandGroups: List<QuickCommandGroup> = emptyList(),
    val commandPeriods: String = "",
    val commandsLoading: Boolean = false,
    val commandsError: String? = null
)


class ChatViewModel(
    private val repository: ChatRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ChatUiState())
    val state = _state.asStateFlow()


    private var sessionId = newSessionId()
    private var nextId = 0L
    private var job: Job? = null

    // Cada estación tiene su propia conversación; si se cambia de estación, se reinicia.
    fun open(stationCode: String, stationName: String) {
        if (_state.value.stationCode != stationCode) {
            job?.cancel()
            sessionId = newSessionId()
            _state.value = ChatUiState(stationCode = stationCode, stationName = stationName)
            loadCommands()
        }
    }

    // Lista de consultas rápidas: se carga al abrir el chat y se reintenta al abrir el panel si falló.
    fun loadCommands() {
        val current = _state.value
        if (current.stationCode.isEmpty() || current.commandsLoading || current.commandGroups.isNotEmpty()) return
        _state.update { it.copy(commandsLoading = true, commandsError = null) }
        viewModelScope.launch {
            repository.commands(current.stationCode)
                .onSuccess { catalog ->
                    _state.update {
                        it.copy(commandGroups = catalog.groups, commandPeriods = catalog.periods, commandsLoading = false)
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(commandsLoading = false, commandsError = "No se pudo cargar la lista de comandos. Revisa tu conexión.")
                    }
                }
        }
    }

    fun newConversation() {
        job?.cancel()
        sessionId = newSessionId()
        _state.update { it.copy(messages = emptyList(), sending = false, consultingData = false) }
    }

    fun send(rawQuestion: String) {
        val question = rawQuestion.trim().take(MAX_QUESTION_LENGTH)
        val current = _state.value
        if (question.isEmpty() || current.sending || current.stationCode.isEmpty()) return

        val answerId = nextId + 1
        _state.update {
            it.copy(
                messages = it.messages +
                        ChatMessage(nextId++, fromUser = true, text = question) +
                        ChatMessage(nextId++, fromUser = false, text = ""),
                sending = true,
                consultingData = false
            )
        }

        job = viewModelScope.launch {
            repository.ask(question, sessionId, current.stationCode).collect { event ->
                when (event) {
                    is ChatStreamEvent.ConsultingData ->
                        _state.update { it.copy(consultingData = true) }

                    is ChatStreamEvent.Delta ->
                        updateAnswer(answerId) { it.copy(text = it.text + event.text) }

                    is ChatStreamEvent.Reset ->
                        updateAnswer(answerId) { it.copy(text = "") }

                    is ChatStreamEvent.Done -> {
                        updateAnswer(answerId) {
                            it.copy(text = event.answer.ifBlank { it.text }, quickReplies = event.quickReplies)
                        }
                        _state.update { it.copy(sending = false, consultingData = false) }
                    }

                    is ChatStreamEvent.Error -> {
                        updateAnswer(answerId) { it.copy(text = event.message, isError = true) }
                        _state.update { it.copy(sending = false, consultingData = false) }
                    }
                }
            }
            // Si el stream terminó sin "done" ni "error", se libera la interfaz igualmente.
            updateAnswer(answerId) {
                if (it.text.isBlank()) it.copy(text = "No se recibió respuesta. Intenta nuevamente.", isError = true)
                else it
            }
            _state.update { it.copy(sending = false, consultingData = false) }
        }
    }

    private fun updateAnswer(id: Long, transform: (ChatMessage) -> ChatMessage) {
        _state.update { state ->
            state.copy(messages = state.messages.map { if (it.id == id) transform(it) else it })
        }
    }

    private fun newSessionId() = UUID.randomUUID().toString().replace("-", "")
}
