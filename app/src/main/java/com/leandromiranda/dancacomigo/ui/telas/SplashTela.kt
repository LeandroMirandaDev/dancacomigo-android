package com.leandromiranda.dancacomigo.ui.telas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leandromiranda.dancacomigo.R
import com.leandromiranda.dancacomigo.ui.Formatos
import com.leandromiranda.dancacomigo.ui.componentes.CenaNeon
import com.leandromiranda.dancacomigo.ui.theme.LocalGradiente
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Abertura: imagem da dançarina com movimento lento, luzes neon animadas e a pergunta "Quer dançar comigo, [nome]?". */
@Composable
fun SplashTela(nome: String?, aoConcluir: () -> Unit) {
    val concluir by rememberUpdatedState(aoConcluir)
    val gradiente = LocalGradiente.current
    val zoom = remember { Animatable(1f) }

    // A splash é sempre escura: ícones da barra de status ficam claros e voltam ao normal ao sair.
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        val janela = (view.context as? android.app.Activity)?.window
        val controle = janela?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        val anterior = controle?.isAppearanceLightStatusBars
        controle?.isAppearanceLightStatusBars = false
        onDispose { if (anterior != null) controle.isAppearanceLightStatusBars = anterior }
    }
    var visivel by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visivel = true
        launch { zoom.animateTo(1.08f, tween(6000, easing = LinearEasing)) }
        delay(4800)
        concluir()
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF0C0818))) {
        CenaNeon(
            cores = gradiente,
            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = zoom.value; scaleY = zoom.value },
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0xD90C0818),
                    0.38f to Color.Transparent,
                    0.62f to Color.Transparent,
                    1f to Color(0xF20C0818),
                ),
            ),
        )

        Column(
            Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 28.dp, vertical = 36.dp),
        ) {
            AnimatedVisibility(
                visible = visivel,
                enter = fadeIn(tween(900)) + slideInVertically(tween(900)) { -it },
            ) {
                Column {
                    Text(
                        "Quer dançar comigo,",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                    Text(
                        text = if (nome.isNullOrBlank()) "você?" else Formatos.primeiroNome(nome) + "?",
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 56.sp,
                            lineHeight = 62.sp,
                            brush = Brush.horizontalGradient(gradiente),
                        ),
                    )
                }
            }
        }

        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().navigationBarsPadding().padding(28.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            AnimatedVisibility(visible = visivel, enter = fadeIn(tween(1400))) {
                Column {
                    Text(
                        "DANÇA COMIGO",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.75f),
                        letterSpacing = 3.sp,
                    )
                    Text(
                        "Cada aula, um passo a mais.",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
                    )
                }
            }
            Text(
                "Pular",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.18f))
                    .clickable { concluir() }
                    .padding(horizontal = 26.dp, vertical = 12.dp),
            )
        }
    }
}
