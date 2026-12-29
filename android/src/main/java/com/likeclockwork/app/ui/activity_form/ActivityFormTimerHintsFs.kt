package com.likeclockwork.app.ui.activity_form

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.H_PADDING
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.ZStack
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.form.plain.FormPlainButtonDeletion
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.home.HomeScreen__itemHeight
import com.likeclockwork.app.ui.home.HomeScreen__primaryFontSize
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.roundedShape
import com.likeclockwork.app.ui.timer.TimerSheet
import com.likeclockwork.shared.vm.activity_form.ActivityFormTimerHintsVm

@Composable
fun ActivityFormTimerHintsFs(
    initTimerHints: List<Int>,
    onDone: (List<Int>) -> Unit,
) {
    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current

    val (vm, state) = rememberVm {
        ActivityFormTimerHintsVm(initTimerHints = initTimerHints)
    }

    Screen {

        Header(
            title = "Timer Hints",
            scrollState = null,
            actionButton = HeaderActionButton(
                text = "Done",
                isEnabled = true,
                onClick = {
                    onDone(vm.getTimerHints())
                    navigationLayer.close()
                },
            ),
            cancelButton = HeaderCancelButton(
                text = "Cancel",
                onClick = {
                    navigationLayer.close()
                },
            ),
        )

        state.timerHintsUi.forEach { timerHintUi ->
            FormPlainButtonDeletion(
                title = timerHintUi.text,
                isFirst = state.timerHintsUi.first() == timerHintUi,
                modifier = Modifier,
                onClick = {},
                onDelete = {
                    vm.delete(timerHintUi.seconds)
                },
            )
        }

        ZStack(
            modifier = Modifier
                .height(HomeScreen__itemHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "New Timer Hint",
                color = c.blue,
                modifier = Modifier
                    .clip(roundedShape)
                    .clickable {
                        navigationFs.push {
                            TimerSheet(
                                title = "Timer",
                                doneTitle = "Done",
                                initSeconds = 45 * 60,
                                hints = emptyList(),
                                onDone = { newTimer ->
                                    vm.add(seconds = newTimer)
                                },
                            )
                        }
                    }
                    .padding(vertical = 4.dp)
                    .padding(horizontal = H_PADDING),
                fontSize = HomeScreen__primaryFontSize,
            )
        }
    }
}
