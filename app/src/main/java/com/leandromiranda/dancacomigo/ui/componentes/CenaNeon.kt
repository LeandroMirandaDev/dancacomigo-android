package com.leandromiranda.dancacomigo.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.leandromiranda.dancacomigo.R
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

// A cena usa as coordenadas da imagem original (756 x 1344). Fundo e dançarina têm o mesmo
// enquadramento, então as fitas ficam presas ao corpo da dançarina em qualquer tela.
private const val LARGURA_IMG = 756f
private const val ALTURA_IMG = 1344f

/** Fita base: cada uma vira vários fios paralelos, com cores e fases diferentes. */
private class Base(
    val pontos: List<Offset>,
    val frente: List<ClosedFloatingPointRange<Float>>,
    val fios: Int,
    val amplitude: Float,
    val velocidade: Float,
    val cor: Int,
)

/** Um fio já pronto para desenhar. [frente] são os trechos (0..1) que passam NA FRENTE da dançarina. */
private class Fita(
    val pontos: List<Offset>,
    val frente: List<ClosedFloatingPointRange<Float>>,
    val amplitude: Float,
    val fase: Float,
    val velocidade: Float,
    val cor: Int,
    val espessura: Float,
)

private val BASES = listOf(
    // 1. Grande: da mão esquerda, atrás do tronco, saindo à direita acima do joelho.
    Base(
        listOf(
            Offset(-60f, 650f), Offset(50f, 705f), Offset(150f, 665f), Offset(260f, 600f), Offset(350f, 650f),
            Offset(450f, 705f), Offset(560f, 640f), Offset(660f, 520f), Offset(760f, 430f), Offset(840f, 370f),
        ),
        listOf(0f..0.32f, 0.62f..1f), 4, 22f, 1.0f, 0,
    ),
    // 2. Baixa: atrás do pé de trás, sobe pelas pernas e passa na frente da canela.
    Base(
        listOf(
            Offset(-60f, 1000f), Offset(90f, 1015f), Offset(210f, 960f), Offset(330f, 900f), Offset(430f, 880f),
            Offset(520f, 845f), Offset(620f, 835f), Offset(720f, 765f), Offset(820f, 700f),
        ),
        listOf(0f..0.12f, 0.58f..0.85f), 4, 20f, 0.85f, 2,
    ),
    // 3. Espiral em volta do braço levantado.
    Base(
        listOf(
            Offset(290f, 430f), Offset(370f, 330f), Offset(480f, 305f), Offset(575f, 370f), Offset(560f, 470f),
            Offset(470f, 535f), Offset(380f, 500f), Offset(320f, 570f),
        ),
        listOf(0.18f..0.42f, 0.78f..1f), 3, 14f, 1.25f, 4,
    ),
    // 4. Aro de luz no chão.
    Base(
        listOf(Offset(40f, 1110f), Offset(190f, 1150f), Offset(380f, 1125f), Offset(570f, 1155f), Offset(720f, 1105f)),
        listOf(0f..1f), 3, 8f, 0.7f, 1,
    ),
    // 5. Laço em volta da coxa e do joelho da frente.
    Base(
        listOf(
            Offset(440f, 620f), Offset(560f, 690f), Offset(650f, 790f), Offset(610f, 890f), Offset(500f, 905f), Offset(420f, 840f),
        ),
        listOf(0.30f..0.62f), 3, 12f, 1.1f, 3,
    ),
    // 6. Atrás do cabelo e da cabeça, vindo da esquerda.
    Base(
        listOf(
            Offset(-60f, 430f), Offset(70f, 480f), Offset(190f, 540f), Offset(280f, 480f), Offset(350f, 390f), Offset(430f, 330f), Offset(520f, 300f),
        ),
        emptyList(), 3, 16f, 0.9f, 5,
    ),
    // 7. Diagonal longa, toda atrás do corpo, dando profundidade.
    Base(
        listOf(
            Offset(820f, 250f), Offset(690f, 400f), Offset(560f, 540f), Offset(420f, 690f), Offset(270f, 810f), Offset(110f, 900f), Offset(-60f, 960f),
        ),
        emptyList(), 3, 18f, 0.75f, 6,
    ),
    // 8. Embaixo, à direita, ao redor do pé da frente.
    Base(
        listOf(
            Offset(820f, 1010f), Offset(690f, 1065f), Offset(560f, 1040f), Offset(450f, 985f), Offset(380f, 1010f), Offset(300f, 1070f),
        ),
        listOf(0.45f..0.75f), 3, 12f, 1.0f, 7,
    ),
)

