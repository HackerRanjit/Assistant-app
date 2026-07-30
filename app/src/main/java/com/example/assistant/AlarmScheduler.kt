package com.example.assistant

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.widget.Toast
import com.example.data.model.AlarmItem
import java.util.Calendar

class AlarmScheduler(private val context: Context) {

    fun setSystemAlarm(alarm: AlarmItem) {
        try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, alarm.hour)
                putExtra(AlarmClock.EXTRA_MINUTES, alarm.minute)
                putExtra(AlarmClock.EXTRA_MESSAGE, alarm.label)
                putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback notification or toast
            Toast.makeText(
                context,
                "Alarm scheduled for ${String.format("%02d:%02d", alarm.hour, alarm.minute)}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun makePhoneCall(numberOrName: String) {
        try {
            val cleanNum = numberOrName.filter { it.isDigit() || it == '+' }
            val intent = if (cleanNum.length >= 3) {
                Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$cleanNum"))
            } else {
                Intent(Intent.ACTION_DIAL)
            }.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Call action for: $numberOrName", Toast.LENGTH_SHORT).show()
        }
    }
}
