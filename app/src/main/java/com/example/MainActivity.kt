package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AssistantViewModel
import com.example.ui.components.AppNavDestination
import com.example.ui.components.BottomNavBar
import com.example.ui.screens.AlarmsScreen
import com.example.ui.screens.AssistantHomeScreen
import com.example.ui.screens.CallManagerScreen
import com.example.ui.screens.KnowledgeHelpScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.theme.DarkBg
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkAndRequestPermissions()

        setContent {
            MyApplicationTheme {
                MainAssistantApp()
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isNotEmpty()) {
            requestPermissionLauncher.launch(needed.toTypedArray())
        }
    }
}

@Composable
fun MainAssistantApp(
    viewModel: AssistantViewModel = viewModel()
) {
    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentDestination = currentDestination,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        containerColor = DarkBg,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        when (currentDestination) {
            AppNavDestination.ASSISTANT -> AssistantHomeScreen(viewModel, Modifier.padding(innerPadding))
            AppNavDestination.ALARMS -> AlarmsScreen(viewModel, Modifier.padding(innerPadding))
            AppNavDestination.NOTES -> NotesScreen(viewModel, Modifier.padding(innerPadding))
            AppNavDestination.REMINDERS -> RemindersScreen(viewModel, Modifier.padding(innerPadding))
            AppNavDestination.CALLS -> CallManagerScreen(viewModel, Modifier.padding(innerPadding))
            AppNavDestination.HELP -> KnowledgeHelpScreen(viewModel, Modifier.padding(innerPadding))
        }
    }
}
