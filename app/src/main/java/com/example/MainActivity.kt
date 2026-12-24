package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.OsStage
import com.example.ui.screens.BootScreen
import com.example.ui.screens.DesktopScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.NVOCTheme
import com.example.viewmodel.NvocViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Immersive full-screen landscape PC mode (swipe reveals system bars transiently)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            val vm: NvocViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            NVOCTheme(
                darkTheme = state.settings.isDarkMode,
                accentPrimary = state.settings.accentPreset.primary,
                accentSecondary = state.settings.accentPreset.secondary
            ) {
                Crossfade(
                    targetState = state.stage,
                    animationSpec = tween(420),
                    label = "nvoc_stage_transition"
                ) { stage ->
                    when (stage) {
                        OsStage.BOOT -> BootScreen(
                            onBootComplete = { vm.goToSetup() }
                        )
                        OsStage.SETUP -> SetupScreen(
                            state = state,
                            onImportFile = { id, uri -> vm.verifyBootFileFromUri(id, uri) },
                            onDownloadFile = { id -> vm.downloadMissingBootFile(id) },
                            onDownloadDriver = { id -> vm.downloadDriver(id) },
                            onDownloadAllDrivers = { vm.downloadAllDrivers() },
                            onStartDesktop = { withoutFiles -> vm.startDesktop(withoutFiles) },
                            onReplayBoot = { vm.replayBoot() }
                        )
                        OsStage.DESKTOP -> DesktopScreen(
                            state = state,
                            viewModel = vm
                        )
                    }
                }
            }
        }
    }
}
