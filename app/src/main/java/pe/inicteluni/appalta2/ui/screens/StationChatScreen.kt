package pe.inicteluni.appalta2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.inicteluni.appalta2.ui.viewmodels.ChatMessage
import pe.inicteluni.appalta2.ui.viewmodels.ChatViewModel
import pe.inicteluni.appalta2.ui.viewmodels.MAX_QUESTION_LENGTH

private val UserBubble = PrimaryGreen
private val AssistantBubble = Color.White
private val ErrorBubble = Color(0xFFFFEBEE)
private val ErrorText = Color(0xFFC62828)

private val SUGGESTIONS = listOf(
    "¿Cómo está el clima ahora?",
    "¿Cuál fue la temperatura máxima de ayer?",
    "¿Cómo varió la humedad del suelo en los últimos 7 días?",
    "¿Cuál es el pH del suelo?"
)

@Composable
fun StationChatScreen(
    stationCode: String,
    stationName: String,
    viewModel: ChatViewModel,
    onBackClick: () -> Unit
) {
    LaunchedEffect(stationCode) { viewModel.open(stationCode, stationName) }

    val state by viewModel.state.collectAsState()
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Mantiene visible el último mensaje mientras llega la respuesta
    val lastText = state.messages.lastOrNull()?.text
    LaunchedEffect(state.messages.size, lastText) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
    }

    fun submit(text: String) {
        viewModel.send(text)
        input = ""
    }

    Scaffold(
        containerColor = BackgroundGray,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            ChatTopBar(
                stationName = stationName,
                stationCode = stationCode,
                canRestart = state.messages.isNotEmpty(),
                onBackClick = onBackClick,
                onRestartClick = { viewModel.newConversation() }
            )
        },
        bottomBar = {
            ChatInputBar(
                value = input,
                enabled = !state.sending,
                onValueChange = { if (it.length <= MAX_QUESTION_LENGTH) input = it },
                onSend = { submit(input) }
            )
        }
    ) { padding ->
        if (state.messages.isEmpty()) {
            WelcomeContent(
                stationName = stationName,
                modifier = Modifier.padding(padding),
                onSuggestionClick = { submit(it) }
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.messages, key = { it.id }) { message ->
                    val isPending = !message.fromUser && message.text.isEmpty() && state.sending
                    if (isPending) {
                        TypingBubble(consultingData = state.consultingData)
                    } else {
                        MessageBubble(message)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatTopBar(
    stationName: String,
    stationCode: String,
    canRestart: Boolean,
    onBackClick: () -> Unit,
    onRestartClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver",
                tint = PrimaryGreen,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stationName,
                    color = PrimaryGreen,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "Asistente IA · $stationCode",
                    color = TextGray,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            if (canRestart) {
                IconButton(onClick = onRestartClick) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Nueva conversación",
                        tint = PrimaryGreen
                    )
                }
            }
        }
        HorizontalDivider(color = CardBorderGray, thickness = 1.dp)
    }
}

@Composable
private fun WelcomeContent(
    stationName: String,
    modifier: Modifier = Modifier,
    onSuggestionClick: (String) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(PrimaryGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
        }
        Text(
            text = "Hola, soy el asistente de $stationName",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = "Pregúntame por la temperatura y humedad del ambiente, la presión atmosférica, " +
                    "y la temperatura, humedad y pH del suelo registrados por esta estación.",
            fontSize = 14.sp,
            color = TextGray,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Prueba con:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextGray)
        SUGGESTIONS.forEach { suggestion ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorderGray, RoundedCornerShape(12.dp))
                    .clickable { onSuggestionClick(suggestion) }
            ) {
                Text(
                    text = suggestion,
                    fontSize = 14.sp,
                    color = PrimaryGreen,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val background = when {
        message.fromUser -> UserBubble
        message.isError -> ErrorBubble
        else -> AssistantBubble
    }
    val textColor = when {
        message.fromUser -> Color.White
        message.isError -> ErrorText
        else -> Color.Black
    }
    val shape = if (message.fromUser) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = shape,
            color = background,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .then(
                    if (message.fromUser) Modifier
                    else Modifier.border(1.dp, CardBorderGray, shape)
                )
        ) {
            Text(
                text = message.text,
                color = textColor,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun TypingBubble(consultingData: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp))
            .background(AssistantBubble)
            .border(1.dp, CardBorderGray, RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = PrimaryGreen
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (consultingData) "Consultando datos de la estación…" else "Pensando…",
            fontSize = 14.sp,
            color = TextGray
        )
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Column(
        modifier = Modifier
            .background(Color.White)
            // Sube la barra junto con el teclado (la barra de navegación ya la cubre el padre)
            .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
    ) {
        HorizontalDivider(color = CardBorderGray, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("Escribe tu pregunta…", color = TextGray) },
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = CardBorderGray,
                    cursorColor = PrimaryGreen
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onSend,
                enabled = enabled && value.isNotBlank(),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = PrimaryGreen,
                    contentColor = Color.White,
                    disabledContainerColor = CardBorderGray,
                    disabledContentColor = Color.White
                ),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar")
            }
        }
    }
}
