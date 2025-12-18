package com.smartpublisher.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.smartpublisher.app.data.entities.ListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListDao {
    @Insert
    suspend fun insert(list: ListEntity): Long

    @Update
    suspend fun update(list: ListEntity)

    @Delete
    suspend fun delete(list: ListEntity)

    @Query("SELECT * FROM lists WHERE id = :id")
    suspend fun getById(id: Int): ListEntity?

    @Query("SELECT * FROM lists ORDER BY updatedAt DESC")
    fun getAllFlow(): Flow<List<ListEntity>>

    @Query("SELECT * FROM lists ORDER BY updatedAt DESC")
    suspend fun getAll(): List<ListEntity>

    @Query("SELECT * FROM lists WHERE selected = 1 ORDER BY updatedAt DESC")
    suspend fun getSelectedLists(): List<ListEntity>

    @Query("DELETE FROM lists WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("UPDATE lists SET selected = :selected WHERE id = :id")
    suspend fun updateSelected(id: Int, selected: Boolean)
}