private val FITAS: List<Fita> = BASES.flatMap { b ->
    (0 until b.fios).map { k ->
        val centro = (k - (b.fios - 1) / 2f)
        Fita(
            pontos = b.pontos.map { Offset(it.x, it.y + centro * 15f) },
            frente = b.frente,
            amplitude = b.amplitude * (0.8f + 0.18f * k),
            fase = k * 0.7f + b.cor * 0.9f,
            velocidade = b.velocidade * (1f - 0.06f * k),
            cor = b.cor + k,
            espessura = if (k == b.fios / 2) 1f else 0.62f,
        )
    }
}

private val DOURADO = Color(0xFFFFB347)
private val CIANO = Color(0xFF29D3FF)
private val MAGENTA = Color(0xFFFF2BD6)
private val VIOLETA = Color(0xFF8A5CFF)

private class Particula(val x: Float, val y: Float, val raio: Float, val fase: Float, val ritmo: Float, val cor: Int)

/**
 * Splash completa: fundo de palco, fitas neon por trás da dançarina, a dançarina recortada e fitas
 * passando por cima, para parecer que a luz envolve o corpo. As cores seguem o tema.
 */
@Composable
fun CenaNeon(cores: List<Color>, modifier: Modifier = Modifier, intensidade: Float = 1f) {
    var tempo by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var anterior = withFrameNanos { it }
        while (true) {
            val agora = withFrameNanos { it }
            tempo += (agora - anterior) / 1_000_000_000f
            anterior = agora
        }
    }
    val base = cores.ifEmpty { listOf(MAGENTA, CIANO) }
    // Cores do tema + tons vivos fixos: mais variedade em cada fita.
    val paleta = base + listOf(DOURADO, CIANO, MAGENTA, VIOLETA)
    val particulas = remember {
        val r = Random(11)
        List(90) { Particula(r.nextFloat(), r.nextFloat(), 1.4f + r.nextFloat() * 3.2f, r.nextFloat() * 6.28f, 0.6f + r.nextFloat() * 1.6f, r.nextInt(100)) }
    }

    Box(modifier.fillMaxSize()) {
        Image(
            painterResource(R.drawable.splash_fundo), null,
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alignment = Alignment.Center,
        )
        Canvas(Modifier.fillMaxSize()) {
            brilhoDoChao(tempo, paleta, intensidade)
            FITAS.forEach { desenhar(it, tempo, paleta, intensidade, frente = false) }
        }
        Image(
            painterResource(R.drawable.splash_dancarina), null,
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alignment = Alignment.Center,
        )
        Canvas(Modifier.fillMaxSize()) {
            FITAS.forEach { desenhar(it, tempo, paleta, intensidade, frente = true) }
            particulas.forEach { p ->
                val piscar = 0.5f + 0.5f * sin(tempo * p.ritmo + p.fase)
                val x = ((p.x + tempo * 0.010f * (0.5f + p.ritmo * 0.3f)) % 1f) * size.width
                val y = (p.y - tempo * 0.008f * p.ritmo + 1f).mod(1f) * size.height
                val cor = paleta[p.cor % paleta.size]
                drawCircle(cor.copy(alpha = 0.16f * piscar * intensidade), p.raio * 3.4f, Offset(x, y), blendMode = BlendMode.Plus)
                drawCircle(Color.White.copy(alpha = 0.8f * piscar * intensidade), p.raio * 0.7f, Offset(x, y), blendMode = BlendMode.Plus)
            }
        }
    }
}

/** Escala e deslocamento para a imagem 756x1344 preencher a tela (mesmo que ContentScale.Crop). */
private class Mapa(val escala: Float, val dx: Float, val dy: Float) {
    fun p(o: Offset) = Offset(dx + o.x * escala, dy + o.y * escala)
}

private fun DrawScope.mapa(): Mapa {
    val e = max(size.width / LARGURA_IMG, size.height / ALTURA_IMG)
    return Mapa(e, (size.width - LARGURA_IMG * e) / 2f, (size.height - ALTURA_IMG * e) / 2f)
}

