package com.kidory.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidory.app.domain.model.ReadingTheme
import com.kidory.app.ui.navigation.KidoryNavigation
import com.kidory.app.ui.theme.KidoryTheme
import com.kidory.app.ui.theme.KidoryThemeTokens

class MainActivity : ComponentActivity() {
    private val app by lazy { application as KidoryApplication }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by app.repository.readerSettings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val effectiveTheme = if (settings.followSystemTheme) {
                if (systemDark) ReadingTheme.OLED else ReadingTheme.DAYLIGHT
            } else {
                settings.theme
            }
            LaunchedEffect(effectiveTheme) {
                val style = if (effectiveTheme == ReadingTheme.DAYLIGHT) {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            KidoryTheme(readingTheme = effectiveTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = KidoryThemeTokens.palette.surfaceBase,
                ) {
                    KidoryNavigation(app = app)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        app.audioEngine.onHostPause()
        app.narrationEngine.stop()
    }

    override fun onResume() {
        super.onResume()
        app.audioEngine.onHostResume()
    }

    override fun onDestroy() {
        if (isFinishing) {
            app.narrationEngine.release()
            app.audioEngine.release()
        }
        super.onDestroy()
    }
}
