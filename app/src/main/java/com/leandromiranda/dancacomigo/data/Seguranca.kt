package com.leandromiranda.dancacomigo.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

object Seguranca {
    private val aleatorio = SecureRandom()

    // Sem 0/O, 1/I/L para evitar confusão ao digitar o código.
    private const val ALFABETO = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    fun novoId(): String = UUID.randomUUID().toString()

    fun novoSal(): String {
        val bytes = ByteArray(16).also { aleatorio.nextBytes(it) }
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hash(senha: String, sal: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest((sal + senha).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun codigo(tamanho: Int = 6): String =
        buildString { repeat(tamanho) { append(ALFABETO[aleatorio.nextInt(ALFABETO.length)]) } }

    fun normalizarCodigo(codigo: String): String =
        codigo.trim().uppercase().replace(" ", "").replace("-", "")
}
