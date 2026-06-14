package io.pika.app.kekdictionary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.pika.app.kekdictionary.ui.data.DictionaryRepository
import io.pika.app.kekdictionary.ui.data.RemoteDictionary
import io.pika.app.kekdictionary.ui.screens.BrowseScreen
import io.pika.app.kekdictionary.ui.screens.DictionaryScreen
import io.pika.app.kekdictionary.ui.screens.SettingsScreen
import io.pika.app.kekdictionary.ui.theme.KEKDictionaryTheme
import io.pika.app.kekdictionary.ui.theme.ThemeMode
import io.pika.app.kekdictionary.ui.theme.ThemePreferences

data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Dictionary", Icons.Filled.Translate, Icons.Outlined.Translate),
    BottomNavItem("Browse", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    BottomNavItem("Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DictionaryRepository.load(applicationContext)
        // Pull any cloud word-list update in the background; applied next launch.
        Thread { RemoteDictionary.refresh(applicationContext) }.start()
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            var themeMode by rememberSaveable { mutableStateOf(ThemePreferences.load(context)) }
            KEKDictionaryTheme(themeMode = themeMode) {
                MainScreen(
                    themeMode = themeMode,
                    onThemeChange = {
                        themeMode = it
                        ThemePreferences.save(context, it)
                    }
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Palette.Background,
        bottomBar = {
            NavigationBar(
                containerColor = Palette.Surface,
                tonalElevation = 0.dp
            ) {
                bottomNavItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == index) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Palette.Accent,
                            selectedTextColor = Palette.Accent,
                            unselectedIconColor = Palette.TextSecondary,
                            unselectedTextColor = Palette.TextSecondary,
                            indicatorColor = Palette.Accent.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> DictionaryScreen(modifier = Modifier.padding(innerPadding))
            1 -> BrowseScreen(modifier = Modifier.padding(innerPadding))
            2 -> SettingsScreen(
                themeMode = themeMode,
                onThemeChange = onThemeChange,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
