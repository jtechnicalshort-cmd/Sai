package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.AchievementDao
import com.example.data.local.dao.ChatDao
import com.example.data.local.dao.QuizDao
import com.example.data.local.dao.StudyNoteDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.ChatSessionEntity
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity

@Database(
    entities = [
        StudyNoteEntity::class,
        QuizQuestionEntity::class,
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        UserAccountEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SaksharDatabase : RoomDatabase() {
    abstract fun studyNoteDao(): StudyNoteDao
    abstract fun quizDao(): QuizDao
    abstract fun chatDao(): ChatDao
    abstract fun userDao(): UserDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile
        private var INSTANCE: SaksharDatabase? = null

        fun getInstance(context: Context): SaksharDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaksharDatabase::class.java,
                    "sakshar_ai_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
