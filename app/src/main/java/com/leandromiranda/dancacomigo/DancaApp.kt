package com.leandromiranda.dancacomigo

import android.app.Application
import com.leandromiranda.dancacomigo.data.ArmazenamentoLocal
import com.leandromiranda.dancacomigo.data.BancoLocal
import com.leandromiranda.dancacomigo.data.PreferenciasTema
import com.leandromiranda.dancacomigo.data.Repositorio
import java.io.File

class DancaApp : Application() {
    lateinit var repositorio: Repositorio
        private set
    lateinit var preferenciasTema: PreferenciasTema
        private set

    override fun onCreate() {
        super.onCreate()
        val banco = BancoLocal(File(filesDir, "banco.json"))
        repositorio = Repositorio(banco, ArmazenamentoLocal(this))
        preferenciasTema = PreferenciasTema(this)
    }
}
