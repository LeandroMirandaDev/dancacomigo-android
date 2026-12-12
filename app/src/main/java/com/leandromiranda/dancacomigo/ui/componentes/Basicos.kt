package com.leandromiranda.dancacomigo.ui.componentes

import androidx.compose.runtime.getValue
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leandromiranda.dancacomigo.ui.theme.LocalEscuro
import com.leandromiranda.dancacomigo.ui.theme.LocalGradiente
import com.leandromiranda.dancacomigo.ui.theme.corSobre

/** Fundo das telas: cor do tema com brilhos suaves do degradê da marca. */
@Composable
fun FundoDeTela(modifier: Modifier = Modifier, conteudo: @Composable () -> Unit) {
    val gradiente = LocalGradiente.current
    val escuro = LocalEscuro.current
    val alfa = if (escuro) 0.22f else 0.14f
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(gradiente.first().copy(alpha = alfa), Color.Transparent),
                        center = Offset(size.width * 0.05f, size.height * 0.02f),
                        radius = size.width * 0.9f,
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.05f, size.height * 0.02f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(gradiente.last().copy(alpha = alfa), Color.Transparent),
                        center = Offset(size.width * 1.0f, size.height * 0.28f),
                        radius = size.width * 0.8f,
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * 1.0f, size.height * 0.28f),
                )
            },
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onBackground,
        ) { conteudo() }
    }
}

/** Cabeçalho de tela com título grande e botão de voltar opcional. */
@Composable
fun Cabecalho(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    aoVoltar: (() -> Unit)? = null,
    margemHorizontal: androidx.compose.ui.unit.Dp = 20.dp,
    acoes: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = margemHorizontal, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (aoVoltar != null) {
            IconButton(onClick = aoVoltar, modifier = Modifier.size(44.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
            }
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitulo != null) {
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        acoes()
    }
}

@Composable
fun TituloDeSecao(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto.uppercase(),
        modifier = modifier.padding(top = 20.dp, bottom = 8.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 1.4.sp,
    )
}

/** Botão principal com o degradê da marca. */
@Composable
fun BotaoPrimario(
    texto: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    carregando: Boolean = false,
    habilitado: Boolean = true,
) {
    val gradiente = LocalGradiente.current
    val corTexto = corSobre(gradiente[gradiente.size / 2])
    val forma = RoundedCornerShape(28.dp)
    val ativo = habilitado && !carregando
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(forma)
            .background(
                if (ativo) Brush.horizontalGradient(gradiente)
                else Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant)),
            )
            .clickable(enabled = ativo, onClick = aoClicar),
        contentAlignment = Alignment.Center,
    ) {
        if (carregando) {
            CircularProgressIndicator(Modifier.size(26.dp), color = corTexto, strokeWidth = 3.dp)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (icone != null) Icon(icone, null, tint = if (ativo) corTexto else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    texto,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (ativo) corTexto else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun BotaoSecundario(
    texto: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
) {
    val forma = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(forma)
            .border(BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)), forma)
            .clickable(onClick = aoClicar),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (icone != null) Icon(icone, null, tint = MaterialTheme.colorScheme.primary)
            Text(texto, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/** Cartão padrão: superfície do tema com borda sutil. Clicável quando [aoClicar] é informado. */
@Composable
fun Cartao(
    modifier: Modifier = Modifier,
    aoClicar: (() -> Unit)? = null,
    contorno: Brush? = null,
    conteudo: @Composable () -> Unit,
) {
    val forma = RoundedCornerShape(26.dp)
    val borda = contorno ?: Brush.linearGradient(
        listOf(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.outlineVariant),
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, borda), forma)
            .clip(forma)
            .then(if (aoClicar != null) Modifier.clickable(onClick = aoClicar) else Modifier),
        color = MaterialTheme.colorScheme.surface,
        shape = forma,
        tonalElevation = 0.dp,
    ) { conteudo() }
}

@Composable
fun CampoDeTexto(
    valor: String,
    aoMudar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    senha: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
    linhas: Int = 1,
    apoio: String? = null,
    erro: Boolean = false,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        modifier = modifier.fillMaxWidth(),
        singleLine = linhas == 1,
        minLines = linhas,
        shape = RoundedCornerShape(20.dp),
        isError = erro,
        supportingText = apoio?.let { { Text(it) } },
        visualTransformation = if (senha) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            capitalization = if (senha || teclado == KeyboardType.Email) androidx.compose.ui.text.input.KeyboardCapitalization.None
            else androidx.compose.ui.text.input.KeyboardCapitalization.Sentences,
            keyboardType = if (senha) KeyboardType.Password else teclado,
        ),
        textStyle = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
fun EstadoVazio(
    icone: ImageVector,
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    acao: (@Composable () -> Unit)? = null,
) {
    val gradiente = LocalGradiente.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(gradiente.map { it.copy(alpha = 0.25f) })),
            contentAlignment = Alignment.Center,
        ) { Icon(icone, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary) }
        Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (acao != null) {
            Spacer(Modifier.height(4.dp))
            acao()
        }
    }
}

/** Avatar redondo com as iniciais e o degradê da marca. */
@Composable
fun Avatar(nome: String, modifier: Modifier = Modifier, tamanho: Int = 44) {
    val gradiente = LocalGradiente.current
    val iniciais = nome.trim().split(" ").filter { it.isNotEmpty() }
        .let { p -> (p.firstOrNull()?.take(1).orEmpty() + (if (p.size > 1) p.last().take(1) else "")).uppercase() }
    Box(
        modifier
            .size(tamanho.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(gradiente)),
        contentAlignment = Alignment.Center,
    ) {
        Text(iniciais, color = corSobre(gradiente[gradiente.size / 2]), fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
fun Selo(texto: String, modifier: Modifier = Modifier, cor: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(cor.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) { Text(texto, style = MaterialTheme.typography.labelMedium, color = cor) }
}

/** Chip de seleção com destaque no degradê quando marcado. */
@Composable
fun Opcao(
    texto: String,
    marcado: Boolean,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fundo by animateColorAsState(
        if (marcado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        label = "opcao",
    )
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(fundo)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = aoClicar)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (marcado) Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = corSobre(MaterialTheme.colorScheme.primary))
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            color = if (marcado) corSobre(MaterialTheme.colorScheme.primary) else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun MensagemDeErro(texto: String?, modifier: Modifier = Modifier) {
    if (texto == null) return
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f))
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)), RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) { Text(texto, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
}

val EspacoDasTelas = PaddingValues(horizontal = 20.dp)
