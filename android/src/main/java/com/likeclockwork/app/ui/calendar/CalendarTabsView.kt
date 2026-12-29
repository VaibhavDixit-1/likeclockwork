package com.likeclockwork.app.ui.calendar

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.MainActivity
import com.likeclockwork.app.ui.calendar.list.CalendarListView
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons

@Composable
fun CalendarTabsView() {
    var showAgenda by remember { mutableStateOf(false) }
    val activity = LocalActivity.current as MainActivity
    val statusBarHeight: Dp = activity.statusBarHeightFlow.collectAsState().value

    CalendarTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(top = statusBarHeight)
                .navigationBarsPadding(),
        ) {
            if (showAgenda) {
                CalendarListView(modifier = Modifier.weight(1f))
            } else {
                CalendarView(modifier = Modifier.weight(1f))
            }

            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 0.dp,
            ) {
                NavigationBarItem(
                    selected = !showAgenda,
                    onClick = { showAgenda = false },
                    icon = {
                        AppIcon(
                            icon = AppIcons.calendar,
                            contentDescription = null,
                            size = 22.dp,
                        )
                    },
                    label = {
                        Text(
                            text = "Calendar",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = showAgenda,
                    onClick = { showAgenda = true },
                    icon = {
                        AppIcon(
                            icon = AppIcons.agenda,
                            contentDescription = null,
                            size = 22.dp,
                        )
                    },
                    label = {
                        Text(
                            text = "Agenda",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}
