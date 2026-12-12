package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val titleHi: String,
    val classLevel: String, // e.g., "Class 1", "Class 10", "Graduation", "UPSC", "NEET", "JEE"
    val subject: String,    // e.g., "Mathematics", "Science", "Physics", "Polity"
    val summary: String,
    val content: String,
    val contentHi: String,
    val pdfDisplayName: String? = null,
    val pdfUri: String? = null,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val isExamSpecific: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // "Class 1-5", "Class 6-8", "Class 9-10", "Class 11-12", "Graduation", "UPSC", "SSC", "Railway", "Banking", "NEET", "JEE"
    val subject: String,
    val question: String,
    val questionHi: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanation: String,
    val isPreviousYear: Boolean = false,
    val examYear: String = ""
)

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val classLevel: String,
    val languageCode: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val isFromUser: Boolean,
    val text: String,
    val classLevel: String,
    val languageCode: String,
    val isPlaceholder: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: String = "student", // "student" or "admin"
    val targetClass: String = "Class 10",
    val points: Int = 120,
    val quizzesCompleted: Int = 2,
    val streakDays: Int = 3,
    val isCurrentUser: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleHi: String,
    val description: String,
    val requiredPoints: Int,
    val iconKey: String,
    val isUnlocked: Boolean = false
)
