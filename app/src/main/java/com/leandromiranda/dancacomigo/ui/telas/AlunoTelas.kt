package com.leandromiranda.dancacomigo.ui.telas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentNeutral
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.data.Aula
import com.leandromiranda.dancacomigo.data.Banco
import com.leandromiranda.dancacomigo.data.Usuario
import com.leandromiranda.dancacomigo.data.aulasParaAvaliar
import com.leandromiranda.dancacomigo.data.comentariosDoRecado
import com.leandromiranda.dancacomigo.data.coreografiasDasTurmas
import com.leandromiranda.dancacomigo.data.musicasDasTurmas
import com.leandromiranda.dancacomigo.data.nomeDe
import com.leandromiranda.dancacomigo.data.proximaAula
import com.leandromiranda.dancacomigo.data.recadosDasTurmas
import com.leandromiranda.dancacomigo.data.turmasDoAluno
import com.leandromiranda.dancacomigo.ui.Formatos
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.clickableSemRipple
import com.leandromiranda.dancacomigo.ui.componentes.Cabecalho
import com.leandromiranda.dancacomigo.ui.componentes.BotaoPrimario
import com.leandromiranda.dancacomigo.ui.componentes.CampoDeTexto
import com.leandromiranda.dancacomigo.ui.componentes.Cartao
import com.leandromiranda.dancacomigo.ui.componentes.EstadoVazio
import com.leandromiranda.dancacomigo.ui.componentes.FundoDeTela
import com.leandromiranda.dancacomigo.ui.componentes.Selo
import com.leandromiranda.dancacomigo.ui.componentes.TituloDeSecao
import com.leandromiranda.dancacomigo.ui.theme.LocalGradiente
import com.leandromiranda.dancacomigo.ui.theme.corSobre

private enum class AbaAluno(val rotulo: String) { INICIO("Início"), DANCAR("Dançar"), MUSICAS("Músicas"), PERFIL("Perfil") }

private class Humor(val nota: Int, val rotulo: String, val icone: ImageVector)

private val HUMORES = listOf(
    Humor(1, "Mal", Icons.Rounded.SentimentVeryDissatisfied),
    Humor(2, "Cansado", Icons.Rounded.SentimentDissatisfied),
    Humor(3, "Mais ou menos", Icons.Rounded.SentimentNeutral),
    Humor(4, "Bem", Icons.Rounded.SentimentSatisfied),
    Humor(5, "Muito bem", Icons.Rounded.SentimentVerySatisfied),
)

