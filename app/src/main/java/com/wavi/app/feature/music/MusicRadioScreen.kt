package com.wavi.app.feature.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavi.app.ui.theme.*

private data class AudioTrack(val title: String, val artist: String, val kind: String)

private val TRACKS = listOf(
    AudioTrack("Deep Focus Lo-Fi", "WAVI Study Beats", "Offline Track"),
    AudioTrack("Morning Calm Nasheed", "Peaceful Audio", "Offline Track"),
    AudioTrack("All India Radio News FM", "Live Radio Stream", "Radio Station"),
    AudioTrack("Classical Flute Concentration", "Instrumental", "Offline Track")
)

@Composable
fun MusicRadioScreen() {
    var currentIdx by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }
    val favs = remember { mutableStateListOf<Int>() }

    val track = TRACKS[currentIdx]

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Text("Music & Radio Player", style = MaterialTheme.typography.headlineMedium)
            Text("Study Beats • Radio • Favourites", style = MaterialTheme.typography.bodyMedium)
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PetalGreen.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MehndiGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(track.kind, style = MaterialTheme.typography.labelMedium)
                    Text(track.title, style = MaterialTheme.typography.headlineMedium)
                    Text(track.artist, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { currentIdx = (currentIdx - 1 + TRACKS.size) % TRACKS.size }) { Text("Prev") }
                        Button(onClick = { isPlaying = !isPlaying }) { Text(if (isPlaying) "Pause" else "Play") }
                        OutlinedButton(onClick = { currentIdx = (currentIdx + 1) % TRACKS.size }) { Text("Next") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = shuffle, onClick = { shuffle = !shuffle }, label = { Text("Shuffle") })
                        FilterChip(selected = repeat, onClick = { repeat = !repeat }, label = { Text("Repeat") })
                        FilterChip(
                            selected = favs.contains(currentIdx),
                            onClick = {
                                if (favs.contains(currentIdx)) favs.remove(currentIdx) else favs.add(currentIdx)
                            },
                            label = { Text(if (favs.contains(currentIdx)) "Favourited" else "Favourite") }
                        )
                    }
                }
            }
        }

        itemsIndexed(TRACKS) { idx, t ->
            Surface(
                onClick = { currentIdx = idx; isPlaying = true },
                shape = RoundedCornerShape(16.dp),
                color = if (idx == currentIdx) PetalGreen.copy(alpha = 0.45f) else FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(t.title, fontWeight = FontWeight.SemiBold)
                        Text("${t.artist} • ${t.kind}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(if (idx == currentIdx && isPlaying) "Playing" else "Play", color = MehndiGreenDark)
                }
            }
        }
    }
}
