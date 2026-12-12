package com.leandromiranda.dancacomigo.pose

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.leandromiranda.dancacomigo.data.Articulacao
import com.leandromiranda.dancacomigo.data.Ponto
import com.leandromiranda.dancacomigo.data.Quadro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.coroutineContext
import kotlin.math.max

data class ResultadoDaAnalise(
    val quadros: List<Quadro>,
    val duracaoMs: Long,
    val proporcao: Float,
    val intervaloMs: Long,
    val resumo: String,
    val visaoIndisponivel: Boolean,
) {
    val quadrosComPessoa: Int get() = quadros.count { it.pontos.isNotEmpty() }
    val encontrouPessoa: Boolean get() = quadrosComPessoa >= 3
}

/**
 * Lê o vídeo quadro a quadro (a cada [intervaloMs]) e detecta o corpo com o ML Kit Pose Detection,
 * que roda no próprio aparelho. Equivalente ao `VNDetectHumanBodyPoseRequest` da versão iOS.
 */
class AnalisadorDePose {

    private val detector: PoseDetector by lazy {
        val opcoes = AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.SINGLE_IMAGE_MODE)
            .build()
        PoseDetection.getClient(opcoes)
    }

    suspend fun analisar(
        arquivo: File,
        intervaloMs: Long = 250,
        progresso: (Float) -> Unit = {},
    ): ResultadoDaAnalise = withContext(Dispatchers.Default) {
        val leitor = MediaMetadataRetriever()
        try {
            leitor.setDataSource(arquivo.absolutePath)
            val duracao = leitor.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val quadros = mutableListOf<Quadro>()
            var proporcao = 9f / 16f
            var falhasSeguidas = 0
            var algumaVezFuncionou = false
            var ultimoErro: String? = null
            var lidos = 0

            var tempo = 0L
            while (tempo <= duracao) {
                coroutineContext.ensureActive()
                val bruto = leitor.getFrameAtTime(tempo * 1000, MediaMetadataRetriever.OPTION_CLOSEST)
                if (bruto != null) {
                    lidos++
                    val quadroReduzido = reduzir(bruto, 720)
                    if (bruto !== quadroReduzido) bruto.recycle()
                    proporcao = quadroReduzido.width.toFloat() / quadroReduzido.height.toFloat()
                    try {
                        val pose = Tasks.await(detector.process(InputImage.fromBitmap(quadroReduzido, 0)))
                        val pontos = extrair(pose.allPoseLandmarks, quadroReduzido.width, quadroReduzido.height)
                        quadros += Quadro(tempo, pontos)
                        if (pontos.isNotEmpty()) algumaVezFuncionou = true
                        falhasSeguidas = 0
                    } catch (e: Exception) {
                        ultimoErro = e.message ?: e.javaClass.simpleName
                        falhasSeguidas++
                        quadros += Quadro(tempo)
                    }
                    quadroReduzido.recycle()
                    // Se o detector falha várias vezes seguidas sem nunca ter funcionado, para cedo.
                    if (falhasSeguidas >= 3 && !algumaVezFuncionou) break
                }
                tempo += intervaloMs
                progresso((tempo.toFloat() / max(1L, duracao)).coerceIn(0f, 1f))
            }

            val comPessoa = quadros.count { it.pontos.isNotEmpty() }
            val indisponivel = !algumaVezFuncionou && ultimoErro != null
            val resumo = buildString {
                append("$lidos quadros lidos, $comPessoa com pessoa detectada.")
                if (ultimoErro != null) append(" Último erro: $ultimoErro")
            }
            ResultadoDaAnalise(quadros, duracao, proporcao, intervaloMs, resumo, indisponivel)
        } finally {
            runCatching { leitor.release() }
        }
    }

    fun fechar() {
        runCatching { detector.close() }
    }

    private fun reduzir(origem: Bitmap, ladoMaior: Int): Bitmap {
        val maior = max(origem.width, origem.height)
        if (maior <= ladoMaior) return origem
        val escala = ladoMaior.toFloat() / maior
        return Bitmap.createScaledBitmap(
            origem,
            (origem.width * escala).toInt().coerceAtLeast(1),
            (origem.height * escala).toInt().coerceAtLeast(1),
            true,
        )
    }

    private fun extrair(landmarks: List<PoseLandmark>, largura: Int, altura: Int): Map<Articulacao, Ponto> {
        val porTipo = landmarks.associateBy { it.landmarkType }
        val resultado = mutableMapOf<Articulacao, Ponto>()
        for ((articulacao, tipo) in MAPA) {
            val marco = porTipo[tipo] ?: continue
            if (marco.inFrameLikelihood < CONFIANCA_MINIMA) continue
            resultado[articulacao] = Ponto(
                (marco.position.x / largura).coerceIn(0f, 1f),
                (marco.position.y / altura).coerceIn(0f, 1f),
            )
        }
        // Menos de 5 pontos confiáveis não é uma pessoa de verdade.
        return if (resultado.size >= 5) resultado else emptyMap()
    }

    companion object {
        private const val CONFIANCA_MINIMA = 0.5f

        private val MAPA = mapOf(
            Articulacao.OMBRO_E to PoseLandmark.LEFT_SHOULDER,
            Articulacao.OMBRO_D to PoseLandmark.RIGHT_SHOULDER,
            Articulacao.COTOVELO_E to PoseLandmark.LEFT_ELBOW,
            Articulacao.COTOVELO_D to PoseLandmark.RIGHT_ELBOW,
            Articulacao.PULSO_E to PoseLandmark.LEFT_WRIST,
            Articulacao.PULSO_D to PoseLandmark.RIGHT_WRIST,
            Articulacao.QUADRIL_E to PoseLandmark.LEFT_HIP,
            Articulacao.QUADRIL_D to PoseLandmark.RIGHT_HIP,
            Articulacao.JOELHO_E to PoseLandmark.LEFT_KNEE,
            Articulacao.JOELHO_D to PoseLandmark.RIGHT_KNEE,
            Articulacao.TORNOZELO_E to PoseLandmark.LEFT_ANKLE,
            Articulacao.TORNOZELO_D to PoseLandmark.RIGHT_ANKLE,
        )
    }
}
