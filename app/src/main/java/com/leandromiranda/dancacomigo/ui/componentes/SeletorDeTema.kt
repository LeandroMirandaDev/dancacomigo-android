package com.leandromiranda.dancacomigo.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.data.ModoDoTema
import com.leandromiranda.dancacomigo.data.PreferenciasTema
import com.leandromiranda.dancacomigo.ui.theme.Paletas
import com.leandromiranda.dancacomigo.ui.theme.corSobre

/** Escolha de paleta de cores e de modo claro/escuro. Aplica na hora. */
@Composable
fun SeletorDeTema(preferencias: PreferenciasTema, modifier: Modifier = Modifier) {
    val paletaAtual by preferencias.paletaId.collectAsState()
    val modoAtual by preferencias.modo.collectAsState()

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Cores", style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Paletas.todas.forEach { paleta ->
                val marcada = paleta.id == paletaAtual
                Column(
                    Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { preferencias.escolherPaleta(paleta.id) }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(paleta.gradiente))
                            .border(
                                BorderStroke(if (marcada) 3.dp else 1.dp, if (marcada) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (marcada) Icon(Icons.Rounded.Check, "Selecionado", tint = corSobre(paleta.gradiente[1]))
                    }
                    Text(paleta.nome, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Text(
            Paletas.porId(paletaAtual).descricao,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text("Modo", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModoDoTema.entries.forEach { modo ->
                Opcao(modo.rotulo, modo == modoAtual, { preferencias.escolherModo(modo) })
            }
        }
    }
}
