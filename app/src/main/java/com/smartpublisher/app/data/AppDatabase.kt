package com.smartpublisher.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.smartpublisher.app.data.dao.ClickStepDao
import com.smartpublisher.app.data.dao.LinkDao
import com.smartpublisher.app.data.dao.ListDao
import com.smartpublisher.app.data.entities.ClickStepEntity
import com.smartpublisher.app.data.entities.LinkEntity
import com.smartpublisher.app.data.entities.ListEntity

@Database(
    entities = [ListEntity::class, LinkEntity::class, ClickStepEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun listDao(): ListDao
    abstract fun linkDao(): LinkDao
    abstract fun clickStepDao(): ClickStepDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_publisher_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
