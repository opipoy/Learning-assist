package com.opipoy.learningassist

import SettingsScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.opipoy.learningassist.ui.comps.LessonData
import com.opipoy.learningassist.ui.comps.LessonsContainer
import com.opipoy.learningassist.ui.comps.NavBar
import com.opipoy.learningassist.ui.screens.ChatInterface
import com.opipoy.learningassist.ui.screens.Events
import com.opipoy.learningassist.ui.screens.HomeScreen
import com.opipoy.learningassist.ui.theme.DarkColorScheme
import com.opipoy.learningassist.ui.theme.LearningAssistTheme
import java.time.LocalDateTime

enum class Destination (
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String
) {
    HOME("home", "Home", Icons.Default.Home, "Home Screen"),
    NOTIFICATIONS("events", "Events", Icons.Default.CalendarMonth, "Scheduled events"),
    CHAT("chat", "Chat", Icons.AutoMirrored.Filled.Send, "Chat Interface"),
    SETTINGS("settings", "Settings", Icons.Default.Settings, "Settings Menu"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val navController = rememberNavController()
    val startDestination = Destination.HOME
    var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }
    LearningAssistTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(Destination.values()[selectedDestination].contentDescription) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DarkColorScheme.primaryContainer,
                        titleContentColor = DarkColorScheme.primary
                    )
                )
            },
            bottomBar = {
                NavBar(navController, selectedDestination, { selectedDestination = it })
            }
        )
        {
            AppNavHost(it, navController, startDestination)
        }
    }
}
@Composable
fun AppNavHost(
    padding: PaddingValues,
    navController: NavHostController,
    startDestination: Destination,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = startDestination.route, modifier = modifier){
        Destination.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    Destination.HOME -> HomeScreen(padding)
                    Destination.CHAT -> ChatInterface(padding)
                    Destination.NOTIFICATIONS -> Events(padding)
                    Destination.SETTINGS -> SettingsScreen(Modifier.padding(padding))
                }
            }
        }
    }
}
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { // This defines the root of your Compose UI
            App()
        }
    }
}


@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun MainActivityPreview() {
    App()
}


