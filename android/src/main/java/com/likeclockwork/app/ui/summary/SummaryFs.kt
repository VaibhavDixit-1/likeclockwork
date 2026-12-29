package com.likeclockwork.app.ui.summary

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.likeclockwork.app.*
import com.likeclockwork.app.toColor
import com.likeclockwork.app.ui.Divider
import com.likeclockwork.app.ui.HStack
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.VStack
import com.likeclockwork.app.ui.ZStack
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.roundedShape
import com.likeclockwork.shared.vm.summary.SummaryVm

private val barsHeaderHeight = 35.dp
private val hPadding = 8.dp

@Composable
fun SummaryFs(
    vm: SummaryVm,
    state: SummaryVm.State,
) {

    val mainActivity = LocalActivity.current as MainActivity
    val statusBarHeight: Dp =
        mainActivity.statusBarHeightFlow.collectAsState().value

    Screen {

        ZStack(
            modifier = Modifier
                .padding(top = statusBarHeight)
                .fillMaxWidth()
                .weight(1f),
        ) {

            HStack(
                modifier = Modifier
                    .fillMaxSize(),
            ) {

                //
                // Left Part

                ZStack(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp, bottom = 108.dp),
                ) {

                    //
                    // Bars Time Sheet

                    VStack(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = barsHeaderHeight),
                    ) {
                        state.barsTimeRows.forEach { barString ->
                            VStack(
                                modifier = Modifier
                                    .padding(start = hPadding, end = 4.dp)
                                    .weight(1f),
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Text(
                                    text = barString,
                                    color = c.secondaryText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Light,
                                )
                                Divider()
                            }
                        }
                    }

                    //
                    // Bars

                    HStack {

                        val scrollState = rememberLazyListState()

                        LazyRow(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 28.dp),
                            state = scrollState,
                            reverseLayout = true,
                        ) {

                            state.daysBarsUi.forEach { dayBarsUi ->

                                item {

                                    VStack(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(16.dp),
                                    ) {

                                        ZStack(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(barsHeaderHeight),
                                        ) {

                                            Text(
                                                text = dayBarsUi.dayString,
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter),
                                                color = c.secondaryText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Light,
                                                overflow = TextOverflow.Clip,
                                                maxLines = 1,
                                            )
                                        }

                                        VStack(
                                            modifier = Modifier
                                                .padding(start = 4.dp, end = 4.dp)
                                                .clip(roundedShape),
                                        ) {
                                            dayBarsUi.barsUi.filter { it.ratio > 0 }.forEach { barUi ->
                                                ZStack(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .weight(barUi.ratio)
                                                        .background(barUi.activityDb?.colorRgba?.toColor() ?: c.gray5),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                //
                // Right Part

                val activitiesScrollState = rememberScrollState()

                VStack(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = hPadding)
                        .verticalScroll(state = activitiesScrollState),
                ) {

                    state.activitiesUi.forEach { activityUi ->
                        ActivityView(activityUi)
                    }

                    ZStack(modifier = Modifier.height(108.dp))
                }
            }

//            if (isChartVisible.value)
//                SummaryChartView(state.goalsUi)
        }
    }
}

@Composable
private fun ActivitySecondaryText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        color = c.secondaryText,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Light,
        maxLines = 1,
    )
}

@Composable
private fun ActivityView(
    activityUi: SummaryVm.ActivityUi,
) {
    val activityColor = activityUi.activityDb.colorRgba.toColor()

    VStack(
        modifier = Modifier
            .padding(top = 16.dp),
    ) {

        HStack {

            ActivitySecondaryText(activityUi.perDayString, Modifier.weight(1f))

            ActivitySecondaryText(activityUi.totalTimeString)
        }

        HStack(
            modifier = Modifier
                .padding(top = 4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {

            Text(
                text = activityUi.title,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp),
                color = c.text,
                fontSize = 14.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )

            ActivitySecondaryText(activityUi.percentageString)
        }

        HStack(
            modifier = Modifier
                .padding(top = 6.dp)
        ) {

            ZStack(
                modifier = Modifier
                    .weight(1f)
                    .clip(roundedShape)
                    .background(c.gray5),
            ) {

                ZStack(
                    modifier = Modifier
                        .fillMaxWidth(activityUi.ratio)
                        .height(8.dp)
                        .background(activityColor)
                        .clip(roundedShape),
                )
            }

            ZStack(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(8.dp)
                    .clip(roundedShape)
                    .background(activityColor)
            )
        }
    }

    if (activityUi.children.isNotEmpty()) {
        HStack(
            modifier = Modifier
                .height(IntrinsicSize.Min), // To use fillMaxHeight() inside
        ) {

            VStack(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .padding(top = 18.dp)
                    .clip(roundedShape)
                    .background(activityColor),
            ) {}

            VStack(
                modifier = Modifier
                    .padding(start = 12.dp),
            ) {
                activityUi.children.forEach { childrenActivityUi ->
                    ActivityView(childrenActivityUi)
                }
            }
        }
    }
}
