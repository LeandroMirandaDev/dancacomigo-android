package com.leandromiranda.dancacomigo.ui.navegacao

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.leandromiranda.dancacomigo.data.Papel
import com.leandromiranda.dancacomigo.ui.LocalRepositorio
import com.leandromiranda.dancacomigo.ui.telas.AlunoInicioTela
import com.leandromiranda.dancacomigo.ui.telas.CadastroTela
import com.leandromiranda.dancacomigo.ui.telas.ChamadaTela
import com.leandromiranda.dancacomigo.ui.telas.CoreografiaProfessorTela
import com.leandromiranda.dancacomigo.ui.telas.EscolhaDePerfilTela
import com.leandromiranda.dancacomigo.ui.telas.LoginTela
import com.leandromiranda.dancacomigo.ui.telas.NovoStepTela
import com.leandromiranda.dancacomigo.ui.telas.ProfessorInicioTela
import com.leandromiranda.dancacomigo.ui.telas.RecadoDetalheTela
import com.leandromiranda.dancacomigo.ui.telas.SplashTela
import com.leandromiranda.dancacomigo.ui.telas.TurmaDetalheTela
import com.leandromiranda.dancacomigo.ui.telas.VerCoreografiaTela

object Rotas {
    const val SPLASH = "splash"
    const val ENTRADA = "entrada"
    const val LOGIN = "login"
    const val CADASTRO = "cadastro/{papel}"
    const val PROFESSOR = "professor"
    const val ALUNO = "aluno"
    const val TURMA = "turma/{id}"
    const val CHAMADA = "chamada/{id}"
    const val RECADO = "recado/{id}"
    const val COREOGRAFIA = "coreografia/{id}"
    const val STEP_NOVO = "step_novo/{id}"
    const val VER = "ver/{id}"

    fun cadastro(p: Papel) = "cadastro/${p.name}"
    fun turma(id: String) = "turma/$id"
    fun chamada(id: String) = "chamada/$id"
    fun recado(id: String) = "recado/$id"
    fun coreografia(id: String) = "coreografia/$id"
    fun stepNovo(id: String) = "step_novo/$id"
    fun ver(id: String) = "ver/$id"
    fun inicioDe(p: Papel) = if (p == Papel.PROFESSOR) PROFESSOR else ALUNO
}

private fun NavController.irPara(rota: String) {
    navigate(rota) { popUpTo(0) { inclusive = true }; launchSingleTop = true }
}

private val argId = listOf(navArgument("id") { type = NavType.StringType })

@Composable
fun AppNav(nav: NavHostController = rememberNavController()) {
    val repo = LocalRepositorio.current
    val banco by repo.estado.collectAsState()
    val usuario = banco.usuarios.firstOrNull { it.id == banco.sessaoUsuarioId }

    fun sair() {
        repo.sair()
        nav.irPara(Rotas.ENTRADA)
    }

    NavHost(nav, startDestination = Rotas.SPLASH) {
        composable(Rotas.SPLASH) {
            SplashTela(nome = usuario?.nome?.trim()?.substringBefore(' ')) {
                val destino = usuario?.let { Rotas.inicioDe(it.papel) } ?: Rotas.ENTRADA
                nav.irPara(destino)
            }
        }
        composable(Rotas.ENTRADA) {
            EscolhaDePerfilTela(
                aoEscolher = { nav.navigate(Rotas.cadastro(it)) },
                aoEntrar = { nav.navigate(Rotas.LOGIN) },
            )
        }
        composable(Rotas.LOGIN) {
            LoginTela(
                aoEntrar = { nav.irPara(Rotas.inicioDe(it)) },
                aoCriarConta = { nav.navigate(Rotas.cadastro(it)) },
                aoVoltar = { nav.popBackStack() },
            )
        }
        composable(Rotas.CADASTRO, arguments = listOf(navArgument("papel") { type = NavType.StringType })) { e ->
            val papel = runCatching { Papel.valueOf(e.arguments?.getString("papel").orEmpty()) }.getOrDefault(Papel.ALUNO)
            CadastroTela(
                papel = papel,
                aoConcluir = { nav.irPara(Rotas.inicioDe(it)) },
                aoVoltar = { nav.popBackStack() },
                aoIrParaLogin = { nav.navigate(Rotas.LOGIN) { popUpTo(Rotas.ENTRADA) } },
            )
        }
        composable(Rotas.PROFESSOR) {
            ProfessorInicioTela(
                aoAbrirTurma = { nav.navigate(Rotas.turma(it)) },
                aoAbrirCoreografia = { nav.navigate(Rotas.coreografia(it)) },
                aoSair = ::sair,
            )
        }
        composable(Rotas.ALUNO) {
            AlunoInicioTela(
                aoAbrirRecado = { nav.navigate(Rotas.recado(it)) },
                aoAbrirCoreografia = { nav.navigate(Rotas.ver(it)) },
                aoSair = ::sair,
            )
        }
        composable(Rotas.TURMA, arguments = argId) { e ->
            TurmaDetalheTela(
                turmaId = e.arguments?.getString("id").orEmpty(),
                aoVoltar = { nav.popBackStack() },
                aoAbrirChamada = { nav.navigate(Rotas.chamada(it)) },
                aoAbrirRecado = { nav.navigate(Rotas.recado(it)) },
            )
        }
        composable(Rotas.CHAMADA, arguments = argId) { e ->
            ChamadaTela(e.arguments?.getString("id").orEmpty()) { nav.popBackStack() }
        }
        composable(Rotas.RECADO, arguments = argId) { e ->
            RecadoDetalheTela(e.arguments?.getString("id").orEmpty()) { nav.popBackStack() }
        }
        composable(Rotas.COREOGRAFIA, arguments = argId) { e ->
            val id = e.arguments?.getString("id").orEmpty()
            CoreografiaProfessorTela(
                coreografiaId = id,
                aoVoltar = { nav.popBackStack() },
                aoAdicionarStep = { nav.navigate(Rotas.stepNovo(id)) },
                aoVer = { nav.navigate(Rotas.ver(id)) },
            )
        }
        composable(Rotas.STEP_NOVO, arguments = argId) { e ->
            NovoStepTela(
                coreografiaId = e.arguments?.getString("id").orEmpty(),
                aoConcluir = { nav.popBackStack() },
                aoVoltar = { nav.popBackStack() },
            )
        }
        composable(Rotas.VER, arguments = argId) { e ->
            VerCoreografiaTela(e.arguments?.getString("id").orEmpty()) { nav.popBackStack() }
        }
    }
}
