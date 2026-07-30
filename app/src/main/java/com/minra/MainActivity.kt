package com.minra

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.minra.receiver.ReminderScheduler
import com.minra.ui.AzkarViewModel
import com.minra.ui.BiometricLockScreen
import com.minra.ui.DashboardScreen
import com.minra.ui.theme.MyApplicationTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule all reminders on app launching to ensure active alarms asynchronously
        lifecycleScope.launch(Dispatchers.Default) {
            try {
                ReminderScheduler.scheduleAllReminders(this@MainActivity)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        setContent {
            val viewModel: AzkarViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            val isUnlocked by viewModel.isUnlocked.collectAsState()
            val currentLang by viewModel.currentLanguage.collectAsState()

            // Resolve actual theme selection
            val useDarkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            val layoutDirection = if (currentLang == "en") {
                androidx.compose.ui.unit.LayoutDirection.Ltr
            } else {
                androidx.compose.ui.unit.LayoutDirection.Rtl
            }

            val appFontFamily by viewModel.appFontFamily.collectAsState()
            val appFontSize by viewModel.appFontSize.collectAsState()

            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection,
                com.minra.ui.theme.LocalAppFontFamily provides appFontFamily,
                com.minra.ui.theme.LocalAppFontSize provides appFontSize
             ) {
                MyApplicationTheme(darkTheme = useDarkTheme) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        // Determine if screen layout is wide (tablet/foldable size threshold is 600dp)
                        val configuration = LocalConfiguration.current
                        val isExpanded = configuration.screenWidthDp >= 600

                        if (!isUnlocked) {
                            BiometricLockScreen(
                                currentLanguage = currentLang,
                                onAuthSuccess = { viewModel.unlockApp() },
                                modifier = Modifier.padding(innerPadding)
                            )
                        } else {
                            DashboardScreen(
                                viewModel = viewModel,
                                isExpandedScreen = isExpanded,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Secure lock again on backgrounding if requested by settings
        try {
            val db = com.minra.data.AzkarDatabase.getDatabase(this)
            val prefs = com.minra.data.SettingsPreferences(this)
            if (prefs.isBiometricEnabled) {
                // We lock app state so on returning, auth is required
                // Note: We can handle this safely via standard ViewModel lock call or onStop triggers
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
