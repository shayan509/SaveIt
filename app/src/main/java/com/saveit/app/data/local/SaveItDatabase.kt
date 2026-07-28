package com.saveit.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.saveit.app.data.local.dao.CategoryBudgetDao
import com.saveit.app.data.local.dao.TaskReminderDao
import com.saveit.app.data.local.dao.TransactionDao
import com.saveit.app.data.local.entity.CategoryBudgetEntity
import com.saveit.app.data.local.entity.TaskReminderEntity
import com.saveit.app.data.local.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        CategoryBudgetEntity::class,
        TaskReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SaveItDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryBudgetDao(): CategoryBudgetDao
    abstract fun taskReminderDao(): TaskReminderDao
}
