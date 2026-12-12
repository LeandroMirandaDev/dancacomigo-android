package com.leandromiranda.dancacomigo.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.leandromiranda.dancacomigo.ui.clickableSemRipple
import com.leandromiranda.dancacomigo.ui.theme.LocalGradiente
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val ptBr: Locale = Locale.forLanguageTag("pt-BR")

/** "Quarta", "Segunda"... para uma data. */
fun LocalDate.nomeDoDia(): String =
    dayOfWeek.getDisplayName(TextStyle.FULL, ptBr).substringBefore('-').replaceFirstChar { it.uppercase() }

/** "17 de dezembro de 2026". */
fun LocalDate.porExtenso(): String =
    "$dayOfMonth de ${month.getDisplayName(TextStyle.FULL, ptBr)} de $year"

/**
 * Calendário mensal clicável, com as cores do tema.
 * Dias antes de [minima] ficam desativados.
 */
@Composable
fun Calendario(
    selecionada: LocalDate?,
    aoSelecionar: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    minima: LocalDate = LocalDate.now(),
) {
    val hoje = LocalDate.now()
    var mes by remember { mutableStateOf(YearMonth.from(selecionada ?: hoje)) }
    val gradiente = LocalGradiente.current

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Cabeçalho: mês e ano com setas.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val podeVoltar = mes.isAfter(YearMonth.from(minima))
            IconButton(onClick = { mes = mes.minusMonths(1) }, enabled = podeVoltar, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Mês anterior")
            }
            Text(
                "${mes.month.getDisplayName(TextStyle.FULL, ptBr).replaceFirstChar { it.uppercase() }} ${mes.year}",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { mes = mes.plusMonths(1) }, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Próximo mês")
            }
        }

        // Dias da semana (domingo primeiro).
        val ordem = listOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY)
        Row(Modifier.fillMaxWidth()) {
            ordem.forEach { d ->
                Text(
                    d.getDisplayName(TextStyle.NARROW, ptBr).uppercase(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Grade de dias.
        val primeiro = mes.atDay(1)
        val deslocamento = primeiro.dayOfWeek.value % 7 // domingo = 0
        val total = deslocamento + mes.lengthOfMonth()
        val linhas = (total + 6) / 7
        for (l in 0 until linhas) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val dia = l * 7 + c - deslocamento + 1
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                        if (dia in 1..mes.lengthOfMonth()) {
                            val data = mes.atDay(dia)
                            val ativo = !data.isBefore(minima)
                            val marcado = data == selecionada
                            val ehHoje = data == hoje
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .then(
                                        when {
                                            marcado -> Modifier.background(Brush.linearGradient(gradiente))
                                            ehHoje -> Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            else -> Modifier
                                        },
                                    )
                                    .then(if (ativo) Modifier.clickableSemRipple { aoSelecionar(data) } else Modifier),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "$dia",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (marcado || ehHoje) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        marcado -> Color.White
                                        !ativo -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
