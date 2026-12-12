package com.leandromiranda.dancacomigo.data

import kotlinx.serialization.Serializable

@Serializable
enum class Papel { PROFESSOR, ALUNO }

@Serializable
data class Usuario(
    val id: String,
    val nome: String,
    val email: String,
    val senhaHash: String,
    val sal: String,
    val papel: Papel,
    val criadoEm: Long,
)

@Serializable
data class Turma(
    val id: String,
    val nome: String,
    val descricao: String,
    val professorId: String,
    val codigoConvite: String,
    val diaSemana: String,
    val horario: String,
    val alunoIds: List<String> = emptyList(),
    val criadaEm: Long,
)

@Serializable
data class Aula(
    val id: String,
    val turmaId: String,
    val titulo: String,
    val dataHora: Long,
    val presentes: List<String> = emptyList(),
    val chamadaFeita: Boolean = false,
)

@Serializable
data class Recado(
    val id: String,
    val turmaId: String,
    val autorId: String,
    val titulo: String,
    val texto: String,
    val criadoEm: Long,
)

@Serializable
data class Comentario(
    val id: String,
    val recadoId: String,
    val autorId: String,
    val texto: String,
    val criadoEm: Long,
)

@Serializable
data class Musica(
    val id: String,
    val turmaId: String,
    val autorId: String,
    val titulo: String,
    val artista: String,
    val link: String = "",
    val criadaEm: Long,
)

@Serializable
data class BemEstar(
    val id: String,
    val aulaId: String,
    val alunoId: String,
    /** De 1 (muito mal) a 5 (muito bem). */
    val nota: Int,
    val comentario: String = "",
    val criadoEm: Long,
)

// ---------- Coreografia por steps ----------

@Serializable
enum class Articulacao {
    OMBRO_E, OMBRO_D, COTOVELO_E, COTOVELO_D, PULSO_E, PULSO_D,
    QUADRIL_E, QUADRIL_D, JOELHO_E, JOELHO_D, TORNOZELO_E, TORNOZELO_D,
}

@Serializable
enum class ParteDoCorpo(val rotulo: String) {
    MAO("Mãos"), JOELHO("Joelhos"), PE("Pés"),
}

@Serializable
enum class Sensibilidade(val rotulo: String, val fator: Float) {
    MENOS("Menos setas", 1.6f),
    NORMAL("Normal", 1.0f),
    MAIS("Mais setas", 0.6f),
}

/** Coordenadas normalizadas (0..1) em relação à largura e à altura do vídeo. */
@Serializable
data class Ponto(val x: Float, val y: Float)

@Serializable
data class Seta(val de: Ponto, val para: Ponto, val parte: ParteDoCorpo)

@Serializable
data class Quadro(
    val tempoMs: Long,
    val pontos: Map<Articulacao, Ponto> = emptyMap(),
)

@Serializable
data class Step(
    val id: String,
    val ordem: Int,
    val titulo: String,
    val videoArquivo: String,
    val duracaoMs: Long,
    /** largura / altura do vídeo já com a rotação aplicada. */
    val proporcao: Float,
    val intervaloMs: Long = 250,
    val quadros: List<Quadro> = emptyList(),
    val sensibilidade: Sensibilidade = Sensibilidade.NORMAL,
    val resumoDaAnalise: String = "",
    val semDeteccao: Boolean = false,
)

@Serializable
data class Coreografia(
    val id: String,
    val turmaId: String,
    val autorId: String,
    val nome: String,
    val steps: List<Step> = emptyList(),
    val finalizada: Boolean = false,
    val criadaEm: Long,
) {
    companion object {
        const val MAX_STEPS = 4
    }
}

@Serializable
data class CodigoProfessor(
    val codigo: String,
    val usado: Boolean = false,
    val usadoPor: String? = null,
)

@Serializable
data class Banco(
    val usuarios: List<Usuario> = emptyList(),
    val turmas: List<Turma> = emptyList(),
    val aulas: List<Aula> = emptyList(),
    val recados: List<Recado> = emptyList(),
    val comentarios: List<Comentario> = emptyList(),
    val musicas: List<Musica> = emptyList(),
    val bemEstar: List<BemEstar> = emptyList(),
    val coreografias: List<Coreografia> = emptyList(),
    val codigosProfessor: List<CodigoProfessor> = emptyList(),
    val sessaoUsuarioId: String? = null,
)
