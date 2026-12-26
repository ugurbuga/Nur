package com.ugurbuga.nur

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.inspecto.InspectoOverlay
import com.ugurbuga.nur.ui.screens.ThemeOption
import com.ugurbuga.nur.ui.screens.calendar.CalendarRoute
import com.ugurbuga.nur.ui.screens.home.HomeRoute
import com.ugurbuga.nur.ui.screens.qibla.QiblaRoute
import com.ugurbuga.nur.ui.screens.quran.QuranRoute
import com.ugurbuga.nur.ui.screens.quran.SurahDetailScreen
import com.ugurbuga.nur.ui.screens.settings.SettingsRoute
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.viewmodel.HomeViewModel
import com.ugurbuga.nur.ui.viewmodel.QuranViewModel
import com.ugurbuga.nur.util.BackHandler
import com.ugurbuga.previo.runtime.PrevioConfig
import com.ugurbuga.previo.runtime.PrevioOverlay
import nur.shared.generated.resources.Res
import nur.shared.generated.resources.nav_calendar
import nur.shared.generated.resources.nav_qibla
import nur.shared.generated.resources.nav_quran
import nur.shared.generated.resources.nav_vakitler
import org.jetbrains.compose.resources.stringResource

sealed class Screen {
    data object Home : Screen()
    data object Quran : Screen()
    data object Calendar : Screen()
    data object Qibla : Screen()
    data object Settings : Screen()
    data class SurahDetail(val surahNumber: Int, val targetAyahNumber: Int = 1) : Screen()
}

@Composable
@Preview
fun App() {
    remember {
        try {
            com.ugurbuga.previo.runtime.GeneratedPreviewRegistry_com_ugurbuga_nur_ui_screens.touch()
        } catch (_: Exception) {}
    }

    var selectedTheme by remember { mutableStateOf(ThemeOption.SYSTEM) }
    val systemInDark = isSystemInDarkTheme()
    val isDarkTheme = when (selectedTheme) {
        ThemeOption.SYSTEM -> systemInDark
        ThemeOption.LIGHT -> false
        ThemeOption.DARK -> true
    }

    val homeViewModel: HomeViewModel = viewModel { HomeViewModel() }
    val backStack = remember { mutableStateListOf<Screen>(Screen.Home) }
    val currentScreen = backStack.lastOrNull() ?: Screen.Home

    NurTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 1500.dp)
                        .fillMaxWidth()
                ) {
                    Scaffold(
                        bottomBar = {
                            if (currentScreen !is Screen.Settings && currentScreen !is Screen.SurahDetail) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                    tonalElevation = 8.dp
                                ) {
                                    NavigationBar(
                                        containerColor = Color.Transparent
                                    ) {
                                        NavigationBarItem(
                                            icon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                                            label = { Text(stringResource(Res.string.nav_vakitler)) },
                                            selected = currentScreen is Screen.Home,
                                            onClick = {
                                                if (currentScreen !is Screen.Home) {
                                                    backStack.clear()
                                                    backStack.add(Screen.Home)
                                                }
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                indicatorColor = Color.Transparent
                                            )
                                        )
                                        NavigationBarItem(
                                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                                            label = { Text(stringResource(Res.string.nav_quran)) },
                                            selected = currentScreen is Screen.Quran,
                                            onClick = {
                                                if (currentScreen !is Screen.Quran) {
                                                    backStack.clear()
                                                    backStack.add(Screen.Quran)
                                                }
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                indicatorColor = Color.Transparent
                                            )
                                        )
                                        NavigationBarItem(
                                            icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                                            label = { Text(stringResource(Res.string.nav_qibla)) },
                                            selected = currentScreen is Screen.Qibla,
                                            onClick = {
                                                if (currentScreen !is Screen.Qibla) {
                                                    backStack.clear()
                                                    backStack.add(Screen.Qibla)
                                                }
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                indicatorColor = Color.Transparent
                                            )
                                        )
                                        NavigationBarItem(
                                            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                                            label = { Text(stringResource(Res.string.nav_calendar)) },
                                            selected = currentScreen is Screen.Calendar,
                                            onClick = {
                                                if (currentScreen !is Screen.Calendar) {
                                                    backStack.clear()
                                                    backStack.add(Screen.Calendar)
                                                }
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                indicatorColor = Color.Transparent
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            BackHandler(enabled = backStack.size > 1) {
                                if (backStack.size > 1) {
                                    backStack.removeAt(backStack.size - 1)
                                }
                            }

                            when (val screen = currentScreen) {
                                is Screen.Home -> {
                                    HomeRoute(
                                        onOpenSettings = { backStack.add(Screen.Settings) },
                                        onNavigateToVerse = { surahNum, ayahNum ->
                                            backStack.add(Screen.SurahDetail(surahNum, ayahNum))
                                        }
                                    )
                                }
                                is Screen.Quran -> {
                                    QuranRoute(
                                        onSurahClick = { surahNumber ->
                                            backStack.add(Screen.SurahDetail(surahNumber, 1))
                                        }
                                    )
                                }
                                is Screen.Calendar -> {
                                    CalendarRoute()
                                }
                                is Screen.Qibla -> {
                                    QiblaRoute()
                                }
                                is Screen.Settings -> {
                                    val homeUiState by homeViewModel.uiState.collectAsState()
                                    SettingsRoute(
                                        locationName = homeUiState.locationName,
                                        selectedTheme = selectedTheme,
                                        onThemeSelect = { selectedTheme = it },
                                        onLocationSelected = { districtId, name -> homeViewModel.selectLocation(districtId, name) },
                                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) }
                                    )
                                }
                                is Screen.SurahDetail -> {
                                    val quranViewModel: QuranViewModel = viewModel { QuranViewModel() }
                                    val uiState by quranViewModel.uiState.collectAsState()
                                    LaunchedEffect(screen.surahNumber, screen.targetAyahNumber) {
                                        quranViewModel.openSurahDetail(screen.surahNumber, screen.targetAyahNumber)
                                    }
                                    val detail = uiState.selectedSurahDetail
                                    SurahDetailScreen(
                                        detail = detail,
                                        targetAyahNumber = screen.targetAyahNumber,
                                        isLoadingNextPrev = uiState.isDetailLoading,
                                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
                                        onSurahSelected = { nextNum ->
                                            quranViewModel.openSurahDetail(nextNum, 1)
                                            if (backStack.isNotEmpty() && backStack.last() is Screen.SurahDetail) {
                                                backStack[backStack.size - 1] = Screen.SurahDetail(nextNum, 1)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            InspectoOverlay {}
            PrevioOverlay(
                config = PrevioConfig(
                    title = "Nûr Component Catalog",
                    typography = MaterialTheme.typography,
                    colorScheme = MaterialTheme.colorScheme,
                    isDarkTheme = isDarkTheme
                )
            ) {}
        }
    }
}