@Composable
fun AlunoInicioTela(
    aoAbrirRecado: (String) -> Unit,
    aoAbrirCoreografia: (String) -> Unit,
    aoSair: () -> Unit,
) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val usuario = banco.usuarios.firstOrNull { it.id == banco.sessaoUsuarioId } ?: return
    var aba by rememberSaveable { mutableIntStateOf(0) }

    FundoDeTela {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)) {
                    val icones = listOf(Icons.Rounded.Home, Icons.Rounded.Movie, Icons.Rounded.MusicNote, Icons.Rounded.Person)
                    AbaAluno.entries.forEachIndexed { i, a ->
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
                when (AbaAluno.entries[aba]) {
                    AbaAluno.INICIO -> InicioAba(usuario, aoAbrirRecado)
                    AbaAluno.DANCAR -> DancarAba(usuario, aoAbrirCoreografia)
                    AbaAluno.MUSICAS -> MusicasAba(usuario)
                    AbaAluno.PERFIL -> PerfilAba(aoSair)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Início

@Composable
private fun InicioAba(usuario: Usuario, aoAbrirRecado: (String) -> Unit) {
    val repo = LocalRepositorio.current
    val banco: Banco by repo.estado.collectAsState()
    val turmas = banco.turmasDoAluno(usuario.id)
    val ids = turmas.map { it.id }
    val agora = System.currentTimeMillis()
    val proxima = banco.proximaAula(ids, agora)
    val paraAvaliar = banco.aulasParaAvaliar(usuario.id).firstOrNull()
    val recados = banco.recadosDasTurmas(ids)
    var avaliando by remember { mutableStateOf<Pair<Aula, Int>?>(null) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Cabecalho(
                "${Formatos.saudacao()}, ${Formatos.primeiroNome(usuario.nome)}",
                subtitulo = "Vamos dançar hoje?",
                margemHorizontal = 0.dp,
            )
        }

        if (turmas.isEmpty()) {
            item {
                EstadoVazio(
                    Icons.Rounded.Groups, "Você ainda não está em uma turma",
                    "Peça o código de convite ao professor e use a aba Perfil para entrar.",
                )
            }
        }

        if (paraAvaliar != null) {
            item {
                val turma = banco.turmas.firstOrNull { it.id == paraAvaliar.turmaId }
                Cartao(contorno = Brush.horizontalGradient(LocalGradiente.current)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Como você se sentiu depois da aula?", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${paraAvaliar.titulo} · ${turma?.nome.orEmpty()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            HUMORES.forEach { h ->
                                Column(
                                    Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickableSemRipple { avaliando = paraAvaliar to h.nota }
                                        .padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(h.icone, h.rotulo, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(h.rotulo, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.size(width = 58.dp, height = 28.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (proxima != null) {
            item {
                val turma = banco.turmas.firstOrNull { it.id == proxima.turmaId }
                val gradiente = LocalGradiente.current
                val corTexto = corSobre(gradiente[gradiente.size / 2])
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(gradiente)).padding(22.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("PRÓXIMA AULA", style = MaterialTheme.typography.labelMedium, color = corTexto.copy(alpha = 0.85f))
                        Text(proxima.titulo, style = MaterialTheme.typography.headlineSmall, color = corTexto)
                        Text(Formatos.dataHora(proxima.dataHora), style = MaterialTheme.typography.bodyLarge, color = corTexto)
                        Text(turma?.nome.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = corTexto.copy(alpha = 0.85f))
                    }
                }
            }
        }

        // Só mostra o mural quando há recados: nada de seções vazias.
        if (recados.isNotEmpty()) {
            item { TituloDeSecao("Mural da turma") }
            items(recados, key = { it.id }) { recado ->
                val turma = banco.turmas.firstOrNull { it.id == recado.turmaId }
                val comentarios = banco.comentariosDoRecado(recado.id).size
                Cartao(aoClicar = { aoAbrirRecado(recado.id) }) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Campaign, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                            Text(recado.titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        }
                        Text(recado.texto, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Selo(turma?.nome.orEmpty(), cor = MaterialTheme.colorScheme.secondary)
                            Text(
                                "${Formatos.relativo(recado.criadoEm)} · $comentarios ${if (comentarios == 1) "comentário" else "comentários"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        } else if (turmas.isNotEmpty() && proxima == null && paraAvaliar == null) {
            item { EstadoVazio(Icons.Rounded.Campaign, "Tudo tranquilo por aqui", "Quando o professor publicar recados ou marcar aulas, eles aparecem aqui.") }
        }
    }

    avaliando?.let { (aula, nota) ->
        DialogoBemEstar(aula, nota) { avaliando = null }
    }
}

@Composable
private fun DialogoBemEstar(aula: Aula, notaInicial: Int, aoFechar: () -> Unit) {
    val repo = LocalRepositorio.current
    var nota by remember { mutableIntStateOf(notaInicial) }
    var comentario by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Como foi a aula?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(aula.titulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    HUMORES.forEach { h ->
                        val marcado = h.nota == nota
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (marcado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickableSemRipple { nota = h.nota },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(h.icone, h.rotulo, tint = if (marcado) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Text(HUMORES.first { it.nota == nota }.rotulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                CampoDeTexto(comentario, { comentario = it }, "Quer contar mais? (opcional)", linhas = 3)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                repo.registrarBemEstar(aula.id, nota, comentario)
                aoFechar()
            }) { Text("Enviar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Agora não") } },
    )
}

// ------------------------------------------------------------------ Dançar

@Composable
private fun DancarAba(usuario: Usuario, aoAbrirCoreografia: (String) -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val turmas = banco.turmasDoAluno(usuario.id)
    val coreografias = banco.coreografiasDasTurmas(turmas.map { it.id }, somenteFinalizadas = true)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Cabecalho("Vamos dançar", subtitulo = "Aprenda cada passo, no seu ritmo.", margemHorizontal = 0.dp) }
        if (coreografias.isEmpty()) {
            item {
                EstadoVazio(
                    Icons.Rounded.Movie, "Nenhuma coreografia por enquanto",
                    "Quando o professor publicar uma coreografia, ela aparece aqui com setas mostrando os movimentos.",
                )
            }
        }
        items(coreografias, key = { it.id }) { c ->
            val turma = turmas.firstOrNull { it.id == c.turmaId }
            Cartao(aoClicar = { aoAbrirCoreografia(c.id) }) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        Modifier.size(52.dp).clip(CircleShape).background(Brush.linearGradient(LocalGradiente.current)),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(30.dp)) }
                    Column(Modifier.weight(1f)) {
                        Text(c.nome, style = MaterialTheme.typography.titleMedium)
                        Text("${turma?.nome.orEmpty()} · ${c.steps.size} ${if (c.steps.size == 1) "step" else "steps"}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Músicas

@Composable
private fun MusicasAba(usuario: Usuario) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val turmas = banco.turmasDoAluno(usuario.id)
    val musicas = banco.musicasDasTurmas(turmas.map { it.id })
    var adicionando by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Cabecalho("Músicas", subtitulo = "As playlists da turma.", margemHorizontal = 0.dp) }
        if (turmas.isNotEmpty()) {
            item { BotaoPrimario("Compartilhar uma música", { adicionando = true }, icone = Icons.Rounded.Add) }
        }
        if (musicas.isEmpty()) {
            item { EstadoVazio(Icons.Rounded.MusicNote, "Nenhuma música ainda", "Compartilhe uma música de que você gosta com a turma.") }
        }
        items(musicas, key = { it.id }) { m ->
            CartaoDeMusica(
                musica = m,
                quemAdicionou = if (m.autorId == usuario.id) "você" else banco.nomeDe(m.autorId),
                aoRemover = if (m.autorId == usuario.id) ({ repo.removerMusica(m.id) }) else null,
            )
        }
    }

    if (adicionando) DialogoNovaMusica(turmas) { adicionando = false }
}
