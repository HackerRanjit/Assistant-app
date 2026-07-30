package com.example.assistant

import java.util.Calendar
import java.util.Locale

sealed class CommandResult {
    data class AlarmCommand(val hour: Int, val minute: Int, val label: String, val speakMessage: String) : CommandResult()
    data class NoteCommand(val title: String, val content: String, val speakMessage: String) : CommandResult()
    data class ReminderCommand(val title: String, val dateTimeMillis: Long, val speakMessage: String) : CommandResult()
    data class CallCommand(val contactNameOrNumber: String, val speakMessage: String) : CommandResult()
    data class KnowledgeCommand(val query: String, val answer: String, val speakMessage: String) : CommandResult()
}

object CommandParser {

    fun parseCommand(input: String): CommandResult {
        val raw = input.trim()
        val text = raw.lowercase(Locale.getDefault())

        // 1. Alarm Detection
        if (text.contains("alarm") || text.contains("shubah") || text.contains("subah") || text.contains("baje uthao")) {
            val (hour, minute, label) = extractTimeFromText(text)
            val formatStr = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
            val msg = "Ji, $formatStr baje ka alarm set kar diya gaya hai!"
            return CommandResult.AlarmCommand(hour, minute, label, msg)
        }

        // 2. Note Detection
        if (text.contains("note") || text.contains("likho") || text.contains("save note") || text.contains("banao note")) {
            var content = raw
            // Clean command triggers
            val triggers = listOf("note likho", "note banao", "note save karo", "save note", "note:", "note")
            for (t in triggers) {
                if (content.lowercase().startsWith(t)) {
                    content = content.substring(t.length).trim()
                    break
                }
            }
            if (content.isBlank()) content = "Voice Note on ${Calendar.getInstance().time}"
            val title = if (content.length > 25) content.substring(0, 25) + "..." else content
            val msg = "Aapka note save ho gaya hai: '$title'"
            return CommandResult.NoteCommand(title, content, msg)
        }

        // 3. Reminder Detection
        if (text.contains("reminder") || text.contains("yaddasht") || text.contains("remind me") || text.contains("yaad dilana") || text.contains("yaad dila")) {
            var reminderText = raw
            val triggers = listOf("reminder lagao", "reminder set karo", "remind me to", "remind me", "reminder:", "reminder")
            for (t in triggers) {
                if (reminderText.lowercase().startsWith(t)) {
                    reminderText = reminderText.substring(t.length).trim()
                    break
                }
            }
            if (reminderText.isBlank()) reminderText = "General Reminder"

            val targetTime = Calendar.getInstance().apply {
                add(Calendar.HOUR_OF_DAY, 2) // Default reminder 2 hours from now if unspecified
            }.timeInMillis

            val msg = "Ji, '$reminderText' ka reminder set ho gaya hai!"
            return CommandResult.ReminderCommand(reminderText, targetTime, msg)
        }

        // 4. Call Management Detection
        if (text.contains("call") || text.contains("dial") || text.contains("phone karo") || text.contains("ko phone lagao") || text.contains("ko call karo")) {
            var nameOrNumber = raw
            val triggers = listOf("call karo", "phone lagao", "call", "dial", "ko call karo", "ko phone lagao")
            for (t in triggers) {
                if (nameOrNumber.lowercase().contains(t)) {
                    nameOrNumber = nameOrNumber.lowercase().replace(t, "").trim()
                }
            }
            if (nameOrNumber.isBlank()) nameOrNumber = "Mom"
            val msg = "Ji, $nameOrNumber ko call milaya ja raha hai..."
            return CommandResult.CallCommand(nameOrNumber, msg)
        }

        // 5. Offline Knowledge & Questions
        val answer = OfflineKnowledgeEngine.answerQuery(raw)
        return CommandResult.KnowledgeCommand(raw, answer, answer)
    }

    private fun extractTimeFromText(text: String): Triple<Int, Int, String> {
        val cal = Calendar.getInstance()
        var hour = cal.get(Calendar.HOUR_OF_DAY)
        var minute = 0
        var label = "Alarm"

        val isPM = text.contains("pm") || text.contains("shaam") || text.contains("raat") || text.contains("dopahar")
        val isAM = text.contains("am") || text.contains("subah") || text.contains("subha")

        // Match patterns like "7 30", "7:30", "7 baje"
        val timeRegex = Regex("(\\d{1,2})[:\\s]*(\\d{2})?")
        val match = timeRegex.find(text)
        if (match != null) {
            val parsedHour = match.groupValues[1].toIntOrNull() ?: 7
            val parsedMin = match.groupValues[2].toIntOrNull() ?: 0

            hour = parsedHour
            minute = parsedMin

            if (isPM && hour < 12) hour += 12
            if (isAM && hour == 12) hour = 0
        } else {
            // Default 7 AM if no number found
            hour = 7
            minute = 0
        }

        return Triple(hour, minute, label)
    }
}
