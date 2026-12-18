package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.FlashcardEntity
import com.example.data.model.KnowledgePackItemEntity
import com.example.data.model.NoteEntity
import com.example.data.model.QuizScoreEntity
import com.example.data.model.StudyTaskEntity

@Database(
    entities = [
        NoteEntity::class,
        FlashcardEntity::class,
        StudyTaskEntity::class,
        QuizScoreEntity::class,
        KnowledgePackItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NoteMasterDatabase : RoomDatabase() {
    abstract fun noteMasterDao(): NoteMasterDao

    companion object {
        @Volatile
        private var INSTANCE: NoteMasterDatabase? = null

        fun getInstance(context: Context): NoteMasterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoteMasterDatabase::class.java,
                    "note_master_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
