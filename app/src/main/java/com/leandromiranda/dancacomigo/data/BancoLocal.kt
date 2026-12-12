package com.leandromiranda.dancacomigo.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Persistência 100% local: um único `banco.json` na pasta privada do app.
 * Toda alteração passa por [alterar], que atualiza o [estado] e grava o arquivo.
 */
class BancoLocal(private val arquivo: File) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val _estado = MutableStateFlow(carregar())
    val estado: StateFlow<Banco> = _estado.asStateFlow()

    @Synchronized
    fun alterar(bloco: (Banco) -> Banco) {
        val novo = bloco(_estado.value)
        _estado.value = novo
        salvar(novo)
    }

    @Synchronized
    fun redefinir(novo: Banco) {
        _estado.value = novo
        salvar(novo)
    }

    private fun carregar(): Banco {
        val existente = runCatching {
            if (arquivo.exists()) json.decodeFromString<Banco>(arquivo.readText()) else null
        }.getOrNull()
        return existente ?: Banco().also { salvar(it) }
    }

    private fun salvar(banco: Banco) {
        arquivo.parentFile?.mkdirs()
        val temporario = File(arquivo.parentFile, arquivo.name + ".tmp")
        temporario.writeText(json.encodeToString(banco))
        if (!temporario.renameTo(arquivo)) {
            arquivo.writeText(temporario.readText())
            temporario.delete()
        }
    }
}
