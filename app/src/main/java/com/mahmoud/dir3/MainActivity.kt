package com.mahmoud.dir3

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mahmoud.dir3.ui.Dir3Theme
import com.mahmoud.dir3.ui.screens.AppsScreen
import com.mahmoud.dir3.ui.screens.DeviceScreen
import com.mahmoud.dir3.ui.screens.HistoryScreen
import com.mahmoud.dir3.ui.screens.HomeScreen
import com.mahmoud.dir3.ui.screens.LearnScreen
import com.mahmoud.dir3.ui.screens.OnboardingScreen
import com.mahmoud.dir3.ui.screens.PasswordScreen
import com.mahmoud.dir3.ui.screens.ScanScreen

object Routes {
    const val HOME = "home"
    const val SCAN = "scan"
    const val APPS = "apps"
    const val LEARN = "learn"
    const val PASSWORD = "password"
    const val DEVICE = "device"
    const val HISTORY = "history"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "الرئيسية", Icons.Filled.Home),
    Tab(Routes.SCAN, "فحص", Icons.Filled.Search),
    Tab(Routes.APPS, "التطبيقات", Icons.Filled.Apps),
    Tab(Routes.LEARN, "اتعلم", Icons.Filled.School),
)

private val titles = mapOf(
    Routes.HOME to "درع",
    Routes.SCAN to "افحص رسالة أو رابط",
    Routes.APPS to "فحص التطبيقات",
    Routes.LEARN to "اعرف أساليب النصب",
    Routes.PASSWORD to "قوة الباسورد",
    Routes.DEVICE to "أمان الموبايل",
    Routes.HISTORY to "سجل الفحوصات",
)

class MainActivity : ComponentActivity() {

    private val app get() = application as Dir3App

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        setContent {
            Dir3Theme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var onboarded by remember { mutableStateOf(app.history.onboarded) }
                    if (!onboarded) {
                        OnboardingScreen { app.history.onboarded = true; onboarded = true }
                    } else {
                        Dir3Root(app)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val text = when (intent.action) {
            Intent.ACTION_SEND -> listOfNotNull(
                intent.getStringExtra(Intent.EXTRA_SUBJECT),
                intent.getStringExtra(Intent.EXTRA_TEXT),
            ).joinToString("\n")
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            else -> null
        }
        if (!text.isNullOrBlank()) app.pendingScan.value = text
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Dir3Root(app: Dir3App) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: Routes.HOME
    val pending by app.pendingScan.collectAsState()
    val isTab = tabs.any { it.route == route }

    // لو جه نص من تطبيق تاني نفتح شاشة الفحص
    LaunchedEffect(pending) {
        if (pending != null && route != Routes.SCAN) nav.goTab(Routes.SCAN)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(titles[route] ?: "درع", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    if (!isTab) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = { nav.goTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
            composable(Routes.HOME) { HomeScreen(app, onNavigate = { nav.navigate(it) }, onTab = { nav.goTab(it) }) }
            composable(Routes.SCAN) { ScanScreen(app) }
            composable(Routes.APPS) { AppsScreen() }
            composable(Routes.LEARN) { LearnScreen() }
            composable(Routes.PASSWORD) { PasswordScreen() }
            composable(Routes.DEVICE) { DeviceScreen(onApps = { nav.goTab(Routes.APPS) }) }
            composable(Routes.HISTORY) {
                HistoryScreen(app, onRescan = { text ->
                    app.pendingScan.value = text
                    nav.goTab(Routes.SCAN)
                })
            }
        }
    }
}

private fun NavHostController.goTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
