package com.leandromiranda.dancacomigo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.leandromiranda.dancacomigo.data.ErroApp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatos {
    private val ptBr: Locale = Locale.forLanguageTag("pt-BR")

    fun dataHora(ms: Long): String =
        SimpleDateFormat("EEE, dd/MM 'às' HH:mm", ptBr).format(Date(ms)).replaceFirstChar { it.uppercase() }

    fun diaMes(ms: Long): String = SimpleDateFormat("dd/MM", ptBr).format(Date(ms))

    fun diaMesAno(ms: Long): String = SimpleDateFormat("dd/MM/yyyy", ptBr).format(Date(ms))

    /** "hoje", "ontem" ou "há N dias". */
    fun relativo(ms: Long, agora: Long = System.currentTimeMillis()): String {
        val dias = ((inicioDoDia(agora) - inicioDoDia(ms)) / (24L * 60 * 60 * 1000)).toInt()
        return when {
            dias <= 0 -> "hoje"
            dias == 1 -> "ontem"
            dias < 30 -> "há $dias dias"
            else -> diaMesAno(ms)
        }
    }

    fun saudacao(agora: Long = System.currentTimeMillis()): String {
        val hora = Calendar.getInstance().apply { timeInMillis = agora }.get(Calendar.HOUR_OF_DAY)
        return when {
            hora < 12 -> "Bom dia"
            hora < 18 -> "Boa tarde"
            else -> "Boa noite"
        }
    }

    fun primeiroNome(nome: String): String = nome.trim().substringBefore(' ')

    fun percentual(valor: Float): String = "${(valor * 100).toInt()}%"

    private fun inicioDoDia(ms: Long): Long = Calendar.getInstance().apply {
        timeInMillis = ms
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

/** Abre um link no navegador. Sem link, busca a música no YouTube. */
fun Context.abrirLink(link: String, buscaSeVazio: String = "") {
    val alvo = when {
        link.isNotBlank() -> if (link.startsWith("http")) link else "https://$link"
        buscaSeVazio.isNotBlank() -> "https://www.youtube.com/results?search_query=" + Uri.encode(buscaSeVazio)
        else -> return
    }
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(alvo)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { Toast.makeText(this, "Não foi possível abrir o link.", Toast.LENGTH_SHORT).show() }
}

fun Context.compartilharTexto(texto: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    runCatching { startActivity(Intent.createChooser(intent, "Compartilhar").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/** Executa [acao] e devolve a mensagem de erro (ou null se deu certo). */
inline fun tentar(acao: () -> Unit): ErroApp? =
    try {
        acao()
        null
    } catch (e: ErroApp) {
        e
    } catch (e: Exception) {
        ErroApp(ErroApp.Tipo.GENERICO, e.message ?: "Algo deu errado. Tente novamente.")
    }


/** Clique sem o efeito de ondulação (usado em ícones pequenos de seleção). */
fun Modifier.clickableSemRipple(aoClicar: () -> Unit): Modifier = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = aoClicar,
    )
}
