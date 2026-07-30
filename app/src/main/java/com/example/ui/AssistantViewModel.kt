package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.assistant.AlarmScheduler
import com.example.assistant.CommandParser
import com.example.assistant.CommandResult
import com.example.assistant.VoiceManager
import com.example.data.local.AppDatabase
import com.example.data.model.AlarmItem
import com.example.data.model.AssistantLog
import com.example.data.model.ContactItem
import com.example.data.model.Note
import com.example.data.model.Reminder
import com.example.data.repository.AssistantRepository
import com.example.ui.components.AppNavDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = AssistantRepository(
        noteDao = db.noteDao(),
        reminderDao = db.reminderDao(),
        alarmDao = db.alarmDao(),
        contactDao = db.contactDao(),
        assistantLogDao = db.assistantLogDao()
    )

    private val alarmScheduler = AlarmScheduler(application)
    val voiceManager = VoiceManager(application)

    // Navigation State
    private val _currentDestination = MutableStateFlow(AppNavDestination.ASSISTANT)
    val currentDestination: StateFlow<AppNavDestination> = _currentDestination.asStateFlow()

    // Database Flows
    val notes: StateFlow<List<Note>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reminders: StateFlow<List<Reminder>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alarms: StateFlow<List<AlarmItem>> = repository.allAlarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactItem>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<AssistantLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Status & Feedback
    private val _statusText = MutableStateFlow("Namaste! Bolen main aapki kya madad karoon?")
    val statusText: StateFlow<String> = _statusText.asStateFlow()

    private val _speechReadoutEnabled = MutableStateFlow(true)
    val speechReadoutEnabled: StateFlow<Boolean> = _speechReadoutEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDefaultsIfEmpty()
        }

        voiceManager.onResultListener = { query ->
            processVoiceQuery(query)
        }

        voiceManager.onErrorListener = { error ->
            _statusText.value = error
        }
    }

    fun navigateTo(destination: AppNavDestination) {
        _currentDestination.value = destination
    }

    fun toggleSpeechReadout() {
        _speechReadoutEnabled.value = !_speechReadoutEnabled.value
        if (!_speechReadoutEnabled.value) {
            voiceManager.stopSpeaking()
        }
    }

    fun startListening() {
        voiceManager.startListening()
    }

    fun stopListening() {
        voiceManager.stopListening()
    }

    fun processVoiceQuery(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _statusText.value = "Samajh raha hoon: '$query'..."

            val result = CommandParser.parseCommand(query)
            when (result) {
                is CommandResult.AlarmCommand -> {
                    val newAlarm = AlarmItem(hour = result.hour, minute = result.minute, label = result.label)
                    repository.addAlarm(newAlarm)
                    alarmScheduler.setSystemAlarm(newAlarm)
                    repository.addLog(AssistantLog(userQuery = query, assistantResponse = result.speakMessage, actionType = "ALARM"))
                    speakAndStatus(result.speakMessage)
                }

                is CommandResult.NoteCommand -> {
                    val newNote = Note(title = result.title, content = result.content, isVoiceCreated = true)
                    repository.addNote(newNote)
                    repository.addLog(AssistantLog(userQuery = query, assistantResponse = result.speakMessage, actionType = "NOTE"))
                    speakAndStatus(result.speakMessage)
                }

                is CommandResult.ReminderCommand -> {
                    val newReminder = Reminder(title = result.title, dateTimeMillis = result.dateTimeMillis)
                    repository.addReminder(newReminder)
                    repository.addLog(AssistantLog(userQuery = query, assistantResponse = result.speakMessage, actionType = "REMINDER"))
                    speakAndStatus(result.speakMessage)
                }

                is CommandResult.CallCommand -> {
                    val matchContact = repository.findContactByName(result.contactNameOrNumber)
                    val num = matchContact?.phoneNumber ?: result.contactNameOrNumber
                    alarmScheduler.makePhoneCall(num)
                    repository.addLog(AssistantLog(userQuery = query, assistantResponse = result.speakMessage, actionType = "CALL"))
                    speakAndStatus(result.speakMessage)
                }

                is CommandResult.KnowledgeCommand -> {
                    repository.addLog(AssistantLog(userQuery = query, assistantResponse = result.answer, actionType = "QNA"))
                    speakAndStatus(result.answer)
                }
            }
        }
    }

    private fun speakAndStatus(message: String) {
        _statusText.value = message
        if (_speechReadoutEnabled.value) {
            voiceManager.speak(message)
        }
    }

    // CRUD Handlers
    fun createNote(title: String, content: String, category: String) {
        viewModelScope.launch {
            repository.addNote(Note(title = title, content = content, category = category))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun createReminder(title: String, timeMillis: Long, category: String) {
        viewModelScope.launch {
            repository.addReminder(Reminder(title = title, dateTimeMillis = timeMillis, category = category))
        }
    }

    fun toggleReminderCompleted(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder.copy(isCompleted = !reminder.isCompleted))
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun createAlarm(hour: Int, minute: Int, label: String) {
        viewModelScope.launch {
            val alarm = AlarmItem(hour = hour, minute = minute, label = label)
            repository.addAlarm(alarm)
            alarmScheduler.setSystemAlarm(alarm)
        }
    }

    fun toggleAlarmEnabled(alarm: AlarmItem) {
        viewModelScope.launch {
            repository.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }

    fun deleteAlarm(alarm: AlarmItem) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
        }
    }

    fun createContact(name: String, number: String, relation: String) {
        viewModelScope.launch {
            repository.addContact(ContactItem(name = name, phoneNumber = number, relation = relation))
        }
    }

    fun deleteContact(contact: ContactItem) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }

    fun dialContact(contact: ContactItem) {
        alarmScheduler.makePhoneCall(contact.phoneNumber)
    }

    fun speakText(text: String) {
        if (_speechReadoutEnabled.value) {
            voiceManager.speak(text)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearLogs()
            _statusText.value = "History cleared!"
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.destroy()
    }
}
