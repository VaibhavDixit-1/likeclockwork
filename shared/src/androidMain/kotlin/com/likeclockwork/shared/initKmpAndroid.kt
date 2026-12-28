package com.likeclockwork.shared

import android.app.Application
import android.os.Build
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.likeclockwork.appdbsq.likeclockworkDB
import com.likeclockwork.shared.db.DB_NAME

fun initKmpAndroid(
    application: Application,
    build: Int,
    version: String,
    flavor: String? = null,
) {
    androidApplication = application

    val manufacturer: String = Build.MANUFACTURER
    val model: String = Build.MODEL
    val deviceName: String =
        if (model.startsWith(manufacturer)) model else "$manufacturer $model"

    val systemInfo = SystemInfo(
        build = build,
        version = version,
        osVersion = Build.VERSION.RELEASE,
        device = deviceName,
        flavor = flavor,
    )
    val driver = AndroidSqliteDriver(
        schema = likeclockworkDB.Schema,
        context = application,
        name = DB_NAME,
        callback = object : AndroidSqliteDriver.Callback(likeclockworkDB.Schema) {
            override fun onOpen(db: SupportSQLiteDatabase) {
                db.setForeignKeyConstraintsEnabled(true)
            }
        },
    )
    initKmp(driver, systemInfo)
}
