package com.leandromiranda.dancacomigo.ui

import androidx.compose.runtime.compositionLocalOf
import com.leandromiranda.dancacomigo.data.PreferenciasTema
import com.leandromiranda.dancacomigo.data.Repositorio

val LocalRepositorio = compositionLocalOf<Repositorio> { error("Repositorio não fornecido") }
val LocalPreferenciasTema = compositionLocalOf<PreferenciasTema> { error("PreferenciasTema não fornecidas") }
