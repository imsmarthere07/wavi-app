package com.wavi.app.feature.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavi.app.core.local.ScheduleTaskEntity
import com.wavi.app.core.local.StudyProfileEntity
import com.wavi.app.ui.theme.*

data class QueenMessage(val fromUser: Boolean, val text: String)

@Composable
fun QueenAiScreen(
    profileName: String,
    studyProfile: StudyProfileEntity?,
    tasks: List<ScheduleTaskEntity>
) {
    var prompt by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            QueenMessage(
                false,
                "Namaste $profileName! Main Queen AI hoon (Offline + Smart Mode). Mujhse study plan, exam revision, ya content ideas ke baare mein poochiye."
            )
        )
    }

    fun replyTo(query: String) {
        val q = query.trim()
        if (q.isBlank()) return
        messages.add(QueenMessage(true, q))
        val pendingTasks = tasks.count { !it.isCompleted }
        val reply = when {
            q.contains("exam", true) || q.contains("padhna", true) || q.contains("study", true) -> {
                val target = studyProfile?.targetExam ?: "UGC NET/JRF Political Science"
                "Aapke $target goal ke hisaab se:\n1) Aaj 25-min Pomodoro ke 2 slots Paper 1 (Teaching + DI) ko dein.\n2) Paper 2 ke 30 MCQs solve karein aur galat answers note karein.\n3) Schedule mein abhi $pendingTasks pending tasks hain."
            }
            q.contains("reel", true) || q.contains("content", true) || q.contains("video", true) ->
                "Content Studio tip: Aaj 45-second educational hook banayein — 'Exam ke last 30 din mein ye 3 galtiyan mat karein' — aur My Schedule mein 9:00 PM slot lock karein."
            else ->
                "Samajh gayi! Aapke paas abhi $pendingTasks pending tasks hain${studyProfile?.let { " aur aapka ${it.course} goal (${it.dailyGoalHours} hrs/day) active hai" } ?: ""}. Aap chahein toh 'Kal mera exam hai, mujhe kya padhna chahiye?' pooch sakte hain."
        }
        messages.add(QueenMessage(false, reply))
        prompt = ""
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Queen AI", style = MaterialTheme.typography.headlineMedium)
        Text("On-Device Offline Intelligence • Zero-Cost Core Mode", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { m ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (m.fromUser) PetalGreen else FrostedSurface,
                    border = BorderStroke(1.dp, FrostedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(if (m.fromUser) profileName else "Queen AI", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(m.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text("Ask Queen AI...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { replyTo(prompt) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(54.dp)
            ) {
                Text("Send")
            }
        }
    }
}
