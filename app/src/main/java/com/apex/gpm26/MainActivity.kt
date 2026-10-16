package com.apex.gpm26

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apex.gpm26.ui.GameViewModel
import com.apex.gpm26.ui.components.parse
import com.apex.gpm26.ui.navigation.ApexNavHost
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.ApexTheme
import com.apex.gpm26.util.SoundEngine

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val career by vm.career.collectAsStateWithLifecycle()
            val teamColor = career?.playerTeam()?.primary?.let { Color.parse(it) }
            ApexTheme(reduceMotion = career?.reduceMotion == true, teamPrimary = teamColor ?: ApexOrange) {
                Surface(Modifier.fillMaxSize()) {
                    ApexNavHost(vm)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vm.pauseRace()
        SoundEngine.suspendAll()
    }
}
