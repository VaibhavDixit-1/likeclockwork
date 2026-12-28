package com.likeclockwork.app.ui.shortcuts

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.rememberVm
import com.likeclockwork.app.ui.Screen
import com.likeclockwork.app.ui.form.button.FormButton
import com.likeclockwork.app.ui.form.FormHeader
import com.likeclockwork.app.ui.form.FormInput
import com.likeclockwork.app.ui.form.padding.FormPaddingTop
import com.likeclockwork.app.ui.form.padding.FormPaddingSectionHeader
import com.likeclockwork.app.ui.header.Header
import com.likeclockwork.app.ui.header.HeaderActionButton
import com.likeclockwork.app.ui.header.HeaderCancelButton
import com.likeclockwork.app.ui.navigation.LocalNavigationFs
import com.likeclockwork.app.ui.navigation.LocalNavigationLayer
import com.likeclockwork.app.ui.shortcuts.apps.ShortcutAppsFs
import com.likeclockwork.shared.db.ShortcutDb
import com.likeclockwork.shared.vm.shortcuts.ShortcutFormVm

@Composable
fun ShortcutFormFs(
    shortcutDb: ShortcutDb?,
) {

    val navigationFs = LocalNavigationFs.current
    val navigationLayer = LocalNavigationLayer.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val (vm, state) = rememberVm {
        ShortcutFormVm(
            shortcutDb = shortcutDb,
        )
    }

    Screen(
        modifier = Modifier
            .imePadding(),
    ) {

        val scrollState = rememberLazyListState()

        Header(
            title = state.title,
            scrollState = scrollState,
            actionButton = HeaderActionButton(
                text = state.doneText,
                isEnabled = state.isSaveEnabled,
                onClick = {
                    vm.save(
                        dialogsManager = navigationFs,
                        onSuccess = {
                            navigationLayer.close()
                        },
                    )
                },
            ),
            cancelButton = HeaderCancelButton(
                text = "Close",
                onClick = {
                    navigationLayer.close()
                },
            ),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            state = scrollState,
            contentPadding = PaddingValues(bottom = 25.dp),
        ) {

            item {

                val triggerReinit = remember { mutableStateOf(false) }

                fun reinitForm(
                    name: String,
                    uri: String,
                ) {
                    vm.setName(name)
                    vm.setUri(uri)
                    triggerReinit.value = !triggerReinit.value
                    keyboardController?.hide()
                }

                //
                // Name

                FormPaddingTop()

                FormHeader(state.nameHeader)

                FormInput(
                    initText = state.name,
                    placeholder = state.namePlaceholder,
                    onChange = { newName ->
                        vm.setName(newName)
                    },
                    isFirst = true,
                    isLast = true,
                    isAutoFocus = false,
                    imeAction = ImeAction.Done,
                    triggerReinit = triggerReinit.value,
                )

                //
                // Uri

                FormPaddingSectionHeader()

                FormHeader(state.uriHeader)

                FormInput(
                    initText = state.uri,
                    placeholder = state.uriPlaceholder,
                    onChange = { newUri ->
                        vm.setUri(newUri)
                    },
                    isFirst = true,
                    isLast = true,
                    isAutoFocus = false,
                    imeAction = ImeAction.Done,
                    triggerReinit = triggerReinit.value,
                )

                FormPaddingSectionHeader()

                FormButton(
                    title = "Apps",
                    isFirst = true,
                    isLast = true,
                    onClick = {
                        navigationFs.push {
                            ShortcutAppsFs(
                                onAppSelected = { shortcutApp ->
                                    reinitForm(
                                        name = shortcutApp.name,
                                        uri = vm.prepUriForAndroidPackage(
                                            androidPackage = shortcutApp.androidPackage
                                        ),
                                    )
                                }
                            )
                        }
                    },
                )

                if (shortcutDb != null) {
                    FormPaddingSectionHeader()
                    FormButton(
                        title = state.deleteText,
                        titleColor = c.red,
                        isFirst = true,
                        isLast = true,
                        onClick = {
                            vm.delete(
                                shortcutDb = shortcutDb,
                                dialogsManager = navigationFs,
                                onDelete = {
                                    navigationLayer.close()
                                },
                            )
                        },
                    )
                }
            }
        }
    }
}
