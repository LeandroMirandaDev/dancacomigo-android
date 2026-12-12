package com.leandromiranda.dancacomigo.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.data.Aula
import com.leandromiranda.dancacomigo.data.ErroApp
import com.leandromiranda.dancacomigo.data.Turma
import com.leandromiranda.dancacomigo.data.quando
import com.leandromiranda.dancacomigo.data.alunosDaTurma
import com.leandromiranda.dancacomigo.data.aulasDaTurma
import com.leandromiranda.dancacomigo.data.comentariosDoRecado
import com.leandromiranda.dancacomigo.data.musicasDasTurmas
import com.leandromiranda.dancacomigo.data.nomeDe
import com.leandromiranda.dancacomigo.data.recadosDasTurmas
import com.leandromiranda.dancacomigo.ui.Formatos
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.compartilharTexto
import com.leandromiranda.dancacomigo.ui.componentes.Avatar
import com.leandromiranda.dancacomigo.ui.componentes.BotaoPrimario
import com.leandromiranda.dancacomigo.ui.componentes.BotaoSecundario
import com.leandromiranda.dancacomigo.ui.componentes.Cabecalho
import com.leandromiranda.dancacomigo.ui.componentes.CampoDeTexto
import com.leandromiranda.dancacomigo.ui.componentes.Cartao
import com.leandromiranda.dancacomigo.ui.componentes.EstadoVazio
import com.leandromiranda.dancacomigo.ui.componentes.FundoDeTela
import com.leandromiranda.dancacomigo.ui.componentes.MensagemDeErro
import com.leandromiranda.dancacomigo.ui.componentes.Opcao
import com.leandromiranda.dancacomigo.ui.componentes.Selo
import com.leandromiranda.dancacomigo.ui.tentar
import java.util.Calendar

private enum class SecaoDaTurma(val rotulo: String) { AULAS("Aulas"), MURAL("Mural"), MUSICAS("Músicas"), ALUNOS("Alunos") }

