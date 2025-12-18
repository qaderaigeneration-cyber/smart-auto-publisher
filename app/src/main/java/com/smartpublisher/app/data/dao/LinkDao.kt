package com.smartpublisher.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.smartpublisher.app.data.entities.LinkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkDao {
    @Insert
    suspend fun insert(link: LinkEntity): Long

    @Update
    suspend fun update(link: LinkEntity)

    @Delete
    suspend fun delete(link: LinkEntity)

    @Query("SELECT * FROM links WHERE id = :id")
    suspend fun getById(id: Int): LinkEntity?

    @Query("SELECT * FROM links WHERE listId = :listId ORDER BY `order` ASC")
    fun getByListFlow(listId: Int): Flow<List<LinkEntity>>

    @Query("SELECT * FROM links WHERE listId = :listId ORDER BY `order` ASC")
    suspend fun getByList(listId: Int): List<LinkEntity>

    @Query("SELECT * FROM links WHERE listId IN (SELECT id FROM lists WHERE selected = 1) ORDER BY `order` ASC")
    suspend fun getLinksFromSelectedLists(): List<LinkEntity>

    @Query("DELETE FROM links WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM links WHERE listId = :listId")
    suspend fun deleteByListId(listId: Int)

    @Query("UPDATE links SET `order` = :order WHERE id = :id")
    suspend fun updateOrder(id: Int, order: Int)
}
