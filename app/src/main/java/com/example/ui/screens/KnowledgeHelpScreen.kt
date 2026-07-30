package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AssistantViewModel
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DarkBg
import com.example.ui.theme.PrimaryCyan
import com.example.ui.theme.SecondaryPurple
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class FeatureGuide(
    val title: String,
    val description: String,
    val examples: List<String>,
    val icon: ImageVector
)

@Composable
fun KnowledgeHelpScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier
) {
    val guides = listOf(
        FeatureGuide(
            title = "1. Voice Alarms (अलार्म लगाना)",
            description = "Speak to set exact system alarms instantly.",
            examples = listOf("7 baje ka alarm lagao", "Set alarm 6:30 AM", "Subah 8 baje uthao"),
            icon = Icons.Default.Alarm
        ),
        FeatureGuide(
            title = "2. Voice Notes (नोट्स लिखना)",
            description = "Create and record notes out loud or via typing.",
            examples = listOf("Note likho milk and bread kharidna hai", "Save note meeting at 4 PM", "Note banao grocery list"),
            icon = Icons.Default.Description
        ),
        FeatureGuide(
            title = "3. Reminders (याददाश्त रिमाइंडर)",
            description = "Schedule reminders and keep track of pending tasks.",
            examples = listOf("Reminder lagao doctor appointment tomorrow at 5 PM", "Remind me at 8 PM to take medicine"),
            icon = Icons.Default.Notifications
        ),
        FeatureGuide(
            title = "4. Call Management (कॉल मिलाना)",
            description = "Voice search contacts and dial numbers hands-free.",
            examples = listOf("Call Mom", "Rahul ko phone lagao", "Dial 9876543210"),
            icon = Icons.Default.Call
        ),
        FeatureGuide(
            title = "5. Offline Q&A & Trivia (सवाल-जवाब)",
            description = "Get instant answers to general knowledge, capitals, PM, science & facts.",
            examples = listOf("Bharat ki rajdhani kya hai?", "Capital of India", "Water formula kya hota hai?"),
            icon = Icons.Default.Help
        ),
        FeatureGuide(
            title = "6. Math & Calculation Solver (गणित हिसाब)",
            description = "Calculate percentages, additions, multiplications in speech or text.",
            examples = listOf("15 percent of 1200", "25 + 78", "5000 ka 20 percent"),
            icon = Icons.Default.Calculate
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp)
    ) {
        Text(
            text = "Assistant Voice Guide",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Full Offline Voice Command Capabilities",
            fontSize = 12.sp,
            color = PrimaryCyan
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Offline Status Badge
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PrimaryCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.OfflineBolt,
                    contentDescription = "Offline Mode",
                    tint = PrimaryCyan
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "100% Offline Mode Active",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "All voice commands, alarms, notes, math & questions work without internet!",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(guides) { guide ->
                GuideCard(guide = guide)
            }
        }
    }
}

@Composable
fun GuideCard(guide: FeatureGuide) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = guide.icon,
                    contentDescription = guide.title,
                    tint = PrimaryCyan
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = guide.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = guide.description,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBg, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Example",
                        tint = SecondaryPurple,
                        modifier = Modifier.height(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Try saying / Bolen:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SecondaryPurple
                    )
                }
                guide.examples.forEach { ex ->
                    Text(
                        text = "• \"$ex\"",
                        fontSize = 12.sp,
                        color = PrimaryCyan,
                        modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                    )
                }
            }
        }
    }
}
