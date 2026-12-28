package com.likeclockwork.shared

import com.likeclockwork.shared.db.ActivityDb
import com.likeclockwork.shared.db.IntervalDb
import kotlin.math.absoluteValue

class TimerStateUi(
    intervalUi: IntervalUi,
    isPurple: Boolean,
) {

    companion object {

        suspend fun togglePomodoroStatic() {
            val lastIntervalDb: IntervalDb =
                IntervalDb.selectLastOneOrNull() ?: return
            TimerStateUi(
                intervalUi = IntervalUi(
                    intervalDb = lastIntervalDb,
                    activityDb = lastIntervalDb.selectActivityDb(),
                ),
                isPurple = false,
            ).togglePomodoro()
        }
    }

    val intervalDb: IntervalDb =
        intervalUi.intervalDb

    val activityDb: ActivityDb =
        intervalUi.activityDb

    val tfForTriggers: TextFeatures =
        ("${intervalDb.note ?: ""} ${activityDb.name}").textFeatures()

    val timerType: IntervalDb.TimerType

    val controlsColorEnum: ColorEnum?

    val note: String
    val noteColor: ColorEnum

    val timerText: String
    val timerColor: ColorEnum

    val infoUi = InfoUi(intervalDb)

    ///

    private val intervalNoteTf: TextFeatures? =
        intervalDb.note?.textFeatures()

    private val breakPaused: TextFeatures.Paused? =
        intervalNoteTf?.paused?.takeIf { activityDb.isOther }

    init {

        val now: Int = time()
        timerType = intervalDb.buildTimerType()
        val isTimerAndFinished: Boolean =
            ((timerType is IntervalDb.TimerType.Timer) && timerType.isFinished(now)) ||
                    (timerType is IntervalDb.TimerType.OverdueTimer)
        val isStopwatch: Boolean =
            timerType is IntervalDb.TimerType.Stopwatch

        timerText = secondsToString(
            when {
                isPurple -> now - intervalDb.time
                else -> when (timerType) {
                    is IntervalDb.TimerType.Timer -> timerType.calcRemainingSeconds(now)
                    is IntervalDb.TimerType.OverdueTimer -> timerType.calcOverdueSeconds(now)
                    is IntervalDb.TimerType.Stopwatch -> timerType.calcElapsedSeconds(now)
                }
            }
        )
        timerColor = when {
            isPurple -> ColorEnum.purple
            isStopwatch -> ColorEnum.white
            isTimerAndFinished -> ColorEnum.red
            breakPaused != null -> ColorEnum.green
            else -> ColorEnum.white
        }

        note = intervalDb.noteOrActivityName()
        noteColor = if (breakPaused != null) ColorEnum.green else timerColor

        controlsColorEnum = when {
            isPurple -> ColorEnum.purple
            isStopwatch -> ColorEnum.white
            isTimerAndFinished -> ColorEnum.red
            breakPaused != null -> ColorEnum.green
            else -> null
        }
    }

    fun togglePomodoro() {
        launchExIo {
            if (breakPaused != null) {
                val pausedInterval: IntervalDb =
                    IntervalDb.selectByIdOrNull(breakPaused.intervalId) ?: return@launchExIo
                pausedInterval.selectActivityDb().startTfTimer(breakPaused.originalTimerType)
            } else {
                val now: Int = time()
                val pausedTimerType: TextFeatures.TimerType = when (val timerType = timerType) {
                    is IntervalDb.TimerType.Timer -> {
                        val remainingSeconds = timerType.calcRemainingSeconds(now)
                        if (remainingSeconds >= 0)
                            TextFeatures.TimerType.Timer(seconds = remainingSeconds)
                        else
                            TextFeatures.TimerType.OverdueTimer(overdueSeconds = remainingSeconds.absoluteValue)
                    }
                    is IntervalDb.TimerType.OverdueTimer ->
                        TextFeatures.TimerType.OverdueTimer(
                            overdueSeconds = timerType.calcOverdueSeconds(now),
                        )
                    is IntervalDb.TimerType.Stopwatch ->
                        TextFeatures.TimerType.Stopwatch(
                            startSeconds = timerType.calcElapsedSeconds(now),
                        )
                }
                val breakNote: String = "Break".textFeatures().copy(
                    timerType = TextFeatures.TimerType.Timer(seconds = activityDb.pomodoro_timer),
                    paused = TextFeatures.Paused(
                        intervalId = intervalDb.id,
                        originalTimerType = pausedTimerType,
                    ),
                ).textWithFeatures()
                IntervalDb.insertWithValidation(
                    activityDb = ActivityDb.selectOtherCached(),
                    note = breakNote,
                )
            }
        }
    }

    ///

    class InfoUi(
        private val intervalDb: IntervalDb,
    ) {

        val timerType: IntervalDb.TimerType =
            intervalDb.buildTimerType()

        val untilPickerTitle = "Until Time"
        val untilDaytimeUi: DaytimeUi = run {
            val unixTime = UnixTime(
                when (timerType) {
                    is IntervalDb.TimerType.Timer -> timerType.finishTime
                    is IntervalDb.TimerType.OverdueTimer -> timerType.startTime
                    is IntervalDb.TimerType.Stopwatch -> timerType.startTime
                }
            )
            val daytime = unixTime.time - unixTime.localDayStartTime()
            DaytimeUi.byDaytime(daytime)
        }

        val timerText: String = when (timerType) {
            is IntervalDb.TimerType.Timer -> secondsToString(timerType.timer)
            is IntervalDb.TimerType.OverdueTimer ->
                secondsToString(timerType.calcOverdueSeconds(time()))
            is IntervalDb.TimerType.Stopwatch ->
                secondsToString(timerType.calcElapsedSeconds(time()))
        }

        fun setUntilDaytime(daytimeUi: DaytimeUi) {
            val unixTimeNow = UnixTime()
            val dayStartNow = unixTimeNow.localDayStartTime()
            val finishTimeTmp = dayStartNow + daytimeUi.seconds
            // Today / Tomorrow
            val finishTime: Int =
                if (finishTimeTmp > intervalDb.time) finishTimeTmp
                else finishTimeTmp + (3_600 * 24)
            val newTimer: Int = finishTime - intervalDb.time
            launchExIo {
                try {
                    intervalDb.updateTimer(newTimer)
                } catch (e: UiException) {
                    // todo
                    throw e
                }
            }
        }
    }
}

private fun secondsToString(seconds: Int): String {
    val hms = seconds.absoluteValue.toHms()
    val h: String = if (hms[0] > 0) "${hms[0]}:" else ""
    val m: String = hms[1].toString().padStart(2, '0') + ":"
    val s: String = hms[2].toString().padStart(2, '0')
    return "$h$m$s"
}
