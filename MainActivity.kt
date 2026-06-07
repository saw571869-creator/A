package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.VoltBottomBar
import com.example.ui.components.VoltDrawerContent
import com.example.ui.components.VoltTopBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.VoltScreen
import com.example.viewmodel.VoltViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        val sharedPrefs = getSharedPreferences("volt_prefs", MODE_PRIVATE)
        val permOverlayEnabled = sharedPrefs.getBoolean("perm_overlay", false)
        if (permOverlayEnabled) {
            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M || android.provider.Settings.canDrawOverlays(this)) {
                try {
                    startService(Intent(this, com.example.service.VoltFloatingBubbleService::class.java))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enables edge-to-edge content drawing beautifully
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize VM
                val viewModel: VoltViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                
                // Read widget command extra and route content
                LaunchedEffect(intent) {
                    val targetScreen = intent.getStringExtra("screen")
                    if (targetScreen != null) {
                        try {
                            val screenEnum = VoltScreen.valueOf(targetScreen.uppercase())
                            viewModel.navigateTo(screenEnum)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                
                // Drawer state
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                // High fidelity 100% Orange background behind everything
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE65100)) // 100% Pure Rich Orange Background
                ) {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            VoltDrawerContent(
                                viewModel = viewModel,
                                onCloseDrawer = {
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
                    ) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = Color.Transparent, // Allows the solid Orange background to shine through!
                            topBar = {
                                VoltTopBar(
                                    viewModel = viewModel,
                                    onMenuClick = {
                                        scope.launch { drawerState.open() }
                                    }
                                )
                            },
                            bottomBar = {
                                VoltBottomBar(viewModel = viewModel)
                            }
                        ) { innerPadding ->
                            // Screen route chooser with subtle transitions
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .padding(horizontal = 8.dp)
                            ) {
                                when (currentScreen) {
                                    VoltScreen.HOME -> HomeScreen(viewModel = viewModel)
                                    VoltScreen.HISTORY -> HistoryScreen(viewModel = viewModel)
                                    VoltScreen.GENERATE -> GenerateScreen(viewModel = viewModel)
                                    VoltScreen.SETTINGS -> SettingsScreen(viewModel = viewModel)
                                    VoltScreen.CAMERA -> CameraScreen(viewModel = viewModel)
                                    VoltScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
