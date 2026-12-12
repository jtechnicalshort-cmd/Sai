package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.ChatSessionEntity
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.preferences.AppLanguage
import com.example.data.repository.SaksharRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SaksharViewModel(
    private val repository: SaksharRepository
) : ViewModel() {

    val isLiveAiConnected: Boolean = repository.aiRepository.isLiveAiConnected

    val darkModeOverride: StateFlow<Boolean?> = repository.prefs.darkModeOverride
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val language: StateFlow<AppLanguage> = repository.prefs.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.EN)

    val selectedClassLevel: StateFlow<String> = repository.prefs.selectedClassLevel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Class 10")

    val allNotes: StateFlow<List<StudyNoteEntity>> = repository.observeAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedNotes: StateFlow<List<StudyNoteEntity>> = repository.observeBookmarkedNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuizQuestions: StateFlow<List<QuizQuestionEntity>> = repository.observeAllQuizQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatSessions: StateFlow<List<ChatSessionEntity>> = repository.observeChatSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUser: StateFlow<UserAccountEntity?> = repository.observeCurrentUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allUsers: StateFlow<List<UserAccountEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.observeAchievements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSessionId = MutableStateFlow<Long?>(null)
    val activeSessionId: StateFlow<Long?> = _activeSessionId.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

    private var lastFailedPrompt: String? = null

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val activeMessages: StateFlow<List<ChatMessageEntity>> = combine(
        _activeSessionId,
        chatSessions
    ) { activeId, sessions ->
        activeId ?: sessions.firstOrNull()?.id
    }.flatMapLatest { resolvedId ->
        if (resolvedId == null) flowOf(emptyList())
        else repository.observeChatMessages(resolvedId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearAiError() {
        _aiErrorMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun setDarkMode(isDark: Boolean?) {
        viewModelScope.launch { repository.prefs.setDarkMode(isDark) }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
            repository.prefs.setLanguage(next)
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { repository.prefs.setLanguage(lang) }
    }

    fun setSelectedClassLevel(level: String) {
        viewModelScope.launch { repository.prefs.setSelectedClassLevel(level) }
    }

    // AI Chat
    fun selectChatSession(sessionId: Long) {
        _aiErrorMessage.value = null
        _activeSessionId.value = sessionId
    }

    fun createNewChat() {
        _aiErrorMessage.value = null
        viewModelScope.launch {
            val id = repository.createNewChatSession(selectedClassLevel.value, language.value)
            _activeSessionId.value = id
        }
    }

    fun deleteChatSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteChatSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                _activeSessionId.value = null
            }
        }
    }

    fun sendAiPrompt(prompt: String) {
        submitAiPrompt(prompt = prompt, skipInsertUserMessage = false)
    }

    fun retryLastAiPrompt() {
        val pending = lastFailedPrompt ?: return
        submitAiPrompt(prompt = pending, skipInsertUserMessage = true)
    }

    private fun submitAiPrompt(prompt: String, skipInsertUserMessage: Boolean) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _isAiGenerating.value) return
        viewModelScope.launch {
            _aiErrorMessage.value = null
            _streamingReply.value = null
            _isAiGenerating.value = true
            try {
                val sid = _activeSessionId.value
                    ?: chatSessions.value.firstOrNull()?.id
                    ?: repository.createNewChatSession(selectedClassLevel.value, language.value)
                _activeSessionId.value = sid
                repository.sendChatMessage(
                    sessionId = sid,
                    prompt = clean,
                    classLevel = selectedClassLevel.value,
                    language = language.value,
                    skipInsertUserMessage = skipInsertUserMessage,
                    onStreamingChunk = { partial ->
                        _streamingReply.value = partial
                    }
                )
                lastFailedPrompt = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("SaksharViewModel", "Failed to get AI response", e)
                lastFailedPrompt = clean
                val detail = listOfNotNull(
                    e.localizedMessage?.takeIf { it.isNotBlank() },
                    e.message?.takeIf { it.isNotBlank() && it != e.localizedMessage },
                    e.cause?.localizedMessage?.takeIf { it.isNotBlank() && it != e.localizedMessage && it != e.message }
                ).joinToString(" • ").ifBlank { e.javaClass.simpleName }
                _aiErrorMessage.value = if (detail == e.javaClass.simpleName) {
                    "AI Tutor error: $detail"
                } else {
                    "AI Tutor error (${e.javaClass.simpleName}): $detail"
                }
            } finally {
                _isAiGenerating.value = false
                _streamingReply.value = null
            }
        }
    }

    // Study Notes
    fun toggleBookmark(note: StudyNoteEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(note.id, !note.isBookmarked)
        }
    }

    fun toggleCompleted(note: StudyNoteEntity) {
        viewModelScope.launch {
            val next = !note.isCompleted
            repository.toggleCompleted(note.id, next)
            if (next) _statusMessage.value = "Completed! +15 XP earned"
        }
    }

    fun attachPdf(noteId: Long, displayName: String, uri: String) {
        viewModelScope.launch {
            repository.attachPdfToNote(noteId, displayName, uri)
            _statusMessage.value = "PDF attached: $displayName"
        }
    }

    fun saveNote(note: StudyNoteEntity) {
        viewModelScope.launch {
            repository.saveNote(note)
            _statusMessage.value = if (note.id == 0L) "Study note added" else "Study note updated"
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
            _statusMessage.value = "Study note deleted"
        }
    }

    // Quizzes & Games
    fun addQuizQuestion(question: QuizQuestionEntity) {
        viewModelScope.launch {
            repository.addQuizQuestion(question)
            _statusMessage.value = "Quiz question added"
        }
    }

    fun deleteQuizQuestion(questionId: Long) {
        viewModelScope.launch {
            repository.deleteQuizQuestion(questionId)
            _statusMessage.value = "Quiz question removed"
        }
    }

    fun recordQuizScore(correctCount: Int, totalCount: Int) {
        viewModelScope.launch {
            val xp = (correctCount * 20).coerceAtLeast(10)
            repository.recordQuizCompletion(xp)
            _statusMessage.value = "Quiz finished: $correctCount/$totalCount (+$xp XP)"
        }
    }

    fun awardGameXp(points: Int, gameName: String) {
        viewModelScope.launch {
            repository.awardPointsToCurrentUser(points)
            _statusMessage.value = "$gameName complete! +$points XP"
        }
    }

    // User Account
    fun login(email: String, password: String, onResult: (Result<UserAccountEntity>) -> Unit) {
        viewModelScope.launch {
            val res = repository.login(email, password)
            onResult(res)
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        targetClass: String,
        onResult: (Result<UserAccountEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.register(name, email, password, targetClass)
            onResult(res)
        }
    }

    fun switchUser(userId: Long) {
        viewModelScope.launch {
            repository.switchUserAccount(userId)
            _statusMessage.value = "Switched active demo profile"
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _statusMessage.value = "Signed out"
        }
    }

    fun toggleUserRole(user: UserAccountEntity) {
        viewModelScope.launch {
            val newRole = if (user.role == "admin") "student" else "admin"
            repository.toggleUserRole(user.id, newRole)
            _statusMessage.value = "${user.name} role updated to $newRole"
        }
    }

    fun updateProfile(name: String, targetClass: String) {
        viewModelScope.launch {
            repository.updateCurrentProfile(name, targetClass)
            repository.prefs.setSelectedClassLevel(targetClass)
            _statusMessage.value = "Profile updated"
        }
    }

    class Factory(private val repository: SaksharRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SaksharViewModel(repository) as T
        }
    }
}
