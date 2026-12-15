package com.wavi.app.feature.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavi.app.core.local.ScheduleTaskEntity
import com.wavi.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun ScheduleScreen(
    tasks: List<ScheduleTaskEntity>,
    onAddTask: (String, String, String) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var timeLabel by remember { mutableStateOf("8:00 PM") }
    var category by remember { mutableStateOf("Study") }

    var pomodoroSeconds by remember { mutableIntStateOf(25 * 60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && pomodoroSeconds > 0) {
            delay(1000)
            pomodoroSeconds--
        }
        if (pomodoroSeconds == 0) timerRunning = false
    }

    val mins = pomodoroSeconds / 60
    val secs = pomodoroSeconds % 60

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("My Schedule & Pomodoro", style = MaterialTheme.typography.headlineMedium)
            Text("Daily Routine • Focus Timer • Study Alarms", style = MaterialTheme.typography.bodyMedium)
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PetalGreen.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MehndiGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pomodoro Focus Timer", style = MaterialTheme.typography.titleMedium)
                    Text(String.format("%02d:%02d", mins, secs), style = MaterialTheme.typography.headlineLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { timerRunning = !timerRunning }, shape = RoundedCornerShape(12.dp)) {
                            Text(if (timerRunning) "Pause" else "Start 25m Focus")
                        }
                        OutlinedButton(onClick = {
                            timerRunning = false
                            pomodoroSeconds = 25 * 60
                        }, shape = RoundedCornerShape(12.dp)) {
                            Text("Reset")
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Activity / Alarm", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Activity (e.g. Study Polity, Create Reel)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = timeLabel, onValueChange = { timeLabel = it }, label = { Text("Time") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            onAddTask(title, timeLabel, category)
                            title = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Save to Schedule")
                    }
                }
            }
        }

        items(tasks) { t ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.title, fontWeight = FontWeight.SemiBold)
                        Text("${t.timeLabel} • ${t.category}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Checkbox(checked = t.isCompleted, onCheckedChange = { onToggleTask(t.id, it) })
                }
            }
        }
    }
}
