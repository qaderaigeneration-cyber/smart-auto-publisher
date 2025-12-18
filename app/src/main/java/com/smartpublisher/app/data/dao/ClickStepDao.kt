package com.smartpublisher.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.smartpublisher.app.data.entities.ClickStepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClickStepDao {
    @Insert
    suspend fun insert(step: ClickStepEntity): Long

    @Update
    suspend fun update(step: ClickStepEntity)

    @Delete
    suspend fun delete(step: ClickStepEntity)

    @Query("SELECT * FROM click_steps WHERE id = :id")
    suspend fun getById(id: Int): ClickStepEntity?

    @Query("SELECT * FROM click_steps ORDER BY `order` ASC")
    fun getAllFlow(): Flow<List<ClickStepEntity>>

    @Query("SELECT * FROM click_steps ORDER BY `order` ASC")
    suspend fun getAll(): List<ClickStepEntity>

    @Query("DELETE FROM click_steps WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM click_steps")
    suspend fun deleteAll()

    @Query("UPDATE click_steps SET `order` = :order WHERE id = :id")
    suspend fun updateOrder(id: Int, order: Int)
}
