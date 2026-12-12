package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.ChatSessionEntity
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyNoteDao {
    @Query("SELECT * FROM study_notes ORDER BY createdAt DESC")
    fun observeAllNotes(): Flow<List<StudyNoteEntity>>

    @Query("SELECT * FROM study_notes WHERE isBookmarked = 1 ORDER BY createdAt DESC")
    fun observeBookmarkedNotes(): Flow<List<StudyNoteEntity>>

    @Query("SELECT COUNT(*) FROM study_notes")
    suspend fun countNotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<StudyNoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: StudyNoteEntity): Long

    @Update
    suspend fun update(note: StudyNoteEntity)

    @Query("DELETE FROM study_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE study_notes SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Long, bookmarked: Boolean)

    @Query("UPDATE study_notes SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("UPDATE study_notes SET pdfDisplayName = :name, pdfUri = :uri WHERE id = :id")
    suspend fun attachPdf(id: Long, name: String, uri: String)
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_questions ORDER BY id DESC")
    fun observeAllQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun countQuestions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: QuizQuestionEntity): Long

    @Query("DELETE FROM quiz_questions WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun observeSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getMessagesForSession(sessionId: Long): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity): Long

    @Query("UPDATE chat_sessions SET title = :title, updatedAt = :updatedAt WHERE id = :sessionId")
    suspend fun updateSessionMeta(sessionId: Long, title: String, updatedAt: Long)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun deleteMessagesForSession(sessionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("SELECT COUNT(*) FROM chat_sessions")
    suspend fun countSessions(): Int
}

@Dao
interface UserDao {
    @Query("SELECT * FROM user_accounts WHERE isCurrentUser = 1 LIMIT 1")
    fun observeCurrentUser(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts ORDER BY points DESC")
    fun observeAllUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUser(): UserAccountEntity?

    @Query("SELECT COUNT(*) FROM user_accounts")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserAccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserAccountEntity>)

    @Query("UPDATE user_accounts SET isCurrentUser = 0")
    suspend fun clearCurrentUserFlag()

    @Query("UPDATE user_accounts SET isCurrentUser = 1 WHERE id = :userId")
    suspend fun setCurrentUser(userId: Long)

    @Query("UPDATE user_accounts SET points = points + :delta WHERE id = :userId")
    suspend fun addPoints(userId: Long, delta: Int)

    @Query("UPDATE user_accounts SET quizzesCompleted = quizzesCompleted + 1 WHERE id = :userId")
    suspend fun incrementQuizzesCompleted(userId: Long)

    @Query("UPDATE user_accounts SET role = :role WHERE id = :userId")
    suspend fun updateRole(userId: Long, role: String)

    @Query("UPDATE user_accounts SET name = :name, targetClass = :targetClass WHERE id = :userId")
    suspend fun updateProfile(userId: Long, name: String, targetClass: String)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY requiredPoints ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AchievementEntity>)

    @Query("UPDATE achievements SET isUnlocked = 1 WHERE requiredPoints <= :points")
    suspend fun unlockEligible(points: Int)
}
