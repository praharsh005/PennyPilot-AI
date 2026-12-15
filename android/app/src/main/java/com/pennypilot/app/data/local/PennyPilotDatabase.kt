package com.pennypilot.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [TransactionEntity::class, StatementEntity::class, PendingChangeEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class PennyPilotDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun statementDao(): StatementDao
    abstract fun pendingChangeDao(): PendingChangeDao
}
