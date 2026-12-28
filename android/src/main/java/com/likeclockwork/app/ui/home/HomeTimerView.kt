package com.likeclockwork.app.ui.home

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likeclockwork.app.MainActivity
import com.likeclockwork.app.R
import com.likeclockwork.app.ui.HStack
import com.likeclockwork.app.ui.H_PADDING
import com.likeclockwork.app.ui.VStack
import com.likeclockwork.app.ui.ZStack
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.squircleShape
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.footer.BottomRightActionRow
import com.likeclockwork.app.ui.header.sheet.HeaderSheet
import com.likeclockwork.app.ui.header.sheet.HeaderSheetButton
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.timerFont
import com.likeclockwork.app.toColor
import com.likeclockwork.app.ui.daytime_picker.DaytimePickerSheet
import com.likeclockwork.app.ui.history.form.HistoryFormFs
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.timer.TimerSheet
import com.likeclockwork.shared.vm.home.HomeVm
import com.likeclockwork.shared.DaytimeUi
import com.likeclockwork.shared.UnixTime
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.db.TaskDb
import com.likeclockwork.shared.time
import com.likeclockwork.shared.textFeatures

@Composable
fun HomeTimerView(
    vm: HomeVm,
    state: HomeVm.State,
) {

    val navigationFs = LocalNavigationFs.current
    val mainActivity = LocalActivity.current as MainActivity
    val statusBarHeight: Dp =
        mainActivity.statusBarHeightFlow.collectAsState().value

    val noteColor = animateColorAsState(state.timerStateUi.noteColor.toColor()).value
    val timerColor = animateColorAsState(state.timerStateUi.timerColor.toColor()).value
    val timerControlsColor = animateColorAsState(
        state.timerStateUi.controlsColorEnum?.toColor() ?: c.mainTabsMenuSecondary
    ).value

    VStack(
        modifier = Modifier
            .padding(top = statusBarHeight),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        ZStack(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {

            HStack(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {

                val timerText = state.timerStateUi.timerText
                val timerFontSize: TextUnit = run {
                    val len = timerText.count()
                    when {
                        len <= 5 -> 40.sp
                        len <= 7 -> 35.sp
                        else -> 28.sp
                    }
                }

                TimerAdjustButton(
                    modifier = Modifier.size(40.dp),
                    iconResId = R.drawable.sf_minus_medium_semibold,
                    description = "Subtract five minutes",
                    color = timerControlsColor,
                ) {
                    updateIntervalTimer(
                        state,
                        (currentPlannedDurationSeconds(state) - 5 * 60).coerceAtLeast(60),
                    )
                }

                VStack(
                    modifier = Modifier
                        .clip(squircleShape)
                        .clickable {
                            state.timerStateUi.togglePomodoro()
                        },
                ) {

                    TimerDataTimerText(
                        text = timerText,
                        fontSize = timerFontSize,
                        color = timerColor,
                    )
                }

                TimerAdjustButton(
                    modifier = Modifier.size(40.dp),
                    iconResId = R.drawable.sf_plus_medium_bold,
                    description = "Add five minutes",
                    color = timerControlsColor,
                ) {
                    updateIntervalTimer(state, currentPlannedDurationSeconds(state) + 5 * 60)
                }
            }
        }

        HStack(
            modifier = Modifier
                .fillMaxWidth()
                .clip(squircleShape)
                .clickable {
                    navigationFs.push {
                        HistoryFormFs(
                            initIntervalDb = state.intervalDb,
                            withNoteAutoFocus = true,
                        )
                    }
                }
                .padding(horizontal = H_PADDING, vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.timerStateUi.note,
                modifier = Modifier.padding(end = 6.dp),
                color = noteColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                painter = painterResource(R.drawable.sf_pencil_medium_thin),
                contentDescription = "Edit entry",
                tint = timerControlsColor,
                modifier = Modifier.alpha(.8f).size(16.dp),
            )
        }

        val attachedTaskId: String? = state.intervalDb.task_id
        var attachedTaskTitle by remember(attachedTaskId) { mutableStateOf<String?>(null) }
        LaunchedEffect(attachedTaskId) {
            attachedTaskTitle = attachedTaskId?.let { TaskDb.selectByIdOrNull(it)?.title }
        }
        val taskTitle = attachedTaskTitle
        if (taskTitle != null) {
            Text(
                text = taskTitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = H_PADDING, vertical = 2.dp),
                color = timerColor,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        AnimatedVisibility(
            state.isPurple,
            enter = purpleAnimEnter,
            exit = purpleAnimExit,
        ) {

            val infoUi = state.timerStateUi.infoUi

            HStack(
                modifier = Modifier
                    .offset(y = (2).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {

                val intervalDb = state.intervalDb
                val startDaytimeUi = DaytimeUi.byDaytime(
                    intervalDb.time - UnixTime(intervalDb.time).localDayStartTime(),
                )

                TimerInfoButton(
                    text = UnixTime(intervalDb.time).getStringByComponents(UnixTime.StringComponent.hhmm24),
                    iconResId = R.drawable.ph_clock_thin,
                    color = timerControlsColor,
                    onClick = {
                        navigationFs.push {
                            DaytimePickerSheet(
                                title = "Start Time",
                                doneText = "Set",
                                daytimeUi = startDaytimeUi,
                                withRemove = false,
                                onDone = { daytimeUi ->
                                    val dayStart = UnixTime(intervalDb.time).localDayStartTime()
                                    var newTime = dayStart + daytimeUi.seconds
                                    if (newTime > time()) newTime -= 86_400
                                    launchExIo {
                                        intervalDb.updateEx(
                                            newTime = newTime,
                                            newActivityDb = state.activityDb,
                                            newNote = intervalDb.note,
                                        )
                                    }
                                },
                                onRemove = {},
                            )
                        }
                    },
                )

                TimerInfoButton(
                    text = infoUi.timerText,
                    iconResId = R.drawable.ph_hourglass_thin,
                    color = timerColor,
                    onClick = {
                        navigationFs.push {
                            TimerSheet(
                                title = state.timerStateUi.note,
                                doneTitle = "Start",
                                initSeconds = currentPlannedDurationSeconds(state),
                                hints = state.activityDb.buildTimerHints(),
                                onDone = { newTimerSeconds ->
                                    updateIntervalTimer(state, newTimerSeconds)
                                },
                            )
                        }
                    },
                )

                TimerInfoButton(
                    text = when (infoUi.timerType) {
                        is com.likeclockwork.shared.db.IntervalDb.TimerType.Timer -> infoUi.untilDaytimeUi.text
                        is com.likeclockwork.shared.db.IntervalDb.TimerType.OverdueTimer,
                        is com.likeclockwork.shared.db.IntervalDb.TimerType.Stopwatch -> "–"
                    },
                    iconResId = R.drawable.ph_alarm_thin,
                    color = timerColor,
                    onClick = {
                        navigationFs.push {
                            DaytimePickerSheet(
                                title = infoUi.untilPickerTitle,
                                doneText = "Start",
                                daytimeUi = infoUi.untilDaytimeUi,
                                withRemove = false,
                                onDone = { daytimePickerUi ->
                                    infoUi.setUntilDaytime(daytimePickerUi)
                                    vm.toggleIsPurple()
                                },
                                onRemove = {},
                            )
                        }
                    },
                )
            }
        }
    }
}

private fun currentPlannedDurationSeconds(state: HomeVm.State): Int =
    (state.timerStateUi.infoUi.timerType as? com.likeclockwork.shared.db.IntervalDb.TimerType.Timer)
        ?.timer
        ?: (45 * 60)

private fun updateIntervalTimer(state: HomeVm.State, seconds: Int) {
    launchExIo {
        state.intervalDb.updateTimer(seconds)
    }
}

@Composable
private fun TimerAdjustButton(
    modifier: Modifier,
    iconResId: Int,
    description: String,
    color: Color,
    onClick: () -> Unit,
) {
    ZStack(
        modifier = modifier
            .clip(squircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = description,
            tint = color,
            modifier = Modifier.size(16.dp),
        )
    }
}

///

private val purpleAnimEnter =
    fadeIn() + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessHigh))

private val purpleAnimExit =
    fadeOut() + shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessHigh))

///

@Composable
private fun TimerInfoButton(
    text: String,
    iconResId: Int,
    color: Color,
    onClick: () -> Unit,
) {
    HStack(
        modifier = Modifier
            .clip(squircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            color = color,
            fontSize = 19.sp,
            fontWeight = FontWeight.Thin,
        )
    }
}

@Composable
private fun TimerDataTimerText(
    text: String,
    fontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier
            .padding(vertical = 4.dp),
        fontSize = fontSize,
        fontFamily = timerFont,
        color = color,
    )
}
