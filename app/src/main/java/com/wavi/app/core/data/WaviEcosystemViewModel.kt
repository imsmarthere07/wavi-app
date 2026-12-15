package com.wavi.app.core.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wavi.app.core.local.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WaviEcosystemViewModel @Inject constructor(
    private val dao: WaviDao
) : ViewModel() {

    private val currentUsername = MutableStateFlow("")
    private val activePeer = MutableStateFlow("WAVI Study Group")

    fun bindUser(username: String) {
        if (currentUsername.value != username) {
            currentUsername.value = username
        }
    }

    fun selectPeer(peerName: String) {
        activePeer.value = peerName
    }

    val studyProfile: StateFlow<StudyProfileEntity?> = currentUsername
        .filter { it.isNotBlank() }
        .flatMapLatest { dao.observeStudyProfile(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val scheduleTasks: StateFlow<List<ScheduleTaskEntity>> = currentUsername
        .filter { it.isNotBlank() }
        .flatMapLatest { dao.observeScheduleTasks(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contentIdeas: StateFlow<List<ContentIdeaEntity>> = currentUsername
        .filter { it.isNotBlank() }
        .flatMapLatest { dao.observeContentIdeas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quickNotes: StateFlow<List<QuickNoteEntity>> = currentUsername
        .filter { it.isNotBlank() }
        .flatMapLatest { dao.observeNotes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = activePeer
        .flatMapLatest { dao.observeMessagesForPeer(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveStudyOnboarding(course: String, targetExam: String, board: String, dailyHours: Int) {
        val user = currentUsername.value.ifBlank { return }
        viewModelScope.launch {
            val existing = studyProfile.value
            dao.upsertStudyProfile(
                StudyProfileEntity(
                    username = user,
                    course = course.trim(),
                    targetExam = targetExam.trim(),
                    boardOrUniversity = board.trim(),
                    dailyGoalHours = dailyHours.coerceIn(1, 16),
                    streakDays = (existing?.streakDays ?: 1),
                    completedMcqs = existing?.completedMcqs ?: 0,
                    correctMcqs = existing?.correctMcqs ?: 0
                )
            )
        }
    }

    fun recordMcqAttempt(isCorrect: Boolean) {
        val current = studyProfile.value ?: return
        viewModelScope.launch {
            dao.upsertStudyProfile(
                current.copy(
                    completedMcqs = current.completedMcqs + 1,
                    correctMcqs = current.correctMcqs + if (isCorrect) 1 else 0
                )
            )
        }
    }

    fun addScheduleTask(title: String, timeLabel: String, category: String) {
        val user = currentUsername.value.ifBlank { return }
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insertScheduleTask(
                ScheduleTaskEntity(
                    username = user,
                    title = title.trim(),
                    timeLabel = timeLabel.ifBlank { "Anytime" },
                    category = category
                )
            )
        }
    }

    fun toggleTaskCompleted(id: Long, completed: Boolean) {
        viewModelScope.launch { dao.setScheduleTaskCompleted(id, completed) }
    }

    fun generateAndSaveContentIdea(niche: String) {
        val user = currentUsername.value.ifBlank { return }
        val cleanNiche = niche.trim().ifBlank { "Education" }
        val (topic, hook, hashtags) = when {
            cleanNiche.contains("Islamic", true) -> Triple(
                "3 Daily Habits for Inner Peace & Barakah",
                "Start with this 5-second morning reflection...",
                "#IslamicReminders #DailyBarakah #WAVI"
            )
            cleanNiche.contains("Tech", true) -> Triple(
                "5 Offline-First Android Tools Every Student Needs",
                "Stop wasting mobile data—try these...",
                "#TechHindi #AndroidTips #WAVI"
            )
            else -> Triple(
                "$cleanNiche: Top 5 High-Impact Strategies for 2027",
                "90% लोग यह एक गलती करते हैं — जानिए सही तरीका!",
                "#${cleanNiche.replace(" ", "")} #Growth #WAVI"
            )
        }
        viewModelScope.launch {
            dao.insertContentIdea(
                ContentIdeaEntity(
                    username = user,
                    niche = cleanNiche,
                    topic = topic,
                    hook = hook,
                    hashtags = hashtags
                )
            )
        }
    }

    fun toggleIdeaCompleted(id: Long, completed: Boolean) {
        viewModelScope.launch { dao.setContentIdeaCompleted(id, completed) }
    }

    fun saveQuickNote(title: String, body: String) {
        val user = currentUsername.value.ifBlank { return }
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            dao.insertNote(
                QuickNoteEntity(
                    username = user,
                    title = title.ifBlank { "Untitled Note" },
                    body = body,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun sendChatMessage(peerName: String, senderName: String, text: String, isMeshOffline: Boolean) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.insertMessage(
                ChatMessageEntity(
                    peerName = peerName,
                    senderName = senderName,
                    text = text.trim(),
                    isMine = true,
                    isMeshOffline = isMeshOffline,
                    sentAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }
}
