package com.darisson.billingchallenge.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.darisson.billingchallenge.core.database.entity.PurchaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PurchaseEntity)

    @Query("SELECT * FROM purchase_history ORDER BY purchasedAt DESC")
    fun observeHistory(): Flow<List<PurchaseEntity>>

    @Query("DELETE FROM purchase_history WHERE id = :purchaseId")
    suspend fun deleteById(purchaseId: Long)
}