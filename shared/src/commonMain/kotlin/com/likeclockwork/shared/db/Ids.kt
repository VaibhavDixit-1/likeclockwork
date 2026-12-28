package com.likeclockwork.shared.db

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal fun newDbId(): String = Uuid.random().toString()
