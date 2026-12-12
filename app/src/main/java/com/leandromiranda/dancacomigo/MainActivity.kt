package com.leandromiranda.dancacomigo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.leandromiranda.dancacomigo.ui.LocalPreferenciasTema
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.navegacao.AppNav
import com.leandromiranda.dancacomigo.ui.theme.DancaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as DancaApp
        setContent {
            val paletaId by app.preferenciasTema.paletaId.collectAsState()
            val modo by app.preferenciasTema.modo.collectAsState()
            CompositionLocalProvider(
                LocalRepositorio provides app.repositorio,
                LocalPreferenciasTema provides app.preferenciasTema,
            ) {
                DancaTheme(paletaId, modo) { AppNav() }
            }
        }
    }
}