/** Detalhe da turma para o professor: aulas, mural, músicas e alunos. */
@Composable
fun TurmaDetalheTela(
    turmaId: String,
    aoVoltar: () -> Unit,
    aoAbrirChamada: (String) -> Unit,
    aoAbrirRecado: (String) -> Unit,
) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val turma = banco.turmas.firstOrNull { it.id == turmaId }
    val contexto = LocalContext.current
    val area = LocalClipboardManager.current
    var secao by remember { mutableStateOf(SecaoDaTurma.AULAS) }
    var novaAula by remember { mutableStateOf(false) }
    var novoRecado by remember { mutableStateOf(false) }
    var novaMusica by remember { mutableStateOf(false) }
    var confirmandoExclusao by remember { mutableStateOf(false) }

    if (turma == null) {
        FundoDeTela { Cabecalho("Turma não encontrada", aoVoltar = aoVoltar) }
        return
    }

    FundoDeTela {
        Column(Modifier.fillMaxSize()) {
            Cabecalho(turma.nome, subtitulo = turma.quando(), aoVoltar = aoVoltar) {
                IconButton(onClick = { confirmandoExclusao = true }) {
                    Icon(Icons.Rounded.Delete, "Excluir turma", tint = MaterialTheme.colorScheme.error)
                }
            }

            Cartao(Modifier.padding(horizontal = 20.dp)) {
                Row(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Código de convite", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(turma.codigoConvite, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { area.setText(AnnotatedString(turma.codigoConvite)) }) {
                        Icon(Icons.Rounded.ContentCopy, "Copiar")
                    }
                    IconButton(onClick = {
                        contexto.compartilharTexto("Entre na turma ${turma.nome} do Dança Comigo com o código ${turma.codigoConvite}")
                    }) { Icon(Icons.Rounded.Share, "Compartilhar") }
                    IconButton(onClick = { repo.gerarNovoConvite(turma.id) }) { Icon(Icons.Rounded.Refresh, "Novo código") }
                }
            }

            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) { SecaoDaTurma.entries.forEach { Opcao(it.rotulo, it == secao, { secao = it }) } }

            Box(Modifier.weight(1f)) {
                when (secao) {
                    SecaoDaTurma.AULAS -> AulasDaTurma(turma.id, { novaAula = true }, aoAbrirChamada)
                    SecaoDaTurma.MURAL -> MuralDaTurma(turma.id, { novoRecado = true }, aoAbrirRecado)
                    SecaoDaTurma.MUSICAS -> MusicasDaTurma(turma.id, { novaMusica = true })
                    SecaoDaTurma.ALUNOS -> AlunosDaTurma(turma.id)
                }
            }
        }
    }

    if (novaAula) DialogoNovaAula(turma.id) { novaAula = false }
    if (novoRecado) DialogoNovoRecado(turma.id) { novoRecado = false }
    if (novaMusica) DialogoNovaMusica(listOf(turma)) { novaMusica = false }
    if (confirmandoExclusao) {
        AlertDialog(
            onDismissRequest = { confirmandoExclusao = false },
            title = { Text("Excluir turma?") },
            text = { Text("A turma, as aulas, os recados e as coreografias dela serão apagados. Essa ação não pode ser desfeita.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoExclusao = false
                    repo.excluirTurma(turma.id)
                    aoVoltar()
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmandoExclusao = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun AulasDaTurma(turmaId: String, aoNovaAula: () -> Unit, aoAbrirChamada: (String) -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val aulas = banco.aulasDaTurma(turmaId)
    val agora = System.currentTimeMillis()
    val total = banco.turmas.firstOrNull { it.id == turmaId }?.alunoIds?.size ?: 0

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { BotaoPrimario("Marcar nova aula", aoNovaAula, icone = Icons.Rounded.Add) }
        if (aulas.isEmpty()) {
            item { EstadoVazio(Icons.Rounded.Event, "Nenhuma aula marcada", "Marque a primeira aula para poder fazer a chamada.") }
        }
        items(aulas.sortedByDescending { it.dataHora }, key = { it.id }) { aula ->
            Cartao(aoClicar = { aoAbrirChamada(aula.id) }) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(aula.titulo, style = MaterialTheme.typography.titleMedium)
                        Text(Formatos.dataHora(aula.dataHora), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    when {
                        aula.chamadaFeita -> Selo("${aula.presentes.size}/$total presentes", cor = MaterialTheme.colorScheme.secondary)
                        aula.dataHora > agora -> Selo("Em breve")
                        else -> Selo("Fazer chamada", cor = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}

@Composable
private fun MuralDaTurma(turmaId: String, aoNovoRecado: () -> Unit, aoAbrirRecado: (String) -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val recados = banco.recadosDasTurmas(listOf(turmaId))
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { BotaoPrimario("Novo recado", aoNovoRecado, icone = Icons.Rounded.Add) }
        if (recados.isEmpty()) {
            item { EstadoVazio(Icons.Rounded.Campaign, "Mural vazio", "Os recados que você publicar aparecem aqui e para os alunos da turma.") }
        }
        items(recados, key = { it.id }) { recado ->
            val comentarios = banco.comentariosDoRecado(recado.id).size
            Cartao(aoClicar = { aoAbrirRecado(recado.id) }) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(recado.titulo, style = MaterialTheme.typography.titleMedium)
                    Text(recado.texto, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${Formatos.relativo(recado.criadoEm)} · $comentarios ${if (comentarios == 1) "comentário" else "comentários"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MusicasDaTurma(turmaId: String, aoNovaMusica: () -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val musicas = banco.musicasDasTurmas(listOf(turmaId))
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { BotaoPrimario("Adicionar música", aoNovaMusica, icone = Icons.Rounded.Add) }
        if (musicas.isEmpty()) {
            item { EstadoVazio(Icons.Rounded.MusicNote, "Sem músicas ainda", "Monte a playlist da turma e deixe os alunos ouvirem em casa.") }
        }
        items(musicas, key = { it.id }) { CartaoDeMusica(it, banco.nomeDe(it.autorId)) }
    }
}

@Composable
private fun AlunosDaTurma(turmaId: String) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val alunos = banco.alunosDaTurma(turmaId)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (alunos.isEmpty()) {
            item { EstadoVazio(Icons.Rounded.Groups, "Nenhum aluno ainda", "Compartilhe o código de convite para os alunos entrarem na turma.") }
        }
        items(alunos, key = { it.id }) { aluno ->
            Cartao {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Avatar(aluno.nome)
                    Column {
                        Text(aluno.nome, style = MaterialTheme.typography.titleSmall)
                        Text(aluno.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Diálogos

@Composable
private fun DialogoNovaAula(turmaId: String, aoFechar: () -> Unit) {
    val repo = LocalRepositorio.current
    var titulo by remember { mutableStateOf("") }
    var diasAFrente by remember { mutableStateOf(0) }
    var hora by remember { mutableStateOf(15) }
    var erro by remember { mutableStateOf<ErroApp?>(null) }
    val quando = listOf(0 to "Hoje", 1 to "Amanhã", 2 to "Em 2 dias", 7 to "Em 1 semana", 14 to "Em 2 semanas")
    val horas = listOf(9, 10, 14, 15, 16, 17, 18, 19)

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Nova aula") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoDeTexto(titulo, { titulo = it; erro = null }, "Título da aula")
                Text("Quando?", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quando.forEach { (d, r) -> Opcao(r, d == diasAFrente, { diasAFrente = d }) }
                }
                Text("Horário", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    horas.forEach { h -> Opcao("${h}h", h == hora, { hora = h }) }
                }
                MensagemDeErro(erro?.message)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val dataHora = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, diasAFrente)
                    set(Calendar.HOUR_OF_DAY, hora)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val e = tentar { repo.criarAula(turmaId, titulo, dataHora) }
                erro = e
                if (e == null) aoFechar()
            }) { Text("Marcar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } },
    )
}

@Composable
private fun DialogoNovoRecado(turmaId: String, aoFechar: () -> Unit) {
    val repo = LocalRepositorio.current
    var titulo by remember { mutableStateOf("") }
    var texto by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<ErroApp?>(null) }
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Novo recado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoDeTexto(titulo, { titulo = it; erro = null }, "Título")
                CampoDeTexto(texto, { texto = it; erro = null }, "Mensagem", linhas = 4)
                MensagemDeErro(erro?.message)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = tentar { repo.publicarRecado(turmaId, titulo, texto) }
                erro = e
                if (e == null) aoFechar()
            }) { Text("Publicar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } },
    )
}

@Composable
fun DialogoNovaMusica(turmas: List<Turma>, aoFechar: () -> Unit) {
    val repo = LocalRepositorio.current
    var turmaId by remember { mutableStateOf(turmas.firstOrNull()?.id.orEmpty()) }
    var titulo by remember { mutableStateOf("") }
    var artista by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<ErroApp?>(null) }
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Adicionar música") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (turmas.size > 1) {
                    Text("Para qual turma?", style = MaterialTheme.typography.titleSmall)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        turmas.forEach { Opcao(it.nome, it.id == turmaId, { turmaId = it.id }) }
                    }
                }
                CampoDeTexto(titulo, { titulo = it; erro = null }, "Nome da música")
                CampoDeTexto(artista, { artista = it }, "Artista")
                CampoDeTexto(link, { link = it }, "Link (opcional)", apoio = "Sem link, o app busca a música no YouTube.")
                MensagemDeErro(erro?.message)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = tentar { repo.adicionarMusica(turmaId, titulo, artista, link) }
                erro = e
                if (e == null) aoFechar()
            }) { Text("Adicionar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } },
    )
}

// ------------------------------------------------------------------ Chamada

@Composable
fun ChamadaTela(aulaId: String, aoVoltar: () -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val aula: Aula? = banco.aulas.firstOrNull { it.id == aulaId }
    if (aula == null) {
        FundoDeTela { Cabecalho("Aula não encontrada", aoVoltar = aoVoltar) }
        return
    }
    val alunos = banco.alunosDaTurma(aula.turmaId)
    var presentes by remember(aulaId) { mutableStateOf(aula.presentes.toSet()) }

    FundoDeTela {
        Column(Modifier.fillMaxSize()) {
            Cabecalho("Chamada", subtitulo = "${aula.titulo} · ${Formatos.dataHora(aula.dataHora)}", aoVoltar = aoVoltar)
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (alunos.isEmpty()) {
                    item { EstadoVazio(Icons.Rounded.Groups, "Sem alunos", "Quando os alunos entrarem na turma, eles aparecem aqui.") }
                }
                items(alunos, key = { it.id }) { aluno ->
                    val presente = aluno.id in presentes
                    Cartao(aoClicar = { presentes = if (presente) presentes - aluno.id else presentes + aluno.id }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Avatar(aluno.nome)
                            Text(aluno.nome, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Selo(if (presente) "Presente" else "Ausente", cor = if (presente) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Column(Modifier.padding(20.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${presentes.size} de ${alunos.size} presentes", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BotaoPrimario("Salvar chamada", { repo.salvarChamada(aulaId, presentes.toList()); aoVoltar() })
            }
        }
    }
}
