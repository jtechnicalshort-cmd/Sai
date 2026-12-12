package com.example.data.repository

import android.content.Context
import com.example.data.ai.AiRepository
import com.example.data.ai.FirebaseAiRepository
import com.example.data.local.SaksharDatabase
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.ChatSessionEntity
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.seed.SampleSeedData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SaksharRepository(
    context: Context,
    val aiRepository: AiRepository = FirebaseAiRepository()
) {
    private val db = SaksharDatabase.getInstance(context)
    private val noteDao = db.studyNoteDao()
    private val quizDao = db.quizDao()
    private val chatDao = db.chatDao()
    private val userDao = db.userDao()
    private val achievementDao = db.achievementDao()
    val prefs = UserPreferencesRepository(context)

    private val seedMutex = Mutex()
    @Volatile
    private var seeded = false

    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            if (noteDao.countNotes() == 0) {
                noteDao.insertAll(SampleSeedData.initialNotes)
            }
            if (quizDao.countQuestions() == 0) {
                quizDao.insertAll(SampleSeedData.initialQuestions)
            }
            if (userDao.countUsers() == 0) {
                userDao.insertAll(SampleSeedData.initialUsers)
            }
            if (achievementDao.count() == 0) {
                achievementDao.insertAll(SampleSeedData.initialAchievements)
            }
            if (chatDao.countSessions() == 0) {
                val sid = chatDao.insertSession(
                    ChatSessionEntity(
                        title = "Welcome to SAKSHAR AI",
                        classLevel = "Class 10",
                        languageCode = "en"
                    )
                )
                chatDao.insertMessage(
                    ChatMessageEntity(
                        sessionId = sid,
                        isFromUser = false,
                        text = "Namaste! I am SAKSHAR AI Tutor. Choose your Class Level and Language (English / हिंदी), then ask or speak any question — I will explain it step by step in simple words!",
                        classLevel = "Class 10",
                        languageCode = "en",
                        isPlaceholder = false
                    )
                )
            }
            userDao.getCurrentUser()?.let { user ->
                achievementDao.unlockEligible(user.points)
            }
            seeded = true
        }
    }

    // Reactive Streams
    fun observeAllNotes(): Flow<List<StudyNoteEntity>> = noteDao.observeAllNotes()
    fun observeBookmarkedNotes(): Flow<List<StudyNoteEntity>> = noteDao.observeBookmarkedNotes()
    fun observeAllQuizQuestions(): Flow<List<QuizQuestionEntity>> = quizDao.observeAllQuestions()
    fun observeChatSessions(): Flow<List<ChatSessionEntity>> = chatDao.observeSessions()
    fun observeChatMessages(sessionId: Long): Flow<List<ChatMessageEntity>> = chatDao.observeMessages(sessionId)
    fun observeCurrentUser(): Flow<UserAccountEntity?> = userDao.observeCurrentUser()
    fun observeAllUsers(): Flow<List<UserAccountEntity>> = userDao.observeAllUsers()
    fun observeAchievements(): Flow<List<AchievementEntity>> = achievementDao.observeAll()

    // Study Notes CRUD
    suspend fun toggleBookmark(noteId: Long, bookmarked: Boolean) {
        noteDao.setBookmarked(noteId, bookmarked)
    }

    suspend fun toggleCompleted(noteId: Long, completed: Boolean) {
        noteDao.setCompleted(noteId, completed)
        if (completed) {
            awardPointsToCurrentUser(15)
        }
    }

    suspend fun attachPdfToNote(noteId: Long, displayName: String, uri: String) {
        noteDao.attachPdf(noteId, displayName, uri)
    }

    suspend fun saveNote(note: StudyNoteEntity) {
        if (note.id == 0L) {
            noteDao.insert(note)
        } else {
            noteDao.update(note)
        }
    }

    suspend fun deleteNote(noteId: Long) {
        noteDao.deleteById(noteId)
    }

    // Quiz CRUD & Scoring
    suspend fun addQuizQuestion(question: QuizQuestionEntity) {
        quizDao.insert(question)
    }

    suspend fun deleteQuizQuestion(questionId: Long) {
        quizDao.deleteById(questionId)
    }

    suspend fun recordQuizCompletion(earnedXp: Int) {
        val current = userDao.getCurrentUser() ?: return
        userDao.addPoints(current.id, earnedXp)
        userDao.incrementQuizzesCompleted(current.id)
        achievementDao.unlockEligible(current.points + earnedXp)
    }

    suspend fun awardPointsToCurrentUser(delta: Int) {
        val current = userDao.getCurrentUser() ?: return
        userDao.addPoints(current.id, delta)
        achievementDao.unlockEligible(current.points + delta)
    }

    // Chat Operations
    suspend fun createNewChatSession(classLevel: String, language: AppLanguage): Long {
        val title = if (language == AppLanguage.HI) "नया अभ्यास सत्र ($classLevel)" else "New Study Chat ($classLevel)"
        val sid = chatDao.insertSession(
            ChatSessionEntity(
                title = title,
                classLevel = classLevel,
                languageCode = language.code
            )
        )
        return sid
    }

    suspend fun sendChatMessage(
        sessionId: Long,
        prompt: String,
        classLevel: String,
        language: AppLanguage,
        skipInsertUserMessage: Boolean = false,
        onStreamingChunk: (String) -> Unit = {}
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) return

        val allMessages = chatDao.getMessagesForSession(sessionId)
        val priorHistory = if (skipInsertUserMessage) {
            allMessages.dropLastWhile { it.isFromUser }
        } else {
            allMessages
        }

        if (!skipInsertUserMessage) {
            chatDao.insertMessage(
                ChatMessageEntity(
                    sessionId = sessionId,
                    isFromUser = true,
                    text = cleanPrompt,
                    classLevel = classLevel,
                    languageCode = language.code,
                    isPlaceholder = false
                )
            )
            chatDao.updateSessionMeta(
                sessionId = sessionId,
                title = cleanPrompt.take(36),
                updatedAt = System.currentTimeMillis()
            )
        }

        var finalReply = ""
        aiRepository.streamTutorReply(
            prompt = cleanPrompt,
            classLevel = classLevel,
            language = language,
            history = priorHistory
        ).collect { partial ->
            finalReply = partial
            onStreamingChunk(partial)
        }

        if (finalReply.isNotBlank()) {
            chatDao.insertMessage(
                ChatMessageEntity(
                    sessionId = sessionId,
                    isFromUser = false,
                    text = finalReply,
                    classLevel = classLevel,
                    languageCode = language.code,
                    isPlaceholder = !aiRepository.isLiveAiConnected
                )
            )
        }
    }

    suspend fun deleteChatSession(sessionId: Long) {
        chatDao.deleteMessagesForSession(sessionId)
        chatDao.deleteSession(sessionId)
    }

    // Account Operations (Local Demo Auth)
    suspend fun login(email: String, password: String): Result<UserAccountEntity> {
        val trimmedEmail = email.trim().lowercase()
        val account = userDao.getByEmail(trimmedEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $trimmedEmail"))
        if (account.passwordHash != SampleSeedData.hashPassword(password)) {
            return Result.failure(IllegalArgumentException("Incorrect password"))
        }
        userDao.clearCurrentUserFlag()
        userDao.setCurrentUser(account.id)
        achievementDao.unlockEligible(account.points)
        return Result.success(account.copy(isCurrentUser = true))
    }

    suspend fun register(name: String, email: String, password: String, targetClass: String): Result<UserAccountEntity> {
        val trimmedEmail = email.trim().lowercase()
        val trimmedName = name.trim()
        if (trimmedName.length < 2) return Result.failure(IllegalArgumentException("Enter a valid name"))
        if (!trimmedEmail.contains("@")) return Result.failure(IllegalArgumentException("Enter a valid email"))
        if (password.length < 4) return Result.failure(IllegalArgumentException("Password must be at least 4 characters"))
        if (userDao.getByEmail(trimmedEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists"))
        }
        userDao.clearCurrentUserFlag()
        val newUser = UserAccountEntity(
            name = trimmedName,
            email = trimmedEmail,
            passwordHash = SampleSeedData.hashPassword(password),
            role = "student",
            targetClass = targetClass,
            points = 50,
            quizzesCompleted = 0,
            streakDays = 1,
            isCurrentUser = true
        )
        val newId = userDao.insert(newUser)
        achievementDao.unlockEligible(50)
        return Result.success(newUser.copy(id = newId))
    }

    suspend fun switchUserAccount(userId: Long) {
        userDao.clearCurrentUserFlag()
        userDao.setCurrentUser(userId)
    }

    suspend fun signOut() {
        userDao.clearCurrentUserFlag()
    }

    suspend fun toggleUserRole(userId: Long, newRole: String) {
        userDao.updateRole(userId, newRole)
    }

    suspend fun updateCurrentProfile(name: String, targetClass: String) {
        val current = userDao.getCurrentUser() ?: return
        userDao.updateProfile(current.id, name.trim(), targetClass)
    }
}
