package com.leandromiranda.dancacomigo.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** Uma paleta completa: esquema claro, esquema escuro e o degradê da marca. */
data class PaletaDeTema(
    val id: String,
    val nome: String,
    val descricao: String,
    val gradiente: List<Color>,
    val claro: ColorScheme,
    val escuro: ColorScheme,
)

/** Cor de texto legível sobre [fundo]. */
fun corSobre(fundo: Color): Color =
    if (fundo.luminance() > 0.42f) Color(0xFF160B26) else Color.White

private val TextoEscuro = Color(0xFFF4F0FA)
private val TextoEscuroSuave = Color(0xFFCBC0DD)
private val TextoClaro = Color(0xFF1E1530)
private val TextoClaroSuave = Color(0xFF5B4E73)

private fun escuro(
    primaria: Color, secundaria: Color, terciaria: Color,
    fundo: Color, superficie: Color, variante: Color,
) = darkColorScheme(
    primary = primaria, onPrimary = corSobre(primaria),
    primaryContainer = variante, onPrimaryContainer = primaria,
    secondary = secundaria, onSecondary = corSobre(secundaria),
    secondaryContainer = variante, onSecondaryContainer = secundaria,
    tertiary = terciaria, onTertiary = corSobre(terciaria),
    tertiaryContainer = variante, onTertiaryContainer = terciaria,
    background = fundo, onBackground = TextoEscuro,
    surface = superficie, onSurface = TextoEscuro,
    surfaceVariant = variante, onSurfaceVariant = TextoEscuroSuave,
    surfaceContainer = superficie, surfaceContainerHigh = variante, surfaceContainerHighest = variante,
    outline = TextoEscuroSuave.copy(alpha = 0.55f),
    outlineVariant = TextoEscuroSuave.copy(alpha = 0.25f),
    error = Color(0xFFFF6B7D), onError = Color(0xFF2B0008),
)

private fun claro(
    primaria: Color, secundaria: Color, terciaria: Color,
    fundo: Color, superficie: Color, variante: Color,
) = lightColorScheme(
    primary = primaria, onPrimary = corSobre(primaria),
    primaryContainer = variante, onPrimaryContainer = primaria,
    secondary = secundaria, onSecondary = corSobre(secundaria),
    secondaryContainer = variante, onSecondaryContainer = secundaria,
    tertiary = terciaria, onTertiary = corSobre(terciaria),
    tertiaryContainer = variante, onTertiaryContainer = terciaria,
    background = fundo, onBackground = TextoClaro,
    surface = superficie, onSurface = TextoClaro,
    surfaceVariant = variante, onSurfaceVariant = TextoClaroSuave,
    surfaceContainer = superficie, surfaceContainerHigh = variante, surfaceContainerHighest = variante,
    outline = TextoClaroSuave.copy(alpha = 0.55f),
    outlineVariant = TextoClaroSuave.copy(alpha = 0.22f),
    error = Color(0xFFB3261E), onError = Color.White,
)

object Paletas {
    val Neon = PaletaDeTema(
        id = "neon", nome = "Neon", descricao = "Noite de pista, rosa e ciano",
        gradiente = listOf(Color(0xFFFF4DA6), Color(0xFF8B5CF6), Color(0xFF3DDCFF)),
        escuro = escuro(
            Color(0xFFFF4DA6), Color(0xFF3DDCFF), Color(0xFFFFC857),
            Color(0xFF0C0818), Color(0xFF171029), Color(0xFF241A3D),
        ),
        claro = claro(
            Color(0xFFC21E7E), Color(0xFF0B6F8C), Color(0xFF8F6200),
            Color(0xFFFBF6FF), Color(0xFFFFFFFF), Color(0xFFF1E6FB),
        ),
    )

    val Carnaval = PaletaDeTema(
        id = "carnaval", nome = "Carnaval", descricao = "Roxo, fúcsia e dourado",
        gradiente = listOf(Color(0xFF7B2FF7), Color(0xFFE5399B), Color(0xFFFFB347)),
        escuro = escuro(
            Color(0xFFFF5FC0), Color(0xFFFFC145), Color(0xFFB68CFF),
            Color(0xFF1A0733), Color(0xFF260F45), Color(0xFF371B5F),
        ),
        claro = claro(
            Color(0xFFB5156F), Color(0xFF8D5C00), Color(0xFF6A3FC4),
            Color(0xFFFFF5FB), Color(0xFFFFFFFF), Color(0xFFFAE6F3),
        ),
    )

    val Oceano = PaletaDeTema(
        id = "oceano", nome = "Oceano", descricao = "Azul profundo e turquesa",
        gradiente = listOf(Color(0xFF0EA5E9), Color(0xFF2DD4BF), Color(0xFF86EFAC)),
        escuro = escuro(
            Color(0xFF2DD4BF), Color(0xFF60A5FA), Color(0xFFFF8A65),
            Color(0xFF06161C), Color(0xFF0C242D), Color(0xFF14363F),
        ),
        claro = claro(
            Color(0xFF00796B), Color(0xFF1D5FB8), Color(0xFFB93A0B),
            Color(0xFFF2FBFA), Color(0xFFFFFFFF), Color(0xFFDDF3F0),
        ),
    )

    val PorDoSol = PaletaDeTema(
        id = "por_do_sol", nome = "Pôr do sol", descricao = "Laranja quente e coral",
        gradiente = listOf(Color(0xFFFF5D73), Color(0xFFFF8A4C), Color(0xFFFFD166)),
        escuro = escuro(
            Color(0xFFFF8A4C), Color(0xFFFF5D73), Color(0xFFFFD166),
            Color(0xFF1F0B0B), Color(0xFF2B1412), Color(0xFF3D1E1A),
        ),
        claro = claro(
            Color(0xFFC2410C), Color(0xFFBE123C), Color(0xFF8A6100),
            Color(0xFFFFF7F2), Color(0xFFFFFFFF), Color(0xFFFCE7DC),
        ),
    )

    val Floresta = PaletaDeTema(
        id = "floresta", nome = "Floresta", descricao = "Verde viçoso e lima",
        gradiente = listOf(Color(0xFF22C55E), Color(0xFF7BE495), Color(0xFFD9F36B)),
        escuro = escuro(
            Color(0xFF7BE495), Color(0xFFD9F36B), Color(0xFFFFB27A),
            Color(0xFF08150E), Color(0xFF10241A), Color(0xFF1B3A29),
        ),
        claro = claro(
            Color(0xFF1B7A3E), Color(0xFF566F00), Color(0xFFB45309),
            Color(0xFFF4FBF5), Color(0xFFFFFFFF), Color(0xFFE0F2E4),
        ),
    )

    val todas = listOf(Neon, Carnaval, Oceano, PorDoSol, Floresta)

    fun porId(id: String): PaletaDeTema = todas.firstOrNull { it.id == id } ?: Neon
}
