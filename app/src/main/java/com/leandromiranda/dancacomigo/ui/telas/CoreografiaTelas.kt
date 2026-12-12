package com.leandromiranda.dancacomigo.ui.telas

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leandromiranda.dancacomigo.data.Coreografia
import com.leandromiranda.dancacomigo.data.Papel
import com.leandromiranda.dancacomigo.data.Sensibilidade
import com.leandromiranda.dancacomigo.data.usuarioLogado
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.componentes.BotaoPrimario
import com.leandromiranda.dancacomigo.ui.componentes.BotaoSecundario
import com.leandromiranda.dancacomigo.ui.componentes.Cabecalho
import com.leandromiranda.dancacomigo.ui.componentes.CampoDeTexto
import com.leandromiranda.dancacomigo.ui.componentes.Cartao
import com.leandromiranda.dancacomigo.ui.componentes.EstadoVazio
import com.leandromiranda.dancacomigo.ui.componentes.FundoDeTela
import com.leandromiranda.dancacomigo.ui.componentes.MensagemDeErro
import com.leandromiranda.dancacomigo.ui.componentes.Opcao
import com.leandromiranda.dancacomigo.ui.componentes.PlayerDeCoreografia
import com.leandromiranda.dancacomigo.ui.componentes.Selo
import com.leandromiranda.dancacomigo.ui.componentes.TituloDeSecao

/** Tela da coreografia para o professor: lista os steps e permite adicionar, refazer e terminar. */
@Composable
fun CoreografiaProfessorTela(
    coreografiaId: String,
    aoVoltar: () -> Unit,
    aoAdicionarStep: () -> Unit,
    aoVer: () -> Unit,
) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val coreo = banco.coreografias.firstOrNull { it.id == coreografiaId }
    var confirmandoFim by remember { mutableStateOf(false) }
    var confirmandoExclusao by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    if (coreo == null) {
        FundoDeTela { Cabecalho("Coreografia não encontrada", aoVoltar = aoVoltar) }
        return
    }
    val turma = banco.turmas.firstOrNull { it.id == coreo.turmaId }

    FundoDeTela {
        Column(Modifier.fillMaxSize()) {
            Cabecalho(coreo.nome, subtitulo = turma?.nome, aoVoltar = aoVoltar) {
                IconButton(onClick = { confirmandoExclusao = true }) {
                    Icon(Icons.Rounded.Delete, "Excluir coreografia", tint = MaterialTheme.colorScheme.error)
                }
            }
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Selo(if (coreo.finalizada) "Pronta para os alunos" else "Rascunho", cor = if (coreo.finalizada) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary)
                        Selo("${coreo.steps.size} de ${Coreografia.MAX_STEPS} steps")
                    }
                }
                if (coreo.steps.isEmpty()) {
                    item {
                        EstadoVazio(
                            Icons.Rounded.Movie, "Comece pelo primeiro step",
                            "Escolha um vídeo curto da galeria. O app detecta o corpo e desenha as setas sozinho.",
                        )
                    }
                }
                items(coreo.steps, key = { it.id }) { step ->
                    Cartao {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Selo("${step.ordem}")
                            Column(Modifier.weight(1f)) {
                                Text(step.titulo, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (step.semDeteccao) "Sem setas" else "Com setas automáticas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (!coreo.finalizada) {
                                IconButton(onClick = { repo.excluirStep(coreo.id, step.id) }) {
                                    Icon(Icons.Rounded.Delete, "Refazer este step", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
                item { MensagemDeErro(erro) }
            }
            Column(Modifier.padding(20.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!coreo.finalizada) {
                    if (coreo.steps.size < Coreografia.MAX_STEPS) {
                        BotaoPrimario("Adicionar step ${coreo.steps.size + 1}", aoAdicionarStep, icone = Icons.Rounded.Add)
                    }
                    if (coreo.steps.isNotEmpty()) {
                        BotaoSecundario("Terminar coreografia", { confirmandoFim = true }, icone = Icons.Rounded.Check)
                    }
                }
                if (coreo.steps.isNotEmpty()) {
                    BotaoSecundario("Assistir como aluno", aoVer, icone = Icons.Rounded.PlayArrow)
                }
            }
        }
    }

    if (confirmandoFim) {
        AlertDialog(
            onDismissRequest = { confirmandoFim = false },
            title = { Text("Terminar coreografia?") },
            text = { Text("Os alunos da turma vão poder assistir a coreografia completa ou cada step. Depois de terminar, não dá mais para mudar os steps.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoFim = false
                    runCatching { repo.finalizarCoreografia(coreo.id) }.onFailure { erro = it.message }
                }) { Text("Terminar") }
            },
            dismissButton = { TextButton(onClick = { confirmandoFim = false }) { Text("Voltar") } },
        )
    }
    if (confirmandoExclusao) {
        AlertDialog(
            onDismissRequest = { confirmandoExclusao = false },
            title = { Text("Excluir coreografia?") },
            text = { Text("Os vídeos e as setas desta coreografia serão apagados.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoExclusao = false
                    repo.excluirCoreografia(coreo.id)
                    aoVoltar()
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmandoExclusao = false }) { Text("Cancelar") } },
        )
    }
}

