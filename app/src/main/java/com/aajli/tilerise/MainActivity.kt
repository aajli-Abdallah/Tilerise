// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.aajli.tilerise.ui.GameScreen
import com.aajli.tilerise.ui.SettingsScreen
import com.aajli.tilerise.ui.StatsScreen
import com.aajli.tilerise.ui.TileriseTheme
import com.aajli.tilerise.ui.WelcomeScreen

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !vm.ui.value.loaded }
        enableEdgeToEdge()
        setContent { TileriseApp(vm) }
    }

    override fun onStart() {
        super.onStart()
        vm.setForeground(true)
    }

    override fun onStop() {
        vm.setForeground(false)
        super.onStop()
    }
}

@Composable
fun TileriseApp(vm: GameViewModel) {
    val s = vm.settings
    val themeMode by s.themeMode.collectAsState()
    val dynamic by s.dynamicColor.collectAsState()
    val welcomeSeen by s.welcomeSeen.collectAsState()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showStats by rememberSaveable { mutableStateOf(false) }

    TileriseTheme(themeMode, dynamic) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when {
                !welcomeSeen -> WelcomeScreen(onStart = { s.setWelcomeSeen(true) })
                showStats -> {
                    BackHandler { showStats = false }
                    StatsScreen(vm, onBack = { showStats = false })
                }
                showSettings -> {
                    BackHandler { showSettings = false }
                    SettingsScreen(s, onBack = { showSettings = false }, onStats = { showStats = true })
                }
                else -> GameScreen(vm, onSettings = { showSettings = true })
            }
        }
    }
}
