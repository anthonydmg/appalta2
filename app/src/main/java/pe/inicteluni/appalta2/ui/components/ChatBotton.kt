package pe.inicteluni.appalta2.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.inicteluni.appalta2.R
import pe.inicteluni.appalta2.ui.screens.PrimaryGreen

// Tiempo que la burbuja de ayuda queda visible al entrar a la estación

// Botón flotante que abre el chat del asistente IA de esta estación: la mascota AgriSense,
// sin fondo, con una burbuja de ayuda al entrar a la pantalla.
@Composable
fun AssistantFab(showHint: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (pressed) 0.9f else 1f, label = "assistantFabScale")
    // Arranca oculta para que la burbuja entre con animación
    val hintState = remember { MutableTransitionState(false) }
    hintState.targetState = showHint

    Row(verticalAlignment = Alignment.CenterVertically) {
        AnimatedVisibility(
            visibleState = hintState,
            enter = fadeIn() + slideInHorizontally { it / 3 },
            exit = fadeOut() + slideOutHorizontally { it / 3 }
        ) {
            Surface(
                onClick = onClick,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Text(
                    text = "¡Pregúntame!",
                    color = PrimaryGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .size(72.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
        ) {
            // Sombra en el "suelo": el robot parece flotar sobre el contenido
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        scaleY = 0.2f
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .background(
                        Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent))
                    )
            )
            Image(
                painter = painterResource(R.drawable.ic_chat_assistant),
                contentDescription = "Abrir asistente AgriSense",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 4.dp)
            )
        }
    }
}