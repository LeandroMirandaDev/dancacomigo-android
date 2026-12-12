package com.leandromiranda.dancacomigo.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

/** Guarda os vídeos escolhidos da galeria na pasta privada do app. */
class ArmazenamentoLocal(private val contexto: Context) {

    private val pasta: File get() = pastaDeVideos(contexto)

    /** Copia o vídeo da galeria e devolve o nome do arquivo salvo. */
    fun copiarVideo(uri: Uri): String {
        pasta.mkdirs()
        val nome = "${Seguranca.novoId()}.mp4"
        val destino = File(pasta, nome)
        val entrada = contexto.contentResolver.openInputStream(uri)
            ?: throw IOException("Não foi possível abrir o vídeo escolhido.")
        entrada.use { origem -> destino.outputStream().use { saida -> origem.copyTo(saida) } }
        return nome
    }

    fun arquivo(nome: String): File = File(pasta, nome)

    fun remover(nome: String) {
        runCatching { File(pasta, nome).delete() }
    }

    fun limparTudo() {
        runCatching { pasta.deleteRecursively() }
    }

    companion object {
        fun pastaDeVideos(contexto: Context): File = File(contexto.filesDir, "videos")
        fun arquivoDe(contexto: Context, nome: String): File = File(pastaDeVideos(contexto), nome)
    }
}
