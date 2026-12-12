package com.leandromiranda.dancacomigo.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.Composable
import com.leandromiranda.dancacomigo.data.Articulacao
import com.leandromiranda.dancacomigo.data.ParteDoCorpo
import com.leandromiranda.dancacomigo.data.Ponto
import com.leandromiranda.dancacomigo.data.Seta
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object CoresDasSetas {
    val Mao = Color(0xFFFFD60A)
    val Joelho = Color(0xFFFF9F0A)
    val Pe = Color(0xFF30D158)

    fun de(parte: ParteDoCorpo): Color = when (parte) {
        ParteDoCorpo.MAO -> Mao
        ParteDoCorpo.JOELHO -> Joelho
        ParteDoCorpo.PE -> Pe
    }
}

private val OSSOS = listOf(
    Articulacao.OMBRO_E to Articulacao.OMBRO_D,
    Articulacao.OMBRO_E to Articulacao.COTOVELO_E,
    Articulacao.COTOVELO_E to Articulacao.PULSO_E,
    Articulacao.OMBRO_D to Articulacao.COTOVELO_D,
    Articulacao.COTOVELO_D to Articulacao.PULSO_D,
    Articulacao.OMBRO_E to Articulacao.QUADRIL_E,
    Articulacao.OMBRO_D to Articulacao.QUADRIL_D,
    Articulacao.QUADRIL_E to Articulacao.QUADRIL_D,
    Articulacao.QUADRIL_E to Articulacao.JOELHO_E,
    Articulacao.JOELHO_E to Articulacao.TORNOZELO_E,
    Articulacao.QUADRIL_D to Articulacao.JOELHO_D,
    Articulacao.JOELHO_D to Articulacao.TORNOZELO_D,
)

/**
 * Desenha o esqueleto e as setas de movimento sobre o vídeo.
 * Deve ocupar exatamente a área do vídeo, pois as coordenadas são normalizadas (0..1).
 */
@Composable
fun OverlayDePose(
    pose: Map<Articulacao, Ponto>,
    setas: List<Seta>,
    modifier: Modifier = Modifier,
    mostrarEsqueleto: Boolean = true,
) {
    Canvas(modifier.fillMaxSize()) {
        fun px(p: Ponto) = Offset(p.x * size.width, p.y * size.height)
        val espessura = size.minDimension * 0.012f

        if (mostrarEsqueleto) {
            OSSOS.forEach { (a, b) ->
                val pa = pose[a]
                val pb = pose[b]
                if (pa != null && pb != null) {
                    drawLine(Color.White.copy(alpha = 0.85f), px(pa), px(pb), strokeWidth = espessura, cap = StrokeCap.Round)
                }
            }
            pose.values.forEach { drawCircle(Color.White, espessura * 1.2f, px(it)) }
        }

        setas.forEach { desenharSeta(it, ::px, espessura * 1.9f) }
    }
}

private fun DrawScope.desenharSeta(seta: Seta, px: (Ponto) -> Offset, espessura: Float) {
    val inicio = px(seta.de)
    val fim = px(seta.para)
    val angulo = atan2(fim.y - inicio.y, fim.x - inicio.x)
    val cor = CoresDasSetas.de(seta.parte)
    val ponta = espessura * 2.6f

    fun traco(corDoTraco: Color, extra: Float) {
        val base = Offset(fim.x - cos(angulo) * ponta * 0.6f, fim.y - sin(angulo) * ponta * 0.6f)
        drawLine(corDoTraco, inicio, base, strokeWidth = espessura + extra, cap = StrokeCap.Round)
        val cabeca = Path().apply {
            moveTo(fim.x + cos(angulo) * extra * 0.5f, fim.y + sin(angulo) * extra * 0.5f)
            lineTo(
                fim.x - cos(angulo - 0.5f) * (ponta + extra),
                fim.y - sin(angulo - 0.5f) * (ponta + extra),
            )
            lineTo(
                fim.x - cos(angulo + 0.5f) * (ponta + extra),
                fim.y - sin(angulo + 0.5f) * (ponta + extra),
            )
            close()
        }
        drawPath(cabeca, corDoTraco, style = Fill)
        drawPath(cabeca, corDoTraco, style = Stroke(width = extra.coerceAtLeast(1f)))
    }
    traco(Color.Black.copy(alpha = 0.55f), espessura * 0.9f) // contorno
    traco(cor, 0f)
    drawCircle(cor, espessura * 1.1f, inicio)
}
