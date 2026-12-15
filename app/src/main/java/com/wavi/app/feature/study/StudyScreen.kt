package com.wavi.app.feature.study

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavi.app.core.local.StudyProfileEntity
import com.wavi.app.ui.theme.*

private data class SampleMcq(
    val question: String,
    val options: List<String>,
    val correctIdx: Int,
    val explanation: String
)

private val OFFLINE_NET_JRF_MCQS = listOf(
    SampleMcq(
        "जॉन रॉल्स के अनुसार 'अज्ञानता का आवरण' (Veil of Ignorance) किस सिद्धांत का आधार है?",
        listOf("उपयोगितावाद", "न्याय का सिद्धांत (Justice as Fairness)", "मार्क्सवाद", "अराजकतावाद"),
        1,
        "जॉन रॉल्स ने 'A Theory of Justice' (1971) में निष्पक्ष न्याय के लिए Veil of Ignorance की अवधारणा दी।"
    ),
    SampleMcq(
        "शिक्षण का कौन-सा स्तर आलोचनात्मक चिंतन और समस्या-समाधान पर केंद्रित होता है?",
        listOf("स्मृति स्तर", "अवबोध स्तर", "विमर्शी स्तर (Reflective Level)", "पूर्व-सक्रिय स्तर"),
        2,
        "हंट का विमर्शी स्तर शिक्षण उच्चतम स्तर है जो समस्या-समाधान पर केंद्रित है।"
    )
)

@Composable
fun StudyScreen(
    studyProfile: StudyProfileEntity?,
    onSaveOnboarding: (String, String, String, Int) -> Unit,
    onRecordMcq: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var course by remember { mutableStateOf("UGC NET/JRF") }
    var targetExam by remember { mutableStateOf("Political Science (Code 002)") }
    var board by remember { mutableStateOf("NTA") }
    var goalHours by remember { mutableStateOf("4") }

    var mcqIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Your Study & NET-JRF Hub", style = MaterialTheme.typography.headlineMedium)
            Text("Offline MCQs • Personalized Goals • Smart Academy Sync", style = MaterialTheme.typography.bodyMedium)
        }

        if (studyProfile == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = FrostedSurface,
                    border = BorderStroke(1.dp, FrostedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Study Onboarding", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("What's your course?") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = targetExam, onValueChange = { targetExam = it }, label = { Text("Target Exam") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = board, onValueChange = { board = it }, label = { Text("University / Board") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = goalHours, onValueChange = { goalHours = it }, label = { Text("Daily Study Goal (Hours)") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = { onSaveOnboarding(course, targetExam, board, goalHours.toIntOrNull() ?: 4) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Create Personalized Dashboard")
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PetalGreen.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MehndiGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${studyProfile.course} • ${studyProfile.targetExam}", fontWeight = FontWeight.Bold)
                        Text("Board/Univ: ${studyProfile.boardOrUniversity} • Goal: ${studyProfile.dailyGoalHours} hrs/day", style = MaterialTheme.typography.bodyMedium)
                        Text("Streak: ${studyProfile.streakDays} day(s) • Offline MCQs: ${studyProfile.correctMcqs}/${studyProfile.completedMcqs} correct", style = MaterialTheme.typography.bodyMedium)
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
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("NET-JRF Smart Academy Integration", style = MaterialTheme.typography.titleMedium)
                    Text("Access all 7 Full Combined Mock Tests (1,050 Hindi Questions), Notes & AI Teacher.", style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://imsmarthere07.github.io/net-jrf-smart-prep/"))
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Open Full NET-JRF Mock Tests")
                    }
                }
            }
        }

        item {
            val q = OFFLINE_NET_JRF_MCQS[mcqIdx % OFFLINE_NET_JRF_MCQS.size]
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Offline Quick MCQ Practice", style = MaterialTheme.typography.titleMedium)
                    Text(q.question, style = MaterialTheme.typography.bodyLarge)
                    q.options.forEachIndexed { idx, opt ->
                        OutlinedButton(
                            onClick = {
                                if (selectedOpt == null) {
                                    selectedOpt = idx
                                    onRecordMcq(idx == q.correctIdx)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(opt, color = DeepForestText)
                        }
                    }
                    if (selectedOpt != null) {
                        Text(
                            if (selectedOpt == q.correctIdx) "Correct! ${q.explanation}" else "Answer: ${q.options[q.correctIdx]}. ${q.explanation}",
                            color = if (selectedOpt == q.correctIdx) MehndiGreenDark else SoftError,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = {
                            selectedOpt = null
                            mcqIdx++
                        }) { Text("Next Question") }
                    }
                }
            }
        }
    }
}
