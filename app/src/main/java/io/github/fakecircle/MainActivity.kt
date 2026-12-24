package io.github.fakecircle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: CircleViewModel = viewModel()
            val dark = when (vm.data?.theme) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply { isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark }
            }
            val palette = if (dark) darkColorScheme(primary=Color(0xFF58BE6B), background=Color(0xFF111111), surface=Color(0xFF191919), onSurface=Color(0xFFCCCCCC), onBackground=Color(0xFFCCCCCC), surfaceVariant=Color(0xFF222222), onSurfaceVariant=Color(0xFF888888), secondary=Color(0xFF8995AA))
                else lightColorScheme(primary=Color(0xFF07C160), background=Color(0xFFEDEDED), surface=Color.White, onSurface=Color(0xFF181818), onBackground=Color(0xFF181818), surfaceVariant=Color(0xFFF3F3F3), onSurfaceVariant=Color(0xFF888888), secondary=Color(0xFF576B95))
            MaterialTheme(colorScheme=palette) {
                val data = vm.data
                if (data == null) Surface { if (vm.loadError.isBlank()) CircularProgressIndicator() else Text(vm.loadError) }
                else Surface(color = palette.background, contentColor = palette.onSurface) { CircleApp(vm, data) }
            }
        }
    }
}
