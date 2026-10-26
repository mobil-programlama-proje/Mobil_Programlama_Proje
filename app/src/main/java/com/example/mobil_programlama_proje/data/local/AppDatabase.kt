package com.example.mobil_programlama_proje.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mobil_programlama_proje.data.local.dao.ContentDao
import com.example.mobil_programlama_proje.data.local.dao.PlaceDao
import com.example.mobil_programlama_proje.data.local.dao.ShadowAttemptDao
import com.example.mobil_programlama_proje.data.local.dao.VisitDao
import com.example.mobil_programlama_proje.data.local.dao.VocabDao
import com.example.mobil_programlama_proje.data.local.entity.ContentItemEntity
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.local.entity.ShadowAttemptEntity
import com.example.mobil_programlama_proje.data.local.entity.VisitEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabEntryEntity

@Database(
    entities = [
        PlaceEntity::class,
        VisitEntity::class,
        ContentItemEntity::class,
        VocabEntryEntity::class,
        ShadowAttemptEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun placeDao(): PlaceDao
    abstract fun visitDao(): VisitDao
    abstract fun contentDao(): ContentDao
    abstract fun vocabDao(): VocabDao
    abstract fun shadowAttemptDao(): ShadowAttemptDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "golge_rehber.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}