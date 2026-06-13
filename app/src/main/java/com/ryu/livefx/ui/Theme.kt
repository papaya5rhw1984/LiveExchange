package com.ryu.livefx.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

data class FxTheme(val name: String, val emoji: String, val accent: Long, val dark: Boolean, val bg: Long, val surface: Long)

val FX_THEMES = listOf(
    FxTheme("모던",   "🟦", 0xFF2E6BE6, false, 0xFFFFFFFF, 0xFFF1F4F9),
    FxTheme("귀여움", "🌸", 0xFFEC6FA6, false, 0xFFFFF1F7, 0xFFFCE1EC),
    FxTheme("시크",   "🖤", 0xFFCED2DA, true,  0xFF15171C, 0xFF23262D),
    FxTheme("민트",   "🌿", 0xFF15B79A, false, 0xFFEFFBF8, 0xFFDFF4EE),
    FxTheme("선셋",   "🌅", 0xFFF0824F, false, 0xFFFFF6F0, 0xFFFCE7DB)
)

object Brand { val Accent = Color(0xFF2E6BE6) }

@Composable
fun AppTheme(themeIndex: Int = 0, content: @Composable () -> Unit) {
    val t = FX_THEMES[themeIndex.coerceIn(0, FX_THEMES.size - 1)]
    val cs = if (t.dark)
        darkColorScheme(primary = Color(t.accent), background = Color(t.bg),
            surface = Color(t.surface), surfaceVariant = Color(t.surface))
    else
        lightColorScheme(primary = Color(t.accent), background = Color(t.bg),
            surface = Color(t.surface), surfaceVariant = Color(t.surface))
    MaterialTheme(colorScheme = cs, content = content)
}
