package com.leandromiranda.dancacomigo.ui.telas

import androidx.compose.foundation.clickable
import androidx.compose.material3.Checkbox
import com.leandromiranda.dancacomigo.ui.componentes.Calendario
import com.leandromiranda.dancacomigo.ui.componentes.nomeDoDia
import com.leandromiranda.dancacomigo.ui.componentes.porExtenso
import java.time.LocalDate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.data.Coreografia
import com.leandromiranda.dancacomigo.data.ErroApp
import com.leandromiranda.dancacomigo.data.Turma
import com.leandromiranda.dancacomigo.data.quando
import com.leandromiranda.dancacomigo.data.Usuario
import com.leandromiranda.dancacomigo.data.alunosDaTurma
import com.leandromiranda.dancacomigo.data.aulasDaTurma
import com.leandromiranda.dancacomigo.data.bemEstarMedioDaTurma
import com.leandromiranda.dancacomigo.data.coreografiasDasTurmas
import com.leandromiranda.dancacomigo.data.frequenciaDaTurma
import com.leandromiranda.dancacomigo.data.frequenciaDoAluno
import com.leandromiranda.dancacomigo.data.proximaAula
import com.leandromiranda.dancacomigo.data.turmasDoProfessor
import com.leandromiranda.dancacomigo.ui.Formatos
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.componentes.BotaoPrimario
import com.leandromiranda.dancacomigo.ui.componentes.Cabecalho
import com.leandromiranda.dancacomigo.ui.componentes.CampoDeTexto
import com.leandromiranda.dancacomigo.ui.componentes.Cartao
import com.leandromiranda.dancacomigo.ui.componentes.EstadoVazio
import com.leandromiranda.dancacomigo.ui.componentes.FundoDeTela
import com.leandromiranda.dancacomigo.ui.componentes.MensagemDeErro
import com.leandromiranda.dancacomigo.ui.componentes.Opcao
import com.leandromiranda.dancacomigo.ui.componentes.Selo
import com.leandromiranda.dancacomigo.ui.componentes.TituloDeSecao
import com.leandromiranda.dancacomigo.ui.componentes.Avatar
import com.leandromiranda.dancacomigo.ui.tentar
import com.leandromiranda.dancacomigo.ui.theme.LocalGradiente
import androidx.compose.foundation.horizontalScroll as rolagemHorizontal

private enum class AbaProfessor(val rotulo: String) {
    TURMAS("Turmas"), COREOGRAFIAS("Coreografias"), RELATORIOS("Relatórios"), PERFIL("Perfil"),
}

@Composable
fun ProfessorInicioTela(
    aoAbrirTurma: (String) -> Unit,
    aoAbrirCoreografia: (String) -> Unit,
    aoSair: () -> Unit,
) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val usuario = banco.usuarios.firstOrNull { it.id == banco.sessaoUsuarioId } ?: return
    var aba by rememberSaveable { mutableIntStateOf(0) }
    var criandoTurma by remember { mutableStateOf(false) }

    FundoDeTela {
        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                if (aba == AbaProfessor.TURMAS.ordinal) {
                    ExtendedFloatingActionButton(
                        onClick = { criandoTurma = true },
                        icon = { Icon(Icons.Rounded.Add, null) },
                        text = { Text("Nova turma", style = MaterialTheme.typography.labelLarge) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)) {
                    val icones = listOf(Icons.Rounded.Groups, Icons.Rounded.Movie, Icons.Rounded.BarChart, Icons.Rounded.Person)
                    AbaProfessor.entries.forEachIndexed { i, a ->
                        NavigationBarItem(
                            selected = aba == i,
                            onClick = { aba = i },
                            icon = { Icon(icones[i], a.rotulo) },
                            label = { Text(a.rotulo, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                    }
                }
            },
        ) { espaco ->
            Box(Modifier.fillMaxSize().padding(espaco)) {
                when (AbaProfessor.entries[aba]) {
                    AbaProfessor.TURMAS -> TurmasAba(usuario, aoAbrirTurma)
                    AbaProfessor.COREOGRAFIAS -> CoreografiasAba(usuario, aoAbrirCoreografia)
                    AbaProfessor.RELATORIOS -> RelatoriosAba(usuario)
                    AbaProfessor.PERFIL -> PerfilAba(aoSair)
                }
            }
        }
    }

    if (criandoTurma) {
        DialogoNovaTurma(aoFechar = { criandoTurma = false }, aoCriada = { criandoTurma = false; aoAbrirTurma(it.id) })
    }
}

@Composable
private fun TurmasAba(usuario: Usuario, aoAbrirTurma: (String) -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val turmas = banco.turmasDoProfessor(usuario.id)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Cabecalho(
                "${Formatos.saudacao()}, ${Formatos.primeiroNome(usuario.nome)}",
                subtitulo = if (turmas.isEmpty()) "Vamos criar a primeira turma?" else "Suas turmas de dança",
                margemHorizontal = 0.dp,
            )
        }
        if (turmas.isEmpty()) {
            item {
                EstadoVazio(
                    Icons.Rounded.Groups, "Nenhuma turma ainda",
                    "Toque em “Nova turma” para criar a primeira. Depois, é só compartilhar o código de convite com os alunos.",
                )
            }
        }
        items(turmas, key = { it.id }) { turma ->
            val proxima = banco.proximaAula(listOf(turma.id), System.currentTimeMillis())
            CartaoDeTurma(
                turma = turma,
                alunos = turma.alunoIds.size,
                proximaAula = proxima?.let { Formatos.dataHora(it.dataHora) },
                aoClicar = { aoAbrirTurma(turma.id) },
            )
        }
    }
}