/** Criação de um step: escolher vídeo, aguardar a análise, ajustar as setas e aprovar. */
@Composable
fun NovoStepTela(coreografiaId: String, aoConcluir: () -> Unit, aoVoltar: () -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val coreo = banco.coreografias.firstOrNull { it.id == coreografiaId }
    val vm: ConstruirStepViewModel = viewModel()
    val estado by vm.estado.collectAsState()
    var titulo by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    val numero = (coreo?.steps?.size ?: 0) + 1
    val tituloFinal = titulo.ifBlank { "Step $numero" }

    val seletor = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.iniciar(uri, tituloFinal)
    }

    FundoDeTela {
        Column(Modifier.fillMaxSize()) {
            Cabecalho("Step $numero", subtitulo = coreo?.nome, aoVoltar = aoVoltar)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (val e = estado) {
                    is ConstruirStepViewModel.Estado.Parado, is ConstruirStepViewModel.Estado.Falhou -> {
                        if (e is ConstruirStepViewModel.Estado.Falhou) MensagemDeErro(e.mensagem)
                        Cartao {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Dicas para um bom vídeo", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "• Pessoa de corpo inteiro, da cabeça aos pés\n• Câmera parada e boa iluminação\n• Movimento lento, de 10 a 30 segundos\n• Uma pessoa por vez no quadro",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        CampoDeTexto(titulo, { titulo = it }, "Nome do step (opcional)", apoio = "Se ficar em branco, será “Step $numero”.")
                    }
                    is ConstruirStepViewModel.Estado.Copiando -> Carregando("Preparando o vídeo…", null)
                    is ConstruirStepViewModel.Estado.Analisando ->
                        Carregando("Detectando os movimentos…", e.progresso)
                    is ConstruirStepViewModel.Estado.Pronto -> {
                        val step = e.step
                        PlayerDeCoreografia(step = step, sensibilidade = step.sensibilidade)
                        if (!step.semDeteccao) {
                            TituloDeSecao("Quantidade de setas")
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Sensibilidade.entries.forEach {
                                    Opcao(it.rotulo, it == step.sensibilidade, { vm.mudarSensibilidade(it) })
                                }
                            }
                        } else {
                            Cartao {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Não encontramos uma pessoa no vídeo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                                    Text(
                                        "Use um vídeo com a pessoa de corpo inteiro e tente analisar de novo. Se preferir, você pode aprovar o step assim mesmo, sem setas.",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                        Text(step.resumoDaAnalise, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        MensagemDeErro(erro)
                    }
                }
            }

            Column(Modifier.padding(20.dp).navigationBarsPadding(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (estado) {
                    is ConstruirStepViewModel.Estado.Parado, is ConstruirStepViewModel.Estado.Falhou ->
                        BotaoPrimario(
                            "Escolher vídeo da galeria",
                            { seletor.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                            icone = Icons.Rounded.Movie,
                        )
                    is ConstruirStepViewModel.Estado.Pronto -> {
                        BotaoPrimario("Aprovar step $numero", {
                            val falha = vm.aprovar(coreografiaId)
                            if (falha == null) aoConcluir() else erro = falha.message
                        }, icone = Icons.Rounded.Check)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BotaoSecundario("Analisar de novo", { vm.analisarDeNovo() }, Modifier.weight(1f), icone = Icons.Rounded.Refresh)
                            BotaoSecundario("Refazer", { vm.refazer() }, Modifier.weight(1f))
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun Carregando(texto: String, progresso: Float?) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (progresso == null) CircularProgressIndicator()
        else {
            LinearProgressIndicator(progress = { progresso }, modifier = Modifier.fillMaxWidth())
            Text("${(progresso * 100).toInt()}%", style = MaterialTheme.typography.titleLarge)
        }
        Text(texto, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Text(
            "Isso acontece no seu aparelho e pode levar alguns segundos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Para alunos e professores: assistir a coreografia completa ou um step específico. */
@Composable
fun VerCoreografiaTela(coreografiaId: String, aoVoltar: () -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val coreo = banco.coreografias.firstOrNull { it.id == coreografiaId }
    if (coreo == null || coreo.steps.isEmpty()) {
        FundoDeTela { Cabecalho("Coreografia", aoVoltar = aoVoltar) }
        return
    }

    // -1 = coreografia completa (todos os steps em sequência); 0..n = um step só.
    var modo by remember { mutableIntStateOf(-1) }
    var atual by remember { mutableIntStateOf(0) }
    val indice = if (modo == -1) atual else modo
    val step = coreo.steps[indice.coerceIn(0, coreo.steps.lastIndex)]
    val ehUltimo = indice >= coreo.steps.lastIndex

    FundoDeTela {
        Column(Modifier.fillMaxSize()) {
            Cabecalho(coreo.nome, subtitulo = "Step ${step.ordem} de ${coreo.steps.size} · ${step.titulo}", aoVoltar = aoVoltar)
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Opcao("Completa", modo == -1, { modo = -1; atual = 0 })
                coreo.steps.forEachIndexed { i, s -> Opcao("Step ${s.ordem}", modo == i, { modo = i }) }
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                key(step.id, modo) {
                    PlayerDeCoreografia(
                        step = step,
                        aoTerminar = if (modo == -1 && !ehUltimo) ({ atual += 1 }) else null,
                    )
                }
            }
        }
    }
}
