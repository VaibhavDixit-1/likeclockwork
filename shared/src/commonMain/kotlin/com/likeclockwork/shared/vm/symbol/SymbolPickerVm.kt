package com.likeclockwork.shared.vm.symbol

import kotlinx.coroutines.flow.MutableStateFlow
import com.likeclockwork.shared.Symbol
import com.likeclockwork.shared.vm.Vm

class SymbolPickerVm : Vm<SymbolPickerVm.State>() {

    data class State(
        val symbolChunks: List<List<Symbol>>,
    )

    override val state = MutableStateFlow(
        State(
            symbolChunks = Symbol.Icon.IconEnum.entries
                .map { it.toIcon() }
                .chunked(8),
        )
    )
}
