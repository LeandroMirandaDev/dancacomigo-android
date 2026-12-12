package com.leandromiranda.dancacomigo.pose

import com.leandromiranda.dancacomigo.data.Articulacao
import com.leandromiranda.dancacomigo.data.ParteDoCorpo
import com.leandromiranda.dancacomigo.data.Ponto
import com.leandromiranda.dancacomigo.data.Quadro
import com.leandromiranda.dancacomigo.data.Sensibilidade
import com.leandromiranda.dancacomigo.data.Seta
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

typealias Pose = Map<Articulacao, Ponto>

/**
 * Transforma as poses detectadas em setas de movimento.
 *
 * A pose de cada quadro é comparada com a pose ~0,45 s depois: se mãos, joelhos ou pés
 * se deslocam mais que um limite, desenha-se uma seta apontando para onde vão.
 * A sensibilidade só muda o limite, então as setas são recalculadas na hora, sem reprocessar o vídeo.
 */
object GeradorDeSetas {

    private const val ANTECEDENCIA_MS = 450L
    private const val LIMITE_MAO_PE = 0.045f
    private const val LIMITE_JOELHO = 0.06f
    private const val TAMANHO_MAXIMO = 0.2f

    private val ALVOS = listOf(
        Articulacao.PULSO_E to ParteDoCorpo.MAO,
        Articulacao.PULSO_D to ParteDoCorpo.MAO,
        Articulacao.JOELHO_E to ParteDoCorpo.JOELHO,
        Articulacao.JOELHO_D to ParteDoCorpo.JOELHO,
        Articulacao.TORNOZELO_E to ParteDoCorpo.PE,
        Articulacao.TORNOZELO_D to ParteDoCorpo.PE,
    )

    /** Suaviza o tremido da detecção com a média de até três quadros vizinhos. */
    fun suavizar(quadros: List<Quadro>): List<Pose> {
        return quadros.indices.map { i ->
            val janela = quadros.subList(max(0, i - 1), min(quadros.size, i + 2))
            Articulacao.entries.mapNotNull { art ->
                val pontos = janela.mapNotNull { it.pontos[art] }
                if (pontos.isEmpty()) null
                else art to Ponto(pontos.map { it.x }.average().toFloat(), pontos.map { it.y }.average().toFloat())
            }.toMap()
        }
    }

    fun gerar(
        poses: List<Pose>,
        indice: Int,
        intervaloMs: Long,
        proporcao: Float,
        sensibilidade: Sensibilidade,
    ): List<Seta> {
        if (poses.isEmpty()) return emptyList()
        val passos = max(1, (ANTECEDENCIA_MS / max(1L, intervaloMs)).toInt())
        val i = indice.coerceIn(0, poses.lastIndex)
        val j = min(poses.lastIndex, i + passos)
        if (j == i) return emptyList()
        val antes = poses[i]
        val depois = poses[j]
        return ALVOS.mapNotNull { (articulacao, parte) ->
            val p0 = antes[articulacao] ?: return@mapNotNull null
            val p1 = depois[articulacao] ?: return@mapNotNull null
            val dx = (p1.x - p0.x) * proporcao
            val dy = p1.y - p0.y
            val distancia = hypot(dx, dy)
            val base = if (parte == ParteDoCorpo.JOELHO) LIMITE_JOELHO else LIMITE_MAO_PE
            if (distancia < base * sensibilidade.fator) {
                null
            } else {
                val escala = min(1f, TAMANHO_MAXIMO / distancia)
                Seta(
                    de = p0,
                    para = Ponto(p0.x + (p1.x - p0.x) * escala, p0.y + (p1.y - p0.y) * escala),
                    parte = parte,
                )
            }
        }
    }
}
