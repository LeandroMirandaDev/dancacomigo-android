package com.leandromiranda.dancacomigo.data

import kotlinx.coroutines.flow.StateFlow

class ErroApp(val tipo: Tipo, mensagem: String) : Exception(mensagem) {
    enum class Tipo {
        CONTA_NAO_ENCONTRADA, SENHA_INCORRETA, EMAIL_EM_USO,
        CODIGO_INVALIDO, CAMPOS_INVALIDOS, SEM_PERMISSAO, LIMITE, GENERICO,
    }
}

/**
 * Regras de negócio do app. Tudo local: lê e grava no [BancoLocal].
 * As funções lançam [ErroApp] com mensagens prontas para mostrar na tela.
 */
class Repositorio(
    private val banco: BancoLocal,
    private val videos: ArmazenamentoLocal,
) {
    val estado: StateFlow<Banco> = banco.estado

    private val atual: Banco get() = banco.estado.value

    fun usuarioAtual(): Usuario? = atual.usuarioLogado()

    // ---------------------------------------------------------------- Conta

    fun entrar(email: String, senha: String): Usuario {
        val e = email.trim().lowercase()
        if (e.isEmpty() || senha.isEmpty()) {
            throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Preencha o e-mail e a senha.")
        }
        val usuario = atual.usuarios.firstOrNull { it.email == e }
            ?: throw ErroApp(ErroApp.Tipo.CONTA_NAO_ENCONTRADA, "Não encontramos uma conta com este e-mail.")
        if (Seguranca.hash(senha, usuario.sal) != usuario.senhaHash) {
            throw ErroApp(ErroApp.Tipo.SENHA_INCORRETA, "Senha incorreta. Tente de novo.")
        }
        banco.alterar { it.copy(sessaoUsuarioId = usuario.id) }
        return usuario
    }

    fun sair() {
        banco.alterar { it.copy(sessaoUsuarioId = null) }
    }

    fun cadastrarAluno(nome: String, email: String, senha: String, codigoConvite: String): Usuario {
        validarCadastro(nome, email, senha)
        val turma = atual.turmas.firstOrNull {
            it.codigoConvite == Seguranca.normalizarCodigo(codigoConvite)
        } ?: throw ErroApp(ErroApp.Tipo.CODIGO_INVALIDO, "Código de convite não encontrado. Confira com o professor.")
        val usuario = novoUsuario(nome, email, senha, Papel.ALUNO)
        banco.alterar { b ->
            b.copy(
                usuarios = b.usuarios + usuario,
                turmas = b.turmas.map { if (it.id == turma.id) it.copy(alunoIds = it.alunoIds + usuario.id) else it },
                sessaoUsuarioId = usuario.id,
            )
        }
        return usuario
    }

    /** A primeira conta de professor do aparelho não precisa de código; as seguintes, sim. */
    fun primeiroProfessor(): Boolean = atual.usuarios.none { it.papel == Papel.PROFESSOR }

    fun cadastrarProfessor(nome: String, email: String, senha: String, codigo: String): Usuario {
        validarCadastro(nome, email, senha)
        val primeiro = primeiroProfessor()
        val codigoValido = if (primeiro) null else {
            val normalizado = Seguranca.normalizarCodigo(codigo)
            atual.codigosProfessor.firstOrNull {
                Seguranca.normalizarCodigo(it.codigo) == normalizado && !it.usado
            } ?: throw ErroApp(
                ErroApp.Tipo.CODIGO_INVALIDO,
                "Código de professor inválido ou já utilizado.",
            )
        }
        val usuario = novoUsuario(nome, email, senha, Papel.PROFESSOR)
        banco.alterar { b ->
            b.copy(
                usuarios = b.usuarios + usuario,
                codigosProfessor = b.codigosProfessor.map {
                    if (codigoValido != null && it.codigo == codigoValido.codigo) it.copy(usado = true, usadoPor = usuario.id) else it
                },
                sessaoUsuarioId = usuario.id,
            )
        }
        return usuario
    }

    /** Professor gera um código de uso único para convidar outro professor. */
    fun gerarCodigoDeProfessor(): String {
        exigirUsuario(Papel.PROFESSOR)
        var c: String
        do {
            c = Seguranca.codigo(6)
        } while (atual.codigosProfessor.any { it.codigo == c })
        banco.alterar { it.copy(codigosProfessor = it.codigosProfessor + CodigoProfessor(c)) }
        return c
    }

    private fun validarCadastro(nome: String, email: String, senha: String) {
        if (nome.trim().length < 2) throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Informe seu nome.")
        val e = email.trim().lowercase()
        if (!e.contains("@") || !e.contains(".")) throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "E-mail inválido.")
        if (senha.length < 6) throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "A senha precisa ter ao menos 6 caracteres.")
        if (atual.usuarios.any { it.email == e }) {
            throw ErroApp(ErroApp.Tipo.EMAIL_EM_USO, "Já existe uma conta com este e-mail. Tente entrar.")
        }
    }

    private fun novoUsuario(nome: String, email: String, senha: String, papel: Papel): Usuario {
        val sal = Seguranca.novoSal()
        return Usuario(
            id = Seguranca.novoId(),
            nome = nome.trim(),
            email = email.trim().lowercase(),
            senhaHash = Seguranca.hash(senha, sal),
            sal = sal,
            papel = papel,
            criadoEm = System.currentTimeMillis(),
        )
    }

    /** Aluno já logado entra em mais uma turma usando um código de convite. */
    fun entrarNaTurma(codigoConvite: String): Turma {
        val usuario = exigirUsuario(Papel.ALUNO)
        val turma = atual.turmas.firstOrNull { it.codigoConvite == Seguranca.normalizarCodigo(codigoConvite) }
            ?: throw ErroApp(ErroApp.Tipo.CODIGO_INVALIDO, "Código de convite não encontrado.")
        if (usuario.id in turma.alunoIds) throw ErroApp(ErroApp.Tipo.GENERICO, "Você já faz parte desta turma.")
        banco.alterar { b ->
            b.copy(turmas = b.turmas.map { if (it.id == turma.id) it.copy(alunoIds = it.alunoIds + usuario.id) else it })
        }
        return turma
    }

    // ---------------------------------------------------------------- Turmas

    fun criarTurma(nome: String, descricao: String, diaSemana: String, horario: String): Turma {
        val prof = exigirUsuario(Papel.PROFESSOR)
        if (nome.isBlank()) throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Dê um nome para a turma.")
        val turma = Turma(
            id = Seguranca.novoId(),
            nome = nome.trim(),
            descricao = descricao.trim(),
            professorId = prof.id,
            codigoConvite = codigoDeConviteLivre(),
            diaSemana = diaSemana.trim(),
            horario = horario.trim(),
            criadaEm = System.currentTimeMillis(),
        )
        banco.alterar { it.copy(turmas = it.turmas + turma) }
        return turma
    }

    fun gerarNovoConvite(turmaId: String) {
        exigirDonoDaTurma(turmaId)
        val novo = codigoDeConviteLivre()
        banco.alterar { b -> b.copy(turmas = b.turmas.map { if (it.id == turmaId) it.copy(codigoConvite = novo) else it }) }
    }

    fun excluirTurma(turmaId: String) {
        exigirDonoDaTurma(turmaId)
        val b = atual
        b.coreografiasDaTurma(turmaId).flatMap { it.steps }.forEach { videos.remover(it.videoArquivo) }
        val recadoIds = b.recados.filter { it.turmaId == turmaId }.map { it.id }.toSet()
        val aulaIds = b.aulas.filter { it.turmaId == turmaId }.map { it.id }.toSet()
        banco.alterar {
            it.copy(
                turmas = it.turmas.filterNot { t -> t.id == turmaId },
                aulas = it.aulas.filterNot { a -> a.turmaId == turmaId },
                recados = it.recados.filterNot { r -> r.turmaId == turmaId },
                comentarios = it.comentarios.filterNot { c -> c.recadoId in recadoIds },
                musicas = it.musicas.filterNot { m -> m.turmaId == turmaId },
                bemEstar = it.bemEstar.filterNot { e -> e.aulaId in aulaIds },
                coreografias = it.coreografias.filterNot { c -> c.turmaId == turmaId },
            )
        }
    }

    private fun codigoDeConviteLivre(): String {
        var c: String
        do {
            c = Seguranca.codigo(6)
        } while (atual.turmas.any { it.codigoConvite == c })
        return c
    }

    // ---------------------------------------------------------------- Aulas e chamada

    fun criarAula(turmaId: String, titulo: String, dataHora: Long): Aula {
        exigirDonoDaTurma(turmaId)
        if (titulo.isBlank()) throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Dê um título para a aula.")
        val aula = Aula(Seguranca.novoId(), turmaId, titulo.trim(), dataHora)
        banco.alterar { it.copy(aulas = it.aulas + aula) }
        return aula
    }

    fun salvarChamada(aulaId: String, presentes: List<String>) {
        val aula = atual.aulas.firstOrNull { it.id == aulaId } ?: return
        exigirDonoDaTurma(aula.turmaId)
        banco.alterar { b ->
            b.copy(aulas = b.aulas.map { if (it.id == aulaId) it.copy(presentes = presentes, chamadaFeita = true) else it })
        }
    }

    // ---------------------------------------------------------------- Mural, comentários, músicas

    fun publicarRecado(turmaId: String, titulo: String, texto: String): Recado {
        val prof = exigirDonoDaTurma(turmaId)
        if (titulo.isBlank() || texto.isBlank()) {
            throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Preencha o título e a mensagem.")
        }
        val recado = Recado(Seguranca.novoId(), turmaId, prof.id, titulo.trim(), texto.trim(), System.currentTimeMillis())
        banco.alterar { it.copy(recados = it.recados + recado) }
        return recado
    }

    fun removerRecado(recadoId: String) {
        val recado = atual.recados.firstOrNull { it.id == recadoId } ?: return
        exigirDonoDaTurma(recado.turmaId)
        banco.alterar {
            it.copy(
                recados = it.recados.filterNot { r -> r.id == recadoId },
                comentarios = it.comentarios.filterNot { c -> c.recadoId == recadoId },
            )
        }
    }

    fun comentar(recadoId: String, texto: String) {
        val usuario = exigirUsuario(null)
        if (texto.isBlank()) return
        val c = Comentario(Seguranca.novoId(), recadoId, usuario.id, texto.trim(), System.currentTimeMillis())
        banco.alterar { it.copy(comentarios = it.comentarios + c) }
    }

    fun adicionarMusica(turmaId: String, titulo: String, artista: String, link: String) {
        val usuario = exigirUsuario(null)
        if (titulo.isBlank()) throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Informe o nome da música.")
        val m = Musica(Seguranca.novoId(), turmaId, usuario.id, titulo.trim(), artista.trim(), link.trim(), System.currentTimeMillis())
        banco.alterar { it.copy(musicas = it.musicas + m) }
    }

    fun removerMusica(musicaId: String) {
        val usuario = exigirUsuario(null)
        val musica = atual.musicas.firstOrNull { it.id == musicaId } ?: return
        val dono = musica.autorId == usuario.id ||
            atual.turmas.any { it.id == musica.turmaId && it.professorId == usuario.id }
        if (!dono) throw ErroApp(ErroApp.Tipo.SEM_PERMISSAO, "Você só pode remover músicas que você adicionou.")
        banco.alterar { it.copy(musicas = it.musicas.filterNot { m -> m.id == musicaId }) }
    }

    // ---------------------------------------------------------------- Bem-estar

    fun registrarBemEstar(aulaId: String, nota: Int, comentario: String) {
        val aluno = exigirUsuario(Papel.ALUNO)
        val registro = BemEstar(
            id = Seguranca.novoId(),
            aulaId = aulaId,
            alunoId = aluno.id,
            nota = nota.coerceIn(1, 5),
            comentario = comentario.trim(),
            criadoEm = System.currentTimeMillis(),
        )
        banco.alterar { b ->
            b.copy(bemEstar = b.bemEstar.filterNot { it.aulaId == aulaId && it.alunoId == aluno.id } + registro)
        }
    }

    // ---------------------------------------------------------------- Coreografias (steps)

    fun criarCoreografia(turmaId: String, nome: String): Coreografia {
        val prof = exigirDonoDaTurma(turmaId)
        if (nome.isBlank()) throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Dê um nome para a coreografia.")
        val c = Coreografia(Seguranca.novoId(), turmaId, prof.id, nome.trim(), criadaEm = System.currentTimeMillis())
        banco.alterar { it.copy(coreografias = it.coreografias + c) }
        return c
    }

    /** Salva um step aprovado ao final da coreografia (no máximo [Coreografia.MAX_STEPS]). */
    fun salvarStepAprovado(coreografiaId: String, step: Step) {
        val coreo = coreografiaEditavel(coreografiaId)
        if (coreo.steps.size >= Coreografia.MAX_STEPS) {
            throw ErroApp(ErroApp.Tipo.LIMITE, "Cada coreografia tem no máximo ${Coreografia.MAX_STEPS} steps.")
        }
        val novo = step.copy(ordem = coreo.steps.size + 1)
        banco.alterar { b ->
            b.copy(coreografias = b.coreografias.map { if (it.id == coreografiaId) it.copy(steps = it.steps + novo) else it })
        }
    }

    fun excluirStep(coreografiaId: String, stepId: String) {
        val coreo = coreografiaEditavel(coreografiaId)
        coreo.steps.firstOrNull { it.id == stepId }?.let { videos.remover(it.videoArquivo) }
        banco.alterar { b ->
            b.copy(
                coreografias = b.coreografias.map { c ->
                    if (c.id != coreografiaId) c
                    else c.copy(
                        steps = c.steps.filterNot { it.id == stepId }
                            .mapIndexed { i, s -> s.copy(ordem = i + 1) },
                    )
                },
            )
        }
    }

    fun finalizarCoreografia(coreografiaId: String) {
        val coreo = coreografiaEditavel(coreografiaId)
        if (coreo.steps.isEmpty()) {
            throw ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Aprove ao menos um step antes de terminar.")
        }
        banco.alterar { b ->
            b.copy(coreografias = b.coreografias.map { if (it.id == coreografiaId) it.copy(finalizada = true) else it })
        }
    }

    fun excluirCoreografia(coreografiaId: String) {
        val coreo = atual.coreografias.firstOrNull { it.id == coreografiaId } ?: return
        exigirDonoDaTurma(coreo.turmaId)
        coreo.steps.forEach { videos.remover(it.videoArquivo) }
        banco.alterar { it.copy(coreografias = it.coreografias.filterNot { c -> c.id == coreografiaId }) }
    }

    private fun coreografiaEditavel(id: String): Coreografia {
        val coreo = atual.coreografias.firstOrNull { it.id == id }
            ?: throw ErroApp(ErroApp.Tipo.GENERICO, "Coreografia não encontrada.")
        exigirDonoDaTurma(coreo.turmaId)
        if (coreo.finalizada) throw ErroApp(ErroApp.Tipo.GENERICO, "Esta coreografia já foi terminada.")
        return coreo
    }

    // ---------------------------------------------------------------- Dados

    /** Apaga tudo o que está salvo no aparelho (contas, turmas, vídeos). */
    fun apagarTudo() {
        videos.limparTudo()
        banco.redefinir(Banco())
    }

    // ---------------------------------------------------------------- Permissões

    private fun exigirUsuario(papel: Papel?): Usuario {
        val u = atual.usuarioLogado() ?: throw ErroApp(ErroApp.Tipo.SEM_PERMISSAO, "Entre na sua conta primeiro.")
        if (papel != null && u.papel != papel) {
            throw ErroApp(ErroApp.Tipo.SEM_PERMISSAO, "Esta ação não está disponível para o seu perfil.")
        }
        return u
    }

    private fun exigirDonoDaTurma(turmaId: String): Usuario {
        val u = exigirUsuario(Papel.PROFESSOR)
        val turma = atual.turmas.firstOrNull { it.id == turmaId }
            ?: throw ErroApp(ErroApp.Tipo.GENERICO, "Turma não encontrada.")
        if (turma.professorId != u.id) throw ErroApp(ErroApp.Tipo.SEM_PERMISSAO, "Esta turma pertence a outro professor.")
        return u
    }
}
