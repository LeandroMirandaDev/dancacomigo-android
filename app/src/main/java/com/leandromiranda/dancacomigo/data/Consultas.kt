package com.leandromiranda.dancacomigo.data

/** Consultas de leitura sobre o [Banco]. Funções puras, fáceis de testar. */

fun Banco.usuarioLogado(): Usuario? = usuarios.firstOrNull { it.id == sessaoUsuarioId }

fun Banco.usuario(id: String): Usuario? = usuarios.firstOrNull { it.id == id }

fun Banco.nomeDe(id: String): String = usuario(id)?.nome ?: "Alguém da turma"

fun Banco.turmasDoProfessor(professorId: String): List<Turma> =
    turmas.filter { it.professorId == professorId }.sortedBy { it.nome }

fun Banco.turmasDoAluno(alunoId: String): List<Turma> =
    turmas.filter { alunoId in it.alunoIds }.sortedBy { it.nome }

fun Banco.turmasDe(usuario: Usuario): List<Turma> =
    if (usuario.papel == Papel.PROFESSOR) turmasDoProfessor(usuario.id) else turmasDoAluno(usuario.id)

fun Banco.alunosDaTurma(turmaId: String): List<Usuario> {
    val ids = turmas.firstOrNull { it.id == turmaId }?.alunoIds ?: return emptyList()
    return ids.mapNotNull { usuario(it) }.sortedBy { it.nome }
}

fun Banco.aulasDaTurma(turmaId: String): List<Aula> =
    aulas.filter { it.turmaId == turmaId }.sortedBy { it.dataHora }

fun Banco.aulasDasTurmas(turmaIds: Collection<String>): List<Aula> =
    aulas.filter { it.turmaId in turmaIds }.sortedBy { it.dataHora }

fun Banco.proximaAula(turmaIds: Collection<String>, agora: Long): Aula? =
    aulasDasTurmas(turmaIds).firstOrNull { it.dataHora >= agora }

fun Banco.recadosDasTurmas(turmaIds: Collection<String>): List<Recado> =
    recados.filter { it.turmaId in turmaIds }.sortedByDescending { it.criadoEm }

fun Banco.comentariosDoRecado(recadoId: String): List<Comentario> =
    comentarios.filter { it.recadoId == recadoId }.sortedBy { it.criadoEm }

fun Banco.musicasDasTurmas(turmaIds: Collection<String>): List<Musica> =
    musicas.filter { it.turmaId in turmaIds }.sortedByDescending { it.criadaEm }

fun Banco.bemEstarDaAula(aulaId: String): List<BemEstar> = bemEstar.filter { it.aulaId == aulaId }

fun Banco.bemEstarDe(aulaId: String, alunoId: String): BemEstar? =
    bemEstar.firstOrNull { it.aulaId == aulaId && it.alunoId == alunoId }

fun Banco.coreografiasDaTurma(turmaId: String): List<Coreografia> =
    coreografias.filter { it.turmaId == turmaId }.sortedByDescending { it.criadaEm }

fun Banco.coreografiasDasTurmas(turmaIds: Collection<String>, somenteFinalizadas: Boolean): List<Coreografia> =
    coreografias
        .filter { it.turmaId in turmaIds && (!somenteFinalizadas || it.finalizada) }
        .sortedByDescending { it.criadaEm }

/** Aulas já realizadas (com chamada feita) em que o aluno esteve presente e ainda não avaliou o bem-estar. */
fun Banco.aulasParaAvaliar(alunoId: String): List<Aula> =
    aulas.filter { alunoId in it.presentes && bemEstarDe(it.id, alunoId) == null }
        .sortedByDescending { it.dataHora }

/** Frequência (0..1) do aluno nas aulas com chamada feita da turma. */
fun Banco.frequenciaDoAluno(turmaId: String, alunoId: String): Float {
    val feitas = aulasDaTurma(turmaId).filter { it.chamadaFeita }
    if (feitas.isEmpty()) return 0f
    return feitas.count { alunoId in it.presentes }.toFloat() / feitas.size
}

fun Banco.frequenciaDaTurma(turmaId: String): Float {
    val feitas = aulasDaTurma(turmaId).filter { it.chamadaFeita }
    val total = turmas.firstOrNull { it.id == turmaId }?.alunoIds?.size ?: 0
    if (feitas.isEmpty() || total == 0) return 0f
    return feitas.sumOf { it.presentes.size }.toFloat() / (feitas.size * total)
}

fun Banco.bemEstarMedioDaTurma(turmaId: String): Float? {
    val ids = aulasDaTurma(turmaId).map { it.id }.toSet()
    val notas = bemEstar.filter { it.aulaId in ids }.map { it.nota }
    return if (notas.isEmpty()) null else notas.average().toFloat()
}

/** "Quarta · 15h" ou "Quarta · horário a definir". */
fun Turma.quando(): String =
    if (horario.isBlank()) "$diaSemana · horário a definir" else "$diaSemana · $horario"
