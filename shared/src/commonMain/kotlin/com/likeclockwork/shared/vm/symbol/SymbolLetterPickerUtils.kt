package com.likeclockwork.shared.vm.symbol

import com.likeclockwork.shared.DialogsManager
import com.likeclockwork.shared.Symbol

object SymbolLetterPickerUtils {

    fun validateLetter(
        letter: String,
        dialogsManager: DialogsManager,
        onSuccess: (Symbol.Letter) -> Unit,
    ) {
        val letter: String =
            letter.trim()
        if (letter.isBlank()) {
            dialogsManager.alert("Empty Symbol")
            return
        }
        onSuccess(Symbol.Letter(letter))
    }
}
