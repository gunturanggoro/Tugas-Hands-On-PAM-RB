package com.itera.pam.p7.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        // Tantangan: pakai berkas (bukan IN_MEMORY) supaya data bertahan lintas restart.
        // JdbcSqliteDriver dengan URL file tidak otomatis membuat tabel, jadi skema
        // dibuat manual. `user_version` dipakai untuk cek skema sudah ada atau belum.
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:catatan.db")
        val sudahAda = driver.executeQuery(
            identifier = null,
            sql = "SELECT count(*) FROM sqlite_master WHERE type='table' AND name='Catatan'",
            mapper = { cursor ->
                cursor.next()
                app.cash.sqldelight.db.QueryResult.Value(cursor.getLong(0) ?: 0L)
            },
            parameters = 0
        ).value
        if (sudahAda == 0L) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }
}
