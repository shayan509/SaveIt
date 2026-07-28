package com.saveit.app.di

import android.content.Context
import androidx.room.Room
import com.saveit.app.data.local.SaveItDatabase
import com.saveit.app.data.local.dao.CategoryBudgetDao
import com.saveit.app.data.local.dao.TaskReminderDao
import com.saveit.app.data.local.dao.TransactionDao
import com.saveit.app.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SaveItDatabase {
        return Room.databaseBuilder(
            context,
            SaveItDatabase::class.java,
            "saveit_database.db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTransactionDao(db: SaveItDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideCategoryBudgetDao(db: SaveItDatabase): CategoryBudgetDao = db.categoryBudgetDao()

    @Provides
    fun provideTaskReminderDao(db: SaveItDatabase): TaskReminderDao = db.taskReminderDao()

    @Provides
    @Singleton
    fun provideExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository = impl

    @Provides
    @Singleton
    fun provideBudgetRepository(impl: BudgetRepositoryImpl): BudgetRepository = impl

    @Provides
    @Singleton
    fun provideReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository = impl
}
