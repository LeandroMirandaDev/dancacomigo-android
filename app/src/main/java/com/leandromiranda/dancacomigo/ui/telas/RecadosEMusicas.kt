package com.leandromiranda.dancacomigo.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.data.Musica
import com.leandromiranda.dancacomigo.data.Papel
import com.leandromiranda.dancacomigo.data.comentariosDoRecado
import com.leandromiranda.dancacomigo.data.nomeDe
import com.leandromiranda.dancacomigo.data.usuarioLogado
import com.leandromiranda.dancacomigo.ui.Formatos
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.abrirLink
import com.leandromiranda.dancacomigo.ui.componentes.Avatar
import com.leandromiranda.dancacomigo.ui.componentes.Cabecalho
import com.leandromiranda.dancacomigo.ui.componentes.CampoDeTexto
import com.leandromiranda.dancacomigo.ui.componentes.Cartao
import com.leandromiranda.dancacomigo.ui.componentes.EstadoVazio
import com.leandromiranda.dancacomigo.ui.componentes.FundoDeTela
import com.leandromiranda.dancacomigo.ui.componentes.Selo
import com.leandromiranda.dancacomigo.ui.componentes.TituloDeSecao
import com.leandromiranda.dancacomigo.ui.theme.LocalGradiente
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.rounded.MusicNote

@Composable
fun CartaoDeMusica(musica: Musica, quemAdicionou: String, modifier: Modifier = Modifier, aoRemover: (() -> Unit)? = null) {
    val contexto = LocalContext.current
    val gradiente = LocalGradiente.current
    Cartao(modifier, aoClicar = { contexto.abrirLink(musica.link, "${musica.titulo} ${musica.artista}") }) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(50.dp).clip(CircleShape).background(Brush.linearGradient(gradiente)),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.MusicNote, null, tint = androidx.compose.ui.graphics.Color.White) }
            Column(Modifier.weight(1f)) {
                Text(musica.titulo, style = MaterialTheme.typography.titleMedium)
                if (musica.artista.isNotBlank()) {
                    Text(musica.artista, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Adicionada por $quemAdicionou", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, "Ouvir", tint = MaterialTheme.colorScheme.primary)
            if (aoRemover != null) {
                IconButton(onClick = aoRemover) { Icon(Icons.Rounded.Delete, "Remover", tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

/** Recado do mural com os comentários da turma. Professores e alunos podem comentar. */
@Composable
fun RecadoDetalheTela(recadoId: String, aoVoltar: () -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val recado = banco.recados.firstOrNull { it.id == recadoId }
    val usuario = banco.usuarioLogado()
    var texto by remember { mutableStateOf("") }

    if (recado == null || usuario == null) {
        FundoDeTela { Cabecalho("Recado não encontrado", aoVoltar = aoVoltar) }
        return
    }
    val comentarios = banco.comentariosDoRecado(recado.id)
    val turma = banco.turmas.firstOrNull { it.id == recado.turmaId }

    FundoDeTela {
        Column(Modifier.fillMaxSize().imePadding()) {
            Cabecalho("Recado", subtitulo = turma?.nome, aoVoltar = aoVoltar) {
                if (usuario.papel == Papel.PROFESSOR && turma?.professorId == usuario.id) {
                    IconButton(onClick = { repo.removerRecado(recado.id); aoVoltar() }) {
                        Icon(Icons.Rounded.Delete, "Remover recado", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Cartao {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(recado.titulo, style = MaterialTheme.typography.headlineSmall)
                            Text(recado.texto, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${banco.nomeDe(recado.autorId)} · ${Formatos.relativo(recado.criadoEm)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                item { TituloDeSecao("Comentários (${comentarios.size})") }
                if (comentarios.isEmpty()) {
                    item {
                        EstadoVazio(Icons.Rounded.Chat, "Seja o primeiro a comentar", "Escreva uma mensagem para a turma logo abaixo.")
                    }
                }
                items(comentarios, key = { it.id }) { c ->
                    val meu = c.autorId == usuario.id
                    Cartao {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Avatar(banco.nomeDe(c.autorId), tamanho = 40)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (meu) "Você" else banco.nomeDe(c.autorId), style = MaterialTheme.typography.titleSmall)
                                    Text(Formatos.relativo(c.criadoEm), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(c.texto, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CampoDeTexto(texto, { texto = it }, "Escreva um comentário", Modifier.weight(1f))
                IconButton(
                    onClick = { repo.comentar(recado.id, texto); texto = "" },
                    enabled = texto.isNotBlank(),
                ) { Icon(Icons.AutoMirrored.Rounded.Send, "Enviar", tint = MaterialTheme.colorScheme.primary) }
            }
        }
    }
}