@Composable
private fun CartaoDeTurma(turma: Turma, alunos: Int, proximaAula: String?, aoClicar: () -> Unit) {
    val gradiente = LocalGradiente.current
    val area = LocalClipboardManager.current
    Cartao(aoClicar = aoClicar) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(10.dp).fillMaxHeight().background(Brush.verticalGradient(gradiente)))
            Column(Modifier.padding(18.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(turma.nome, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Selo(turma.quando())
                    Selo("$alunos ${if (alunos == 1) "aluno" else "alunos"}", cor = MaterialTheme.colorScheme.secondary)
                }
                if (turma.descricao.isNotBlank()) {
                    Text(turma.descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    proximaAula?.let { "Próxima aula: $it" } ?: "Nenhuma aula marcada",
                    style = MaterialTheme.typography.labelMedium,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Convite: ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(turma.codigoConvite, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { area.setText(AnnotatedString(turma.codigoConvite)) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.ContentCopy, "Copiar código", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

private val HORARIOS = (8..21).map { "${it}h" }

@Composable
private fun DialogoNovaTurma(aoFechar: () -> Unit, aoCriada: (Turma) -> Unit) {
    val repo = LocalRepositorio.current
    var nome by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var data by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }
    var definirDepois by remember { mutableStateOf(true) }
    var horario by remember { mutableStateOf("15h") }
    var erro by remember { mutableStateOf<ErroApp?>(null) }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Nova turma") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoDeTexto(nome, { nome = it; erro = null }, "Nome da turma")
                CampoDeTexto(descricao, { descricao = it }, "Descrição (opcional)", linhas = 2)

                Text("Dia da aula", style = MaterialTheme.typography.titleSmall)
                Calendario(selecionada = data, aoSelecionar = { data = it })
                data?.let {
                    Text(
                        "Aulas toda ${it.nomeDoDia().lowercase()} · começando em ${it.porExtenso()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Text("Horário", style = MaterialTheme.typography.titleSmall)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { definirDepois = !definirDepois },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = definirDepois, onCheckedChange = { definirDepois = it })
                    Text("Definir o horário depois", style = MaterialTheme.typography.bodyMedium)
                }
                if (!definirDepois) {
                    Row(Modifier.rolagemHorizontal(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HORARIOS.forEach { h -> Opcao(h, h == horario, { horario = h }) }
                    }
                }
                MensagemDeErro(erro?.message)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val d = data
                if (d == null) {
                    erro = ErroApp(ErroApp.Tipo.CAMPOS_INVALIDOS, "Escolha o dia da aula no calendário.")
                    return@TextButton
                }
                var criada: Turma? = null
                erro = tentar { criada = repo.criarTurma(nome, descricao, d.nomeDoDia(), if (definirDepois) "" else horario) }
                criada?.let(aoCriada)
            }) { Text("Criar turma") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } },
    )
}

// ------------------------------------------------------------------ Coreografias

@Composable
private fun CoreografiasAba(usuario: Usuario, aoAbrirCoreografia: (String) -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val turmas = banco.turmasDoProfessor(usuario.id)
    val coreografias = banco.coreografiasDasTurmas(turmas.map { it.id }, somenteFinalizadas = false)
    var criando by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Cabecalho("Coreografias", subtitulo = "Monte passo a passo, com setas automáticas.", margemHorizontal = 0.dp) }
        item {
            BotaoPrimario("Nova coreografia", { criando = true }, icone = Icons.Rounded.Add, habilitado = turmas.isNotEmpty())
        }
        if (turmas.isEmpty()) {
            item { Text("Crie uma turma primeiro para montar coreografias.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        if (coreografias.isEmpty() && turmas.isNotEmpty()) {
            item {
                EstadoVazio(
                    Icons.Rounded.Movie, "Nenhuma coreografia",
                    "Escolha vídeos curtos da galeria. O app detecta o corpo e desenha as setas dos movimentos sozinho.",
                )
            }
        }
        items(coreografias, key = { it.id }) { c ->
            val turma = turmas.firstOrNull { it.id == c.turmaId }
            Cartao(aoClicar = { aoAbrirCoreografia(c.id) }) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(c.nome, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Selo(if (c.finalizada) "Pronta" else "Rascunho", cor = if (c.finalizada) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary)
                    }
                    Text(
                        "${turma?.nome ?: "Turma"} · ${c.steps.size} de ${Coreografia.MAX_STEPS} steps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (criando) {
        DialogoNovaCoreografia(turmas, aoFechar = { criando = false }, aoCriada = { criando = false; aoAbrirCoreografia(it.id) })
    }
}

@Composable
private fun DialogoNovaCoreografia(turmas: List<Turma>, aoFechar: () -> Unit, aoCriada: (Coreografia) -> Unit) {
    val repo = LocalRepositorio.current
    var nome by remember { mutableStateOf("") }
    var turmaId by remember { mutableStateOf(turmas.firstOrNull()?.id.orEmpty()) }
    var erro by remember { mutableStateOf<ErroApp?>(null) }
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Nova coreografia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoDeTexto(nome, { nome = it; erro = null }, "Nome da coreografia")
                Text("Para qual turma?", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.rolagemHorizontal(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    turmas.forEach { Opcao(it.nome, it.id == turmaId, { turmaId = it.id }) }
                }
                MensagemDeErro(erro?.message)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                var criada: Coreografia? = null
                erro = tentar { criada = repo.criarCoreografia(turmaId, nome) }
                criada?.let(aoCriada)
            }) { Text("Criar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } },
    )
}

// ------------------------------------------------------------------ Relatórios

@Composable
private fun RelatoriosAba(usuario: Usuario) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val turmas = banco.turmasDoProfessor(usuario.id)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Cabecalho("Relatórios", subtitulo = "Presença e bem-estar de cada turma.", margemHorizontal = 0.dp) }
        if (turmas.isEmpty()) {
            item { EstadoVazio(Icons.Rounded.BarChart, "Sem dados ainda", "Os relatórios aparecem depois que você criar turmas e fizer chamadas.") }
        }
        items(turmas, key = { it.id }) { turma ->
            val aulasComChamada = banco.aulasDaTurma(turma.id).filter { it.chamadaFeita }
            val frequencia = banco.frequenciaDaTurma(turma.id)
            val bemEstar = banco.bemEstarMedioDaTurma(turma.id)
            val alunos = banco.alunosDaTurma(turma.id)
            Cartao {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(turma.nome, style = MaterialTheme.typography.titleLarge)
                    if (aulasComChamada.isEmpty()) {
                        Text("Ainda não há chamadas registradas.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Indicador("Frequência", Formatos.percentual(frequencia), Modifier.weight(1f))
                            Indicador("Bem-estar", bemEstar?.let { rotuloDeBemEstar(it) } ?: "Sem avaliações", Modifier.weight(1f))
                        }
                        Text("Presença por aula", style = MaterialTheme.typography.titleSmall)
                        GraficoDePresenca(aulasComChamada.takeLast(6).map { it.dataHora to (it.presentes.size.toFloat() / turma.alunoIds.size.coerceAtLeast(1)) })
                        TituloDeSecao("Por aluno")
                        alunos.forEach { aluno ->
                            val f = banco.frequenciaDoAluno(turma.id, aluno.id)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Avatar(aluno.nome, tamanho = 36)
                                Column(Modifier.weight(1f)) {
                                    Text(aluno.nome, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    LinearProgressIndicator(
                                        progress = { f },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    )
                                }
                                Text(Formatos.percentual(f), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Indicador(rotulo: String, valor: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun GraficoDePresenca(pontos: List<Pair<Long, Float>>) {
    val gradiente = LocalGradiente.current
    Row(
        Modifier.fillMaxWidth().height(110.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        pontos.forEach { (data, valor) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Formatos.percentual(valor), style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .width(26.dp)
                        .height((64 * valor.coerceIn(0.05f, 1f)).dp)
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(Brush.verticalGradient(gradiente.reversed())),
                )
                Text(Formatos.diaMes(data), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

fun rotuloDeBemEstar(nota: Float): String = when {
    nota >= 4.5f -> "Muito bem"
    nota >= 3.5f -> "Bem"
    nota >= 2.5f -> "Mais ou menos"
    nota >= 1.5f -> "Cansado"
    else -> "Mal"
}
