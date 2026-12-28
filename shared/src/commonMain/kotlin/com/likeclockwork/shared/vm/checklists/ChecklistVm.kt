package com.likeclockwork.shared.vm.checklists

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import com.likeclockwork.shared.db.ChecklistDb
import com.likeclockwork.shared.db.ChecklistItemDb
import com.likeclockwork.shared.launchExIo
import com.likeclockwork.shared.onEachExIn
import com.likeclockwork.shared.DialogsManager
import com.likeclockwork.shared.TextFeatures
import com.likeclockwork.shared.textFeatures
import com.likeclockwork.shared.vm.Vm

class ChecklistVm(
    checklistDb: ChecklistDb,
) : Vm<ChecklistVm.State>() {

    data class State(
        val checklistDb: ChecklistDb,
        val itemsDb: List<ChecklistItemDb>,
    ) {

        val stateUi: ChecklistStateUi =
            ChecklistStateUi.build(checklistDb, itemsDb)

        val itemsUi: List<ItemUi> =
            itemsDb.map { ItemUi(itemDb = it) }
    }

    override val state = MutableStateFlow(
        State(
            checklistDb = checklistDb,
            itemsDb = checklistDb.getItemsCached(),
        )
    )

    init {
        val scopeVm = scopeVm()
        ChecklistItemDb.selectSortedFlow().onEachExIn(scopeVm) { itemsDb ->
            state.update {
                it.copy(itemsDb = itemsDb.filter { it.list_id == checklistDb.id })
            }
        }
    }

    fun deleteItem(
        itemDb: ChecklistItemDb,
        dialogsManager: DialogsManager,
    ) {
        dialogsManager.confirmation(
            message = "Are you sure you want to delete \"${itemDb.text.textFeatures().textNoFeatures}\"?",
            buttonText = "Delete",
            onConfirm = {
                launchExIo {
                    itemDb.delete()
                }
            },
        )
    }

    ///

    class ItemUi(
        val itemDb: ChecklistItemDb,
    ) {

        val textFeatures: TextFeatures =
            itemDb.text.textFeatures()

        val text: String =
            textFeatures.textNoFeatures

        fun toggle() {
            launchExIo {
                itemDb.toggle()
            }
        }
    }
}
