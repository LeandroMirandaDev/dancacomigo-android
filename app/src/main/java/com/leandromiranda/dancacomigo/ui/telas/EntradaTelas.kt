package com.leandromiranda.dancacomigo.ui.telas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.R
import com.leandromiranda.dancacomigo.data.ErroApp
import com.leandromiranda.dancacomigo.data.Papel
import com.leandromiranda.dancacomigo.ui.LocalPreferenciasTema
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.componentes.BotaoPrimario
import com.leandromiranda.dancacomigo.ui.componentes.BotaoSecundario
import com.leandromiranda.dancacomigo.ui.componentes.Cabecalho
import com.leandromiranda.dancacomigo.ui.componentes.CampoDeTexto
import com.leandromiranda.dancacomigo.ui.componentes.Cartao
import com.leandromiranda.dancacomigo.ui.componentes.FundoDeTela
import com.leandromiranda.dancacomigo.ui.componentes.MensagemDeErro
import com.leandromiranda.dancacomigo.ui.componentes.SeletorDeTema
import com.leandromiranda.dancacomigo.ui.tentar
import com.leandromiranda.dancacomigo.ui.theme.LocalGradiente

/** Primeira tela: "Sou Professor" ou "Sou Aluno". */
@Composable
fun EscolhaDePerfilTela(
    aoEscolher: (Papel) -> Unit,
    aoEntrar: () -> Unit,
) {
    val gradiente = LocalGradiente.current
    var mostrarTemas by remember { mutableStateOf(false) }

    FundoDeTela {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(330.dp)) {
                listOf(R.drawable.splash_fundo, R.drawable.splash_dancarina).forEach { img ->
                    Image(
                        painterResource(img),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                    )
                }
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color(0x990C0818),
                            0.5f to Color.Transparent,
                            1f to MaterialTheme.colorScheme.background,
                        ),
                    ),
                )
                IconButton(
                    onClick = { mostrarTemas = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f)),
                ) { Icon(Icons.Rounded.Palette, "Trocar tema", tint = Color.White) }
            }

            Column(
                Modifier.padding(horizontal = 24.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("Dança Comigo", style = MaterialTheme.typography.displaySmall)
                Text(
                    "Organize as aulas, acompanhe a turma e aprenda cada passo.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))

                CartaoDePerfil(
                    titulo = "Sou Professor",
                    texto = "Crio turmas, aulas, recados e coreografias.",
                    icone = { Icon(Icons.Rounded.School, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp)) },
                    contorno = Brush.horizontalGradient(gradiente),
                    aoClicar = { aoEscolher(Papel.PROFESSOR) },
                )
                CartaoDePerfil(
                    titulo = "Sou Aluno",
                    texto = "Entro com o código da turma e danço junto.",
                    icone = { Icon(Icons.Rounded.Person, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp)) },
                    contorno = Brush.horizontalGradient(gradiente.reversed()),
                    aoClicar = { aoEscolher(Papel.ALUNO) },
                )

                BotaoSecundario("Já tenho conta · Entrar", aoEntrar)

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (mostrarTemas) {
        AlertDialog(
            onDismissRequest = { mostrarTemas = false },
            title = { Text("Escolha seu tema") },
            text = { SeletorDeTema(LocalPreferenciasTema.current) },
            confirmButton = { TextButton(onClick = { mostrarTemas = false }) { Text("Pronto") } },
        )
    }
}

@Composable
private fun CartaoDePerfil(
    titulo: String,
    texto: String,
    icone: @Composable () -> Unit,
    contorno: Brush,
    aoClicar: () -> Unit,
) {
    Cartao(aoClicar = aoClicar, contorno = contorno) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) { icone() }
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleLarge)
                Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun LoginTela(
    aoEntrar: (Papel) -> Unit,
    aoCriarConta: (Papel) -> Unit,
    aoVoltar: () -> Unit,
) {
    val repo = LocalRepositorio.current
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<ErroApp?>(null) }

    FundoDeTela {
        Column(Modifier.fillMaxSize().imePadding()) {
            Cabecalho("Bem-vindo de volta!", subtitulo = "Entre com seu e-mail e senha.", aoVoltar = aoVoltar)
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CampoDeTexto(email, { email = it; erro = null }, "E-mail", teclado = KeyboardType.Email)
                CampoDeTexto(senha, { senha = it; erro = null }, "Senha", senha = true)

                MensagemDeErro(erro?.message)
                if (erro?.tipo == ErroApp.Tipo.CONTA_NAO_ENCONTRADA) {
                    Text("Ainda não tem conta? Crie agora:", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BotaoSecundario("Sou Aluno", { aoCriarConta(Papel.ALUNO) }, Modifier.weight(1f))
                        BotaoSecundario("Sou Professor", { aoCriarConta(Papel.PROFESSOR) }, Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(4.dp))
                BotaoPrimario("Entrar", aoClicar = {
                    var papel: Papel? = null
                    erro = tentar { papel = repo.entrar(email, senha).papel }
                    papel?.let(aoEntrar)
                })
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun CadastroTela(
    papel: Papel,
    aoConcluir: (Papel) -> Unit,
    aoVoltar: () -> Unit,
    aoIrParaLogin: () -> Unit,
) {
    val repo = LocalRepositorio.current
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<ErroApp?>(null) }
    val professor = papel == Papel.PROFESSOR
    val primeiro = professor && repo.primeiroProfessor()

    FundoDeTela {
        Column(Modifier.fillMaxSize().imePadding()) {
            Cabecalho(
                if (professor) "Criar conta de Professor" else "Criar conta de Aluno",
                subtitulo = when {
                    !professor -> "Use o código de convite da sua turma."
                    primeiro -> "Esta será a conta principal do app neste aparelho."
                    else -> "Use o código de professor que você recebeu."
                },
                aoVoltar = aoVoltar,
            )
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CampoDeTexto(nome, { nome = it; erro = null }, "Nome completo")
                CampoDeTexto(email, { email = it; erro = null }, "E-mail", teclado = KeyboardType.Email)
                CampoDeTexto(senha, { senha = it; erro = null }, "Senha", senha = true, apoio = "Mínimo de 6 caracteres")
                if (!primeiro) {
                    CampoDeTexto(
                        codigo, { codigo = it.uppercase(); erro = null },
                        if (professor) "Código de professor" else "Código de convite",
                        apoio = if (professor) "Cada código só pode ser usado uma vez." else "Seis letras e números, fornecidos pelo professor.",
                        erro = erro?.tipo == ErroApp.Tipo.CODIGO_INVALIDO,
                    )
                }
                MensagemDeErro(erro?.message)

                BotaoPrimario(if (professor) "Criar conta de Professor" else "Entrar na turma", aoClicar = {
                    erro = tentar {
                        if (professor) repo.cadastrarProfessor(nome, email, senha, codigo)
                        else repo.cadastrarAluno(nome, email, senha, codigo)
                    }
                    if (erro == null) aoConcluir(papel)
                })
                TextButton(onClick = aoIrParaLogin, modifier = Modifier.fillMaxWidth()) { Text("Já tenho conta · Entrar") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
