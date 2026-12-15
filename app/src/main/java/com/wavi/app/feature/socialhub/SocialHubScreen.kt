package com.wavi.app.feature.socialhub

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavi.app.ui.theme.*

private data class SocialShortcut(val name: String, val url: String, val note: String)

private val SOCIAL_SHORTCUTS = listOf(
    SocialShortcut("Instagram", "https://www.instagram.com/", "Official App / Browser"),
    SocialShortcut("YouTube", "https://www.youtube.com/", "Watch & Learn"),
    SocialShortcut("Chrome / Web", "https://www.google.com/", "Safe Browser"),
    SocialShortcut("WhatsApp", "https://web.whatsapp.com/", "Official Messaging"),
    SocialShortcut("Facebook", "https://www.facebook.com/", "Official Portal"),
    SocialShortcut("X (Twitter)", "https://x.com/", "News & Updates"),
    SocialShortcut("LinkedIn", "https://www.linkedin.com/", "Career Network")
)

@Composable
fun SocialHubScreen() {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Social Hub", style = MaterialTheme.typography.headlineMedium)
        Text("Opens official apps & secure browser (zero third-party credential harvesting).", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(SOCIAL_SHORTCUTS) { item ->
                Surface(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.url)))
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = FrostedSurface,
                    border = BorderStroke(1.dp, FrostedBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.name, fontWeight = FontWeight.Bold)
                        Text(item.note, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