private fun DrawScope.brilhoDoChao(t: Float, paleta: List<Color>, intensidade: Float) {
    val m = mapa()
    val centro = m.p(Offset(380f, 1130f))
    val pulso = 0.5f + 0.5f * sin(t * 2.0f)
    drawOval(
        brush = Brush.radialGradient(
            listOf(paleta[0].copy(alpha = (0.22f + 0.16f * pulso) * intensidade), Color.Transparent),
            center = centro, radius = 330f * m.escala,
        ),
        topLeft = Offset(centro.x - 330f * m.escala, centro.y - 70f * m.escala),
        size = androidx.compose.ui.geometry.Size(660f * m.escala, 140f * m.escala),
        blendMode = BlendMode.Plus,
    )
}

private fun DrawScope.desenhar(f: Fita, t: Float, paleta: List<Color>, intensidade: Float, frente: Boolean) {
    val m = mapa()
    // Pontos que ondulam devagar; as pontas ondulam menos para não "soltar" a fita da cena.
    val n = f.pontos.size
    val pts = f.pontos.mapIndexed { i, o ->
        val peso = if (i == 0 || i == n - 1) 0.35f else 1f
        val a = t * f.velocidade * 1.3f + f.fase + i * 0.95f
        m.p(Offset(o.x + sin(a * 0.8f) * f.amplitude * 0.6f * peso, o.y + sin(a) * f.amplitude * peso))
    }

    val caminho = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (i in 0 until n - 1) {
            val p0 = pts[(i - 1).coerceAtLeast(0)]
            val p1 = pts[i]
            val p2 = pts[i + 1]
            val p3 = pts[(i + 2).coerceAtMost(n - 1)]
            cubicTo(
                p1.x + (p2.x - p0.x) / 6f, p1.y + (p2.y - p0.y) / 6f,
                p2.x - (p3.x - p1.x) / 6f, p2.y - (p3.y - p1.y) / 6f,
                p2.x, p2.y,
            )
        }
    }

    val medida = PathMeasure().apply { setPath(caminho, false) }
    val comprimento = medida.length
    fun cor(i: Int) = paleta[i % paleta.size]
    val brush = Brush.linearGradient(
        colors = listOf(cor(f.cor), cor(f.cor + 1), cor(f.cor + 2), cor(f.cor)),
        start = Offset(m.dx, m.dy + 200f * m.escala),
        end = Offset(m.dx + LARGURA_IMG * m.escala, m.dy + 1100f * m.escala),
    )

    // Trechos desenhados nesta camada: tudo (atrás) ou só os trechos "na frente".
    val trechos: List<ClosedFloatingPointRange<Float>> = if (frente) f.frente else listOf(0f..1f)
    val larguras = listOf(34f to 0.08f, 17f to 0.16f, 7.5f to 0.42f, 2.4f to 0.95f)
    trechos.forEach { r ->
        val seg = Path()
        medida.getSegment(comprimento * r.start, comprimento * r.endInclusive, seg, true)
        larguras.forEach { (w, a) ->
            val largura = w * m.escala * 0.55f * f.espessura.coerceAtLeast(0.5f)
            if (w < 3f) {
                drawPath(seg, Color.White.copy(alpha = a * intensidade), style = Stroke(largura, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
            } else {
                drawPath(seg, brush, alpha = a * intensidade, style = Stroke(largura, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
            }
        }
    }

    // Cometa de luz que percorre a fita, só na camada de trás para não duplicar.
    if (!frente) {
        val cabeca = ((t * 0.16f * f.velocidade + f.fase * 0.37f) % 1f)
        val ini = (cabeca - 0.14f).coerceAtLeast(0f)
        val cometa = Path()
        medida.getSegment(comprimento * ini, comprimento * cabeca, cometa, true)
        drawPath(cometa, cor(f.cor).copy(alpha = 0.6f * intensidade), style = Stroke(9f * m.escala * 0.55f, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
        drawPath(cometa, Color.White.copy(alpha = 0.95f * intensidade), style = Stroke(3f * m.escala * 0.55f, cap = StrokeCap.Round), blendMode = BlendMode.Plus)
    }
}
