package com.example.data.repository

import com.example.data.local.AlarmDao
import com.example.data.local.AssistantLogDao
import com.example.data.local.ContactDao
import com.example.data.local.NoteDao
import com.example.data.local.ReminderDao
import com.example.data.model.AlarmItem
import com.example.data.model.AssistantLog
import com.example.data.model.ContactItem
import com.example.data.model.Note
import com.example.data.model.Reminder
import kotlinx.coroutines.flow.Flow

class AssistantRepository(
    private val noteDao: NoteDao,
    private val reminderDao: ReminderDao,
    private val alarmDao: AlarmDao,
    private val contactDao: ContactDao,
    private val assistantLogDao: AssistantLogDao
) {
    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    val allReminders: Flow<List<Reminder>> = reminderDao.getAllReminders()
    val allAlarms: Flow<List<AlarmItem>> = alarmDao.getAllAlarms()
    val allContacts: Flow<List<ContactItem>> = contactDao.getAllContacts()
    val allLogs: Flow<List<AssistantLog>> = assistantLogDao.getAllLogs()

    suspend fun addNote(note: Note): Long = noteDao.insertNote(note)
    suspend fun updateNote(note: Note) = noteDao.updateNote(note)
    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)
    suspend fun deleteNoteById(id: Long) = noteDao.deleteNoteById(id)

    suspend fun addReminder(reminder: Reminder): Long = reminderDao.insertReminder(reminder)
    suspend fun updateReminder(reminder: Reminder) = reminderDao.updateReminder(reminder)
    suspend fun deleteReminder(reminder: Reminder) = reminderDao.deleteReminder(reminder)

    suspend fun addAlarm(alarm: AlarmItem): Long = alarmDao.insertAlarm(alarm)
    suspend fun updateAlarm(alarm: AlarmItem) = alarmDao.updateAlarm(alarm)
    suspend fun deleteAlarm(alarm: AlarmItem) = alarmDao.deleteAlarm(alarm)

    suspend fun addContact(contact: ContactItem): Long = contactDao.insertContact(contact)
    suspend fun updateContact(contact: ContactItem) = contactDao.updateContact(contact)
    suspend fun deleteContact(contact: ContactItem) = contactDao.deleteContact(contact)
    suspend fun findContactByName(name: String): ContactItem? = contactDao.findContactByName(name)

    suspend fun addLog(log: AssistantLog): Long = assistantLogDao.insertLog(log)
    suspend fun clearLogs() = assistantLogDao.clearLogs()

    suspend fun seedDefaultsIfEmpty() {
        // Seed initial contacts if database is fresh
        val contacts = listOf(
            ContactItem(name = "Mom", phoneNumber = "9876543210", relation = "Family", isFavorite = true),
            ContactItem(name = "Dad", phoneNumber = "9876543211", relation = "Family", isFavorite = true),
            ContactItem(name = "Rahul", phoneNumber = "9876543212", relation = "Friend", isFavorite = false),
            ContactItem(name = "Doctor", phoneNumber = "102", relation = "Emergency", isFavorite = true)
        )
        for (c in contacts) {
            val existing = contactDao.findContactByName(c.name)
            if (existing == null) {
                contactDao.insertContact(c)
            }
        }
    }
}
