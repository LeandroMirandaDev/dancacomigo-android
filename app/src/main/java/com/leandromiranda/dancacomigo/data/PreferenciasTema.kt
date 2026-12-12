package com.leandromiranda.dancacomigo.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ModoDoTema(val rotulo: String) {
    SISTEMA("Automático"), CLARO("Claro"), ESCURO("Escuro"),
}

/** Guarda a paleta de cores e o modo claro/escuro escolhidos. */
class PreferenciasTema(contexto: Context) {
    private val prefs = contexto.getSharedPreferences("tema", Context.MODE_PRIVATE)

    private val _paletaId = MutableStateFlow(prefs.getString("paleta", "neon") ?: "neon")
    val paletaId: StateFlow<String> = _paletaId.asStateFlow()

    private val _modo = MutableStateFlow(
        runCatching { ModoDoTema.valueOf(prefs.getString("modo", ModoDoTema.ESCURO.name)!!) }
            .getOrDefault(ModoDoTema.ESCURO),
    )
    val modo: StateFlow<ModoDoTema> = _modo.asStateFlow()

    fun escolherPaleta(id: String) {
        _paletaId.value = id
        prefs.edit().putString("paleta", id).apply()
    }

    fun escolherModo(modo: ModoDoTema) {
        _modo.value = modo
        prefs.edit().putString("modo", modo.name).apply()
    }
}
