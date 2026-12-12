package com.leandromiranda.dancacomigo.ui.telas

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.leandromiranda.dancacomigo.DancaApp
import com.leandromiranda.dancacomigo.data.ArmazenamentoLocal
import com.leandromiranda.dancacomigo.data.ErroApp
import com.leandromiranda.dancacomigo.data.Seguranca
import com.leandromiranda.dancacomigo.data.Sensibilidade
import com.leandromiranda.dancacomigo.data.Step
import com.leandromiranda.dancacomigo.pose.AnalisadorDePose
import com.leandromiranda.dancacomigo.ui.tentar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Fluxo de criação de um step: escolher vídeo da galeria → copiar → detectar o corpo e gerar as setas →
 * revisar (sensibilidade, analisar de novo, refazer) → aprovar.
 */
class ConstruirStepViewModel(app: Application) : AndroidViewModel(app) {

    sealed interface Estado {
        data object Parado : Estado
        data object Copiando : Estado
        data class Analisando(val progresso: Float) : Estado
        data class Pronto(val step: Step) : Estado
        data class Falhou(val mensagem: String) : Estado
    }

    private val repositorio = (app as DancaApp).repositorio
    private val armazenamento = ArmazenamentoLocal(app)
    private val analisador = AnalisadorDePose()

    private val _estado = MutableStateFlow<Estado>(Estado.Parado)
    val estado: StateFlow<Estado> = _estado.asStateFlow()

    private var arquivoAtual: String? = null
    private var tituloAtual: String = ""
    private var aprovado = false
    private var tarefa: Job? = null

    fun iniciar(uri: Uri, titulo: String) {
        descartarArquivo()
        tituloAtual = titulo
        tarefa?.cancel()
        tarefa = viewModelScope.launch {
            try {
                _estado.value = Estado.Copiando
                val nome = withContext(Dispatchers.IO) { armazenamento.copiarVideo(uri) }
                arquivoAtual = nome
                analisar(nome)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = Estado.Falhou(e.message ?: "Não foi possível ler este vídeo.")
            }
        }
    }

    fun analisarDeNovo() {
        val nome = arquivoAtual ?: return
        tarefa?.cancel()
        tarefa = viewModelScope.launch {
            try {
                analisar(nome)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = Estado.Falhou(e.message ?: "Não foi possível analisar o vídeo.")
            }
        }
    }

    private suspend fun analisar(nome: String) {
        _estado.value = Estado.Analisando(0f)
        val resultado = analisador.analisar(armazenamento.arquivo(nome)) { _estado.value = Estado.Analisando(it) }
        val resumo = if (resultado.visaoIndisponivel) {
            "O detector de movimento não respondeu neste aparelho. ${resultado.resumo}"
        } else {
            resultado.resumo
        }
        _estado.value = Estado.Pronto(
            Step(
                id = Seguranca.novoId(),
                ordem = 0,
                titulo = tituloAtual,
                videoArquivo = nome,
                duracaoMs = resultado.duracaoMs,
                proporcao = resultado.proporcao,
                intervaloMs = resultado.intervaloMs,
                quadros = resultado.quadros,
                sensibilidade = Sensibilidade.NORMAL,
                resumoDaAnalise = resumo,
                semDeteccao = !resultado.encontrouPessoa,
            ),
        )
    }

    /** Muda só o limite das setas; os quadros detectados continuam os mesmos. */
    fun mudarSensibilidade(nova: Sensibilidade) {
        val atual = _estado.value
        if (atual is Estado.Pronto) _estado.value = Estado.Pronto(atual.step.copy(sensibilidade = nova))
    }

    fun refazer() {
        tarefa?.cancel()
        descartarArquivo()
        _estado.value = Estado.Parado
    }

    /** Salva o step na coreografia. Devolve o erro, se houver. */
    fun aprovar(coreografiaId: String): ErroApp? {
        val atual = _estado.value as? Estado.Pronto ?: return null
        val erro = tentar { repositorio.salvarStepAprovado(coreografiaId, atual.step) }
        if (erro == null) aprovado = true
        return erro
    }

    private fun descartarArquivo() {
        if (!aprovado) arquivoAtual?.let { armazenamento.remover(it) }
        arquivoAtual = null
    }

    override fun onCleared() {
        tarefa?.cancel()
        analisador.fechar()
        descartarArquivo()
        super.onCleared()
    }
}
