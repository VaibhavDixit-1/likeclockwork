package com.likeclockwork.shared.vm.home

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.likeclockwork.shared.*
import com.likeclockwork.shared.db.*
import com.likeclockwork.shared.vm.Vm
import kotlin.time.Duration.Companion.milliseconds

class HomeVm : Vm<HomeVm.State>() {

    companion object {

        private val showStartScreenFlow = MutableSharedFlow<Boolean>()

        fun showStartScreen(toggleIsPurple: Boolean = false) {
            launchExIo {
                showStartScreenFlow.emit(toggleIsPurple)
            }
        }
    }

    data class State(
        val intervalUi: IntervalUi,
        val isPurple: Boolean,
        val notificationsPermissionUi: NotificationsPermissionUi?,
        val idToUpdate: Long,
    ) {

        val intervalDb: IntervalDb =
            intervalUi.intervalDb
        val activityDb: ActivityDb =
            intervalUi.activityDb

        val timerStateUi = TimerStateUi(
            intervalUi = intervalUi,
            isPurple = isPurple,
        )

        val tfForTriggers: TextFeatures =
            timerStateUi.tfForTriggers

        val checklistDb: ChecklistDb? =
            tfForTriggers.checklistsDb.firstOrNull()

        val checklistHintUi: ChecklistHintUi? = run {
            if (checklistDb != null)
                return@run null
            if (activityDb.checklist_hint > 0)
                return@run null
            if (activityDb.isOther)
                return@run null
            ChecklistHintUi(
                activityDb = activityDb,
            )
        }

        val extraTriggers = ExtraTriggers(
            checklistsDb = tfForTriggers.checklistsDb.filter {
                it.id != checklistDb?.id
            },
            shortcutsDb = tfForTriggers.shortcutsDb,
        )
    }

    override val state = MutableStateFlow(
        State(
            intervalUi = run {
                val intervalDb: IntervalDb = Cache.lastIntervalDb
                IntervalUi(intervalDb, intervalDb.selectActivityDbCached())
            },
            isPurple = false,
            notificationsPermissionUi = null, // todo init data
            idToUpdate = 0,
        )
    )

    init {
        val scopeVm = scopeVm()

        combine(
            IntervalDb.selectLastOneOrNullFlow().filterNotNull(),
            ActivityDb.selectAllFlow(),
            NotificationsPermission.flow,
        ) { lastIntervalDb, activitiesDb, notificationsPermission ->

            val notificationsPermissionUi: NotificationsPermissionUi? = when (notificationsPermission) {
                NotificationsPermission.notAsked -> NotificationsPermissionUi.NotAsked
                NotificationsPermission.denied -> NotificationsPermissionUi.Denied
                NotificationsPermission.rationale -> NotificationsPermissionUi.Rationale
                NotificationsPermission.granted -> null
                null -> null
            }

            state.update { state ->
                val isNewInterval: Boolean =
                    state.intervalDb.id != lastIntervalDb.id
                state.copy(
                    intervalUi = IntervalUi(
                        intervalDb = lastIntervalDb,
                        activityDb = activitiesDb.first { it.id == lastIntervalDb.activityId },
                    ),
                    isPurple = if (isNewInterval) false else state.isPurple,
                    notificationsPermissionUi = notificationsPermissionUi,
                )
            }
        }.launchIn(scopeVm)

        showStartScreenFlow.onEachExIn(scopeVm) { togglePurple ->
            if (togglePurple) toggleIsPurple()
        }

        ///

        scopeVm.launch {
            while (true) {
                state.update {
                    val lastIntervalDb = Cache.lastIntervalDb
                    it.copy(
                        intervalUi = IntervalUi(
                            intervalDb = lastIntervalDb,
                            activityDb = lastIntervalDb.selectActivityDbCached(),
                        ),
                        idToUpdate = it.idToUpdate + 1, // Force update
                    )
                }
                delay(1_000.milliseconds)
            }
        }
    }

    fun toggleIsPurple() {
        state.update { it.copy(isPurple = !it.isPurple) }
    }

    ///

    data class ExtraTriggers(
        val checklistsDb: List<ChecklistDb>,
        val shortcutsDb: List<ShortcutDb>,
    )

    data class ChecklistHintUi(
        val activityDb: ActivityDb,
    ) {

        val title: String =
            "New Checklist for ${activityDb.name.textFeatures().textNoFeatures}"

        fun hide() {
            launchExIo {
                activityDb.updateChecklistHint(time())
            }
        }

        fun create(
            dialogsManager: DialogsManager,
            onSuccess: (ChecklistDb) -> Unit,
        ) {
            launchExIo {
                try {
                    val oldGoalTf: TextFeatures =
                        activityDb.name.textFeatures()
                    val checklistName: String =
                        oldGoalTf.textNoFeatures
                    val existingChecklistDb: ChecklistDb? =
                        ChecklistDb.selectAsc().firstOrNull { it.name.textFeatures().textNoFeatures == checklistName }
                    val actualChecklistDb: ChecklistDb =
                        existingChecklistDb ?: ChecklistDb.insertWithValidation(checklistName, isResetOnDayStarts = true)
                    val newGoalTf: TextFeatures =
                        oldGoalTf.copy(checklistsDb = (oldGoalTf.checklistsDb + actualChecklistDb))
                    activityDb.updateNameWithValidation(newGoalTf.textWithFeatures())
                    onSuccess(actualChecklistDb)
                } catch (uiException: UiException) {
                    dialogsManager.alert(uiException.uiMessage)
                }
            }
        }
    }

    sealed class NotificationsPermissionUi {

        val title = "Allow notifications to show\ntimer always on display."
        val buttonText = "Allow Notifications"

        object NotAsked : NotificationsPermissionUi()
        object Rationale : NotificationsPermissionUi()
        object Denied : NotificationsPermissionUi()
    }
}
