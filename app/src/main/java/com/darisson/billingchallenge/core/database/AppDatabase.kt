package com.darisson.billingchallenge.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.darisson.billingchallenge.core.database.dao.PurchaseDao
import com.darisson.billingchallenge.core.database.entity.PurchaseEntity

@Database(
    entities = [PurchaseEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun purchaseDao(): PurchaseDao
}