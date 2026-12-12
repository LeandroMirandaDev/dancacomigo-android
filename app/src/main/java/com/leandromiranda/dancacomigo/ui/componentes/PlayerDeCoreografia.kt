package com.leandromiranda.dancacomigo.ui.componentes

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.leandromiranda.dancacomigo.data.ArmazenamentoLocal
import com.leandromiranda.dancacomigo.data.ParteDoCorpo
import com.leandromiranda.dancacomigo.data.Sensibilidade
import com.leandromiranda.dancacomigo.data.Step
import com.leandromiranda.dancacomigo.pose.GeradorDeSetas
import kotlinx.coroutines.delay
import java.io.File

/**
 * Toca o vídeo de um step com o esqueleto e as setas sobrepostos.
 * Velocidade lenta, ligar/desligar setas e arrastar o tempo ajudam a acompanhar o passo.
 * [sensibilidade] pode ser trocada sem reprocessar o vídeo.
 */
@Composable
fun PlayerDeCoreografia(
    step: Step,
    modifier: Modifier = Modifier,
    sensibilidade: Sensibilidade = step.sensibilidade,
    aoTerminar: (() -> Unit)? = null,
) {
    val contexto = LocalContext.current
    val arquivo: File = remember(step.videoArquivo) { ArmazenamentoLocal.arquivoDe(contexto, step.videoArquivo) }

    val exo = remember(step.id) {
        ExoPlayer.Builder(contexto).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(arquivo)))
            repeatMode = if (aoTerminar == null) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            prepare()
            playWhenReady = true
        }
    }

    var tocando by remember { mutableStateOf(true) }
    var posicaoMs by remember { mutableLongStateOf(0L) }
    var lento by remember { mutableStateOf(false) }
    var mostrarSetas by remember { mutableStateOf(true) }
    var arrastando by remember { mutableStateOf(false) }
    var valorArrastado by remember { mutableFloatStateOf(0f) }

    DisposableEffect(exo) {
        val ouvinte = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                tocando = isPlaying
            }

            override fun onPlaybackStateChanged(estado: Int) {
                if (estado == Player.STATE_ENDED) aoTerminar?.invoke()
            }
        }
        exo.addListener(ouvinte)
        onDispose {
            exo.removeListener(ouvinte)
            exo.release()
        }
    }

    LaunchedEffect(exo) {
        while (true) {
            if (!arrastando) posicaoMs = exo.currentPosition
            delay(40)
        }
    }
    LaunchedEffect(lento, exo) { exo.setPlaybackSpeed(if (lento) 0.5f else 1f) }

    val poses = remember(step.quadros) { GeradorDeSetas.suavizar(step.quadros) }
    val indice = (posicaoMs / step.intervaloMs).toInt().coerceIn(0, (poses.size - 1).coerceAtLeast(0))
    val setas by remember(indice, sensibilidade, poses) {
        derivedStateOf { GeradorDeSetas.gerar(poses, indice, step.intervaloMs, step.proporcao, sensibilidade) }
    }
    val temDeteccao = !step.semDeteccao && poses.isNotEmpty()

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val alturaMaxima = (LocalConfiguration.current.screenHeightDp * 0.55f).dp
            val largura = minOf(maxWidth, alturaMaxima * step.proporcao)
            Box(
                Modifier
                    .width(largura)
                    .aspectRatio(step.proporcao)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black),
            ) {
                AndroidView(
                    modifier = Modifier.matchParentSize(),
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exo
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            setShutterBackgroundColor(android.graphics.Color.BLACK)
                        }
                    },
                )
                if (temDeteccao && mostrarSetas) {
                    OverlayDePose(pose = poses.getOrNull(indice).orEmpty(), setas = setas, modifier = Modifier.matchParentSize())
                }
            }
        }

        val duracao = step.duracaoMs.coerceAtLeast(1L).toFloat()
        Slider(
            value = if (arrastando) valorArrastado else (posicaoMs / duracao).coerceIn(0f, 1f),
            onValueChange = {
                arrastando = true
                valorArrastado = it
            },
            onValueChangeFinished = {
                exo.seekTo((valorArrastado * duracao).toLong())
                arrastando = false
            },
        )

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconButton(
                onClick = { if (exo.isPlaying) exo.pause() else exo.play() },
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            ) {
                Icon(
                    if (tocando) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (tocando) "Pausar" else "Tocar",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Opcao(if (lento) "Lento 0,5x" else "Normal 1x", lento, { lento = !lento })
            if (temDeteccao) Opcao("Setas", mostrarSetas, { mostrarSetas = !mostrarSetas })
        }

        if (temDeteccao && mostrarSetas) LegendaDasSetas()
        if (!temDeteccao) {
            Text(
                "Este step está sem setas: o corpo não foi detectado no vídeo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun LegendaDasSetas(modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ParteDoCorpo.entries.forEach { parte ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(CoresDasSetas.de(parte)))
                Text(parte.rotulo, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
