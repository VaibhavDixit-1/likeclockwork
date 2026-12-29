package com.likeclockwork.shared

import app.cash.sqldelight.adapter.primitive.IntColumnAdapter
import app.cash.sqldelight.db.SqlDriver
import dbsq.ActivitySq
import dbsq.ChecklistItemSQ
import dbsq.ChecklistSQ
import dbsq.EventSQ
import dbsq.EventTemplateSQ
import dbsq.IntervalSq
import dbsq.ListSq
import dbsq.NoteFolderSq
import dbsq.NoteSq
import dbsq.ProjectSq
import dbsq.SectionSq
import dbsq.ShortcutSQ
import dbsq.SyncChangeSq
import dbsq.SyncLinkSq
import dbsq.TagSq
import dbsq.TaskChecklistItemSq
import dbsq.TaskSq
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import com.likeclockwork.appdbsq.likeclockworkDB
import com.likeclockwork.shared.db.db
import com.likeclockwork.shared.sync.SyncEngine
import com.likeclockwork.shared.sync.ticktick.TickTickSyncAdapter

lateinit var initKmpDeferred: Deferred<Unit>

internal fun initKmp(
    sqlDriver: SqlDriver,
    systemInfo: SystemInfo,
) {
    db = likeclockworkDB(
        driver = sqlDriver,
        ActivitySqAdapter = ActivitySq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        ChecklistItemSQAdapter = ChecklistItemSQ.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        ChecklistSQAdapter = ChecklistSQ.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        EventSQAdapter = EventSQ.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        EventTemplateSQAdapter = EventTemplateSQ.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        IntervalSqAdapter = IntervalSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        ShortcutSQAdapter = ShortcutSQ.Adapter(
            IntColumnAdapter,
        ),
        TaskSqAdapter = TaskSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        TaskChecklistItemSqAdapter = TaskChecklistItemSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        SectionSqAdapter = SectionSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        SyncLinkSqAdapter = SyncLinkSq.Adapter(
            IntColumnAdapter,
        ),
        SyncChangeSqAdapter = SyncChangeSq.Adapter(
            IntColumnAdapter,
        ),
        ListSqAdapter = ListSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        TagSqAdapter = TagSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        NoteSqAdapter = NoteSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        NoteFolderSqAdapter = NoteFolderSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
        ProjectSqAdapter = ProjectSq.Adapter(
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
            IntColumnAdapter,
        ),
    )
    db.listQueries.insertOrIgnore(
        id = "inbox",
        name = "Inbox",
        color = null,
        sort_order = 0,
        activity_id = null,
    )
    SystemInfo.instance = systemInfo
    SyncEngine.registerAdapter(TickTickSyncAdapter())
    TimeFlows.launchFlows()
    initKmpDeferred = ioScope().async {
        Cache.init()
    }
}
