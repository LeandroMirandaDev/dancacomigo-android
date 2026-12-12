package com.leandromiranda.dancacomigo.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.data.Papel
import com.leandromiranda.dancacomigo.data.usuarioLogado
import com.leandromiranda.dancacomigo.ui.LocalPreferenciasTema
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.componentes.Avatar
import com.leandromiranda.dancacomigo.ui.componentes.BotaoPrimario
import com.leandromiranda.dancacomigo.ui.componentes.BotaoSecundario
import com.leandromiranda.dancacomigo.ui.componentes.Cabecalho
import com.leandromiranda.dancacomigo.ui.componentes.CampoDeTexto
import com.leandromiranda.dancacomigo.ui.componentes.Cartao
import com.leandromiranda.dancacomigo.ui.componentes.MensagemDeErro
import com.leandromiranda.dancacomigo.ui.componentes.SeletorDeTema
import com.leandromiranda.dancacomigo.ui.componentes.Selo
import com.leandromiranda.dancacomigo.ui.componentes.TituloDeSecao
import com.leandromiranda.dancacomigo.ui.tentar

/** Aba de perfil, igual para professor e aluno: dados, tema, turmas extras e sair. */
@Composable
fun PerfilAba(aoSair: () -> Unit) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val usuario = banco.usuarioLogado() ?: return
    var codigo by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var confirmandoReset by remember { mutableStateOf(false) }
    var codigoGerado by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecalho("Perfil")
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Cartao {
                Row(
                    Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Avatar(usuario.nome, tamanho = 64)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(usuario.nome, style = MaterialTheme.typography.titleLarge)
                        Text(usuario.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Selo(if (usuario.papel == Papel.PROFESSOR) "Professor" else "Aluno")
                    }
                }
            }

            TituloDeSecao("Aparência")
            Cartao { SeletorDeTema(LocalPreferenciasTema.current, Modifier.padding(20.dp)) }

            if (usuario.papel == Papel.ALUNO) {
                TituloDeSecao("Entrar em outra turma")
                Cartao {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CampoDeTexto(codigo, { codigo = it.uppercase(); erro = null; mensagem = null }, "Código de convite")
                        MensagemDeErro(erro)
                        mensagem?.let { Text(it, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyMedium) }
                        BotaoSecundario("Entrar na turma", {
                            var nomeDaTurma: String? = null
                            val e = tentar { nomeDaTurma = repo.entrarNaTurma(codigo).nome }
                            erro = e?.message
                            if (e == null) {
                                mensagem = "Pronto! Você entrou em $nomeDaTurma."
                                codigo = ""
                            }
                        })
                    }
                }
            }

            if (usuario.papel == Papel.PROFESSOR) {
                TituloDeSecao("Convidar outro professor")
                Cartao {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Gere um código de uso único para que outro professor crie a conta dele.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        codigoGerado?.let {
                            Text(it, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        BotaoSecundario("Gerar código", { codigoGerado = repo.gerarCodigoDeProfessor() })
                    }
                }
            }

            TituloDeSecao("Meus dados")
            Cartao {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Os dados deste app ficam só no seu aparelho. Você pode apagar tudo a qualquer momento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    BotaoSecundario("Apagar todos os dados", { confirmandoReset = true }, icone = Icons.Rounded.Refresh)
                }
            }

            BotaoPrimario("Sair", aoClicar = { repo.sair(); aoSair() }, icone = Icons.AutoMirrored.Rounded.Logout)
            Text(
                "Dança Comigo · versão 1.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp),
            )
        }
    }

    if (confirmandoReset) {
        AlertDialog(
            onDismissRequest = { confirmandoReset = false },
            title = { Text("Apagar todos os dados?") },
            text = { Text("Contas, turmas, recados e vídeos serão apagados deste aparelho. Isso não pode ser desfeito.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoReset = false
                    repo.apagarTudo()
                    aoSair()
                }) { Text("Apagar") }
            },
            dismissButton = { TextButton(onClick = { confirmandoReset = false }) { Text("Cancelar") } },
        )
    }
}
