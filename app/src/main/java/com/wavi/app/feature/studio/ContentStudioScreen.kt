package com.wavi.app.feature.studio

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
import com.wavi.app.core.local.ContentIdeaEntity
import com.wavi.app.ui.theme.*

private val PRESET_NICHES = listOf("Education", "Islamic Content", "Technology", "Motivation", "Finance", "Personal Branding")

@Composable
fun ContentStudioScreen(
    ideas: List<ContentIdeaEntity>,
    onGenerateIdea: (String) -> Unit,
    onToggleDone: (Long, Boolean) -> Unit
) {
    var niche by remember { mutableStateOf("Education") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Content Creation Studio", style = MaterialTheme.typography.headlineMedium)
            Text("AI Niche Ideas • Hooks • Hashtags • Content Calendar", style = MaterialTheme.typography.bodyMedium)
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = niche,
                        onValueChange = { niche = it },
                        label = { Text("Your Niche") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        PRESET_NICHES.take(3).forEach { tag ->
                            FilterChip(selected = niche == tag, onClick = { niche = tag }, label = { Text(tag) })
                        }
                    }
                    Button(
                        onClick = { onGenerateIdea(niche) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Generate Topic, Hook & Hashtags")
                    }
                }
            }
        }

        items(ideas) { idea ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${idea.niche} • ${idea.topic}", fontWeight = FontWeight.SemiBold)
                        Text("Hook: ${idea.hook}", style = MaterialTheme.typography.bodyMedium)
                        Text(idea.hashtags, style = MaterialTheme.typography.labelMedium, color = MehndiGreenDark)
                    }
                    Checkbox(
                        checked = idea.isCompleted,
                        onCheckedChange = { onToggleDone(idea.id, it) }
                    )
                }
            }
        }
    }
}
