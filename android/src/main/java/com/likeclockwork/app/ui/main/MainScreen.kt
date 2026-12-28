package com.likeclockwork.app.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.likeclockwork.app.ui.VStack
import com.likeclockwork.app.ui.ZStack
import com.likeclockwork.app.ui.activity.ActivityScreen
import com.likeclockwork.app.ui.home.HomeScreen
import com.likeclockwork.app.ui.navigation.NavigationScreen
import com.likeclockwork.app.ui.settings.SettingsScreen

@Composable
fun MainScreen() {

    val tab = remember {
        mutableStateOf(MainTabEnum.home)
    }

    VStack {

        ZStack(
            modifier = Modifier
                .weight(1f),
        ) {
            when (tab.value) {
                MainTabEnum.home -> {
                    NavigationScreen {
                        HomeScreen()
                    }
                }
                MainTabEnum.activities -> {
                    NavigationScreen {
                        ActivityScreen(
                            onClose = {
                                tab.value = MainTabEnum.home
                            },
                        )
                    }
                }
                MainTabEnum.settings -> {
                    NavigationScreen {
                        SettingsScreen(
                            onClose = {
                                tab.value = MainTabEnum.home
                            },
                        )
                    }
                }
            }
        }

        MainTabsView(
            tab = tab.value,
            onTabChanged = { newTab ->
                tab.value = newTab
            },
        )
    }
}
