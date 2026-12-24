package me.timeto.app.ui.home

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.filterNotNull
import me.timeto.app.ui.Padding
import me.timeto.app.ui.Screen
import me.timeto.app.ui.VStack
import me.timeto.app.ui.c
import me.timeto.app.ui.calendar.CalendarTabsView
import me.timeto.app.ui.checklists.ChecklistView
import me.timeto.app.ui.home.buttons.HomeButtonsView
import me.timeto.app.ui.navigation.LocalNavigationFs
import me.timeto.app.ui.rememberVm
import me.timeto.app.widget.MyWidgetOpenApp
import me.timeto.shared.vm.home.HomeVm

val HomeScreen__primaryFontSize = 16.sp

val HomeScreen__hPadding = 8.dp
val HomeScreen__itemHeight = 36.dp
val HomeScreen__itemCircleHPadding = 6.dp
val HomeScreen__itemCircleHeight = 24.dp
val HomeScreen__itemCircleFontSize = 13.sp
val HomeScreen__itemCircleFontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
val HomeScreen__itemCircleMarginTrailing = 8.dp
val HomeScreen__barTextLineHeight = 18.sp

@Composable
fun HomeScreen() {

    val navigationFs = LocalNavigationFs.current

    val (vm, state) = rememberVm {
        HomeVm()
    }

    VStack(
        modifier = Modifier
            .fillMaxSize()
            .background(c.black),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        HomeTimerView(
            vm = vm,
            state = state,
        )

        HomeExtraTriggersView(
            extraTriggers = state.extraTriggers,
            modifier = Modifier.padding(top = 8.dp),
            contentPadding = PaddingValues(horizontal = 50.dp),
        )

        val checklistHintUi = state.checklistHintUi
        if (checklistHintUi != null) {
            HomeChecklistHintView(hintUi = checklistHintUi)
        }

        val checklistDb = state.checklistDb
        if (checklistDb != null) {
            ChecklistView(
                checklistDb = checklistDb,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp),
                scrollState = rememberLazyListState(),
                maxLines = 1,
                fullHeight = false,
                withAddButton = false,
                topPadding = 0.dp,
                bottomPadding = 0.dp,
                withNavigationPadding = false,
            )
        }

        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.weight(1f),
        )

        val notificationsPermissionUi = state.notificationsPermissionUi
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            notificationsPermissionUi != null
        ) {
            HomeNotificationsView(notificationsPermissionUi)
        }

        HomeButtonsView()

        Padding(vertical = 8.dp)

        LaunchedEffect(Unit) {
            MyWidgetOpenApp.flow.filterNotNull().collect { appAction ->
                when (appAction) {
                    is MyWidgetOpenApp.AppAction.OpenCalendar -> {
                        navigationFs.push {
                            Screen {
                                CalendarTabsView()
                            }
                        }
                    }
                    else -> {}
                }
                MyWidgetOpenApp.emitFlow(null)
            }
        }
    }
}
