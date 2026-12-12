package com.leandromiranda.dancacomigo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import android.app.Activity
import com.leandromiranda.dancacomigo.data.ModoDoTema

/** Degradê da marca da paleta atual (usado em botões, destaques e fundos). */
val LocalGradiente = staticCompositionLocalOf { Paletas.Neon.gradiente }

/** Verdadeiro quando o tema atual é escuro. */
val LocalEscuro = staticCompositionLocalOf { true }

private val Titulos = FontFamily.SansSerif

// Textos maiores que o padrão: leitura confortável para todas as idades.
private val Tipografia = Typography(
    displayLarge = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.8).sp),
    displaySmall = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.6).sp),
    headlineLarge = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 34.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 30.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 18.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
)

private val Formas = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(36.dp),
)

@Composable
fun DancaTheme(
    paletaId: String,
    modo: ModoDoTema,
    conteudo: @Composable () -> Unit,
) {
    val paleta = Paletas.porId(paletaId)
    val escuro = when (modo) {
        ModoDoTema.SISTEMA -> isSystemInDarkTheme()
        ModoDoTema.CLARO -> false
        ModoDoTema.ESCURO -> true
    }
    val esquema = if (escuro) paleta.escuro else paleta.claro

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val janela = (view.context as? Activity)?.window
            if (janela != null) {
                val controle = WindowCompat.getInsetsController(janela, view)
                controle.isAppearanceLightStatusBars = !escuro
                controle.isAppearanceLightNavigationBars = !escuro
            }
        }
    }

    CompositionLocalProvider(
        LocalGradiente provides paleta.gradiente,
        LocalEscuro provides escuro,
    ) {
        MaterialTheme(colorScheme = esquema, typography = Tipografia, shapes = Formas, content = conteudo)
    }
}
