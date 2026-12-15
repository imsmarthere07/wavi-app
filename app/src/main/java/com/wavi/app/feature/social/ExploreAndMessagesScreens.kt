package com.wavi.app.feature.social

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
import com.wavi.app.core.local.ChatMessageEntity
import com.wavi.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WaviDirectoryUser(val username: String, val name: String, val bio: String)

private val SAMPLE_DIRECTORY = listOf(
    WaviDirectoryUser("aarav_netjrf", "Aarav Sharma", "UGC NET Political Science • Delhi"),
    WaviDirectoryUser("sana_edu", "Sana Khan", "Creator & BPSC Aspirant • Patna"),
    WaviDirectoryUser("rahul_tech", "Rahul Verma", "Android & AI Builder • Lucknow")
)

@Composable
fun ExploreScreen(
    onOpenChatWith: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var discoverable by remember { mutableStateOf(false) }
    val blocked = remember { mutableStateListOf<String>() }
    val connected = remember { mutableStateListOf<String>() }

    val filtered = SAMPLE_DIRECTORY.filter {
        !blocked.contains(it.username) &&
            (query.isBlank() || it.username.contains(query, true) || it.name.contains(query, true))
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Text("Explore WAVI Community", style = MaterialTheme.typography.headlineMedium)
            Text("Privacy-First Discovery (Opt-in Only)", style = MaterialTheme.typography.bodyMedium)
        }
        item {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Allow others to find my profile", fontWeight = FontWeight.SemiBold)
                        Text(if (discoverable) "Discoverable (Opt-in)" else "Private (Default)", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = discoverable, onCheckedChange = { discoverable = it })
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search by username or name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered) { person ->
            val isFriend = connected.contains(person.username)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${person.name} (@${person.username})", fontWeight = FontWeight.Bold)
                    Text(person.bio, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { if (!isFriend) connected.add(person.username) }, shape = RoundedCornerShape(12.dp)) {
                            Text(if (isFriend) "Connected" else "Add Friend")
                        }
                        OutlinedButton(onClick = { onOpenChatWith(person.name) }, shape = RoundedCornerShape(12.dp)) {
                            Text("Message")
                        }
                        TextButton(onClick = { blocked.add(person.username) }) {
                            Text("Block", color = SoftError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessagesScreen(
    activePeer: String,
    senderName: String,
    messages: List<ChatMessageEntity>,
    onSelectPeer: (String) -> Unit,
    onSendMessage: (String, String, String, Boolean) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var meshMode by remember { mutableStateOf(false) }
    val peers = listOf("WAVI Study Group", "Aarav Sharma", "Sana Khan")
    val fmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("WAVI Messages", style = MaterialTheme.typography.headlineMedium)
        Text(
            if (meshMode) "Mode: Offline Nearby Mesh (Store & Forward)" else "Mode: End-to-End Encrypted Cloud Chat",
            style = MaterialTheme.typography.bodyMedium,
            color = MehndiGreenDark
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            peers.forEach { p ->
                FilterChip(selected = activePeer == p, onClick = { onSelectPeer(p) }, label = { Text(p) })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = meshMode, onCheckedChange = { meshMode = it })
            Text("Send via Offline Mesh Queue", style = MaterialTheme.typography.bodyMedium)
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (msg.isMine) PetalGreen else FrostedSurface,
                    border = BorderStroke(1.dp, FrostedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "${msg.senderName} • ${fmt.format(Date(msg.sentAtEpochMs))} ${if (msg.isMeshOffline) "• Mesh" else "• E2E ✓✓"}",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(msg.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Type message...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    onSendMessage(activePeer, senderName, draft, meshMode)
                    draft = ""
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(54.dp)
            ) {
                Text("Send")
            }
        }
    }
}
