package com.wavi.app.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wavi.app.core.local.LoginHistoryEntity
import com.wavi.app.core.local.UserProfileEntity
import com.wavi.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WaviModuleCard(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val phaseTag: String
)

private val WAVI_MODULES = listOf(
    WaviModuleCard("Social Hub", "Instagram, YouTube, Chrome", Icons.Rounded.Public, "Phase 4"),
    WaviModuleCard("Your Study", "Courses, NET-JRF, Notes", Icons.Rounded.MenuBook, "Phase 2"),
    WaviModuleCard("Content Studio", "Niche & AI Ideas", Icons.Rounded.AutoAwesome, "Phase 2"),
    WaviModuleCard("Messages", "Private E2E Chats", Icons.Rounded.ChatBubble, "Phase 3"),
    WaviModuleCard("My Schedule", "Tasks, Alarms, Calendar", Icons.Rounded.Schedule, "Phase 2"),
    WaviModuleCard("Queen AI", "Personal AI Assistant", Icons.Rounded.Psychology, "Phase 2"),
    WaviModuleCard("Music & Radio", "Player & Radio", Icons.Rounded.MusicNote, "Phase 4"),
    WaviModuleCard("WAVI Calls", "Internet & Offline Mesh", Icons.Rounded.Call, "Phase 3/5"),
    WaviModuleCard("Explore People", "Find WAVI Users", Icons.Rounded.Explore, "Phase 3"),
    WaviModuleCard("Utilities", "Calculator, Scanner, Tools", Icons.Rounded.Build, "Phase 4")
)

@Composable
fun MainDashboardScreen(
    user: UserProfileEntity,
    loginHistory: List<LoginHistoryEntity>,
    recoveryCodeBanner: String?,
    onDismissRecoveryBanner: () -> Unit,
    onLogout: (Boolean) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedModuleMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = CreamBackground,
        bottomBar = {
            NavigationBar(containerColor = FrostedSurface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Explore, contentDescription = "Explore") },
                    label = { Text("Explore") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Psychology, contentDescription = "AI") },
                    label = { Text("AI") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (!recoveryCodeBanner.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PetalGreen,
                    border = BorderStroke(1.dp, MehndiGreen),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Save Your Recovery Code", fontWeight = FontWeight.Bold)
                            Text("Code: $recoveryCodeBanner (shown once)", style = MaterialTheme.typography.bodyMedium)
                        }
                        TextButton(onClick = onDismissRecoveryBanner) { Text("Saved") }
                    }
                }
            }

            if (!selectedModuleMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FrostedSurface,
                    border = BorderStroke(1.dp, FrostedBorder),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedModuleMsg!!, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = { selectedModuleMsg = null }) { Text("OK") }
                    }
                }
            }

            when (selectedTab) {
                0 -> HomeGridContent(user = user, onModuleClick = { mod ->
                    selectedModuleMsg = "${mod.title} is scheduled for ${mod.phaseTag} on top of this Phase 1 Foundation."
                })
                1 -> PlaceholderTab("Explore WAVI Community", "Opt-in user directory & privacy-first discovery coming in Phase 3.")
                2 -> PlaceholderTab("Queen AI", "Offline + Cloud AI Study & Schedule Assistant coming in Phase 2.")
                3 -> ProfileTab(user = user, loginHistory = loginHistory, onLogout = onLogout)
            }
        }
    }
}

@Composable
private fun HomeGridContent(
    user: UserProfileEntity,
    onModuleClick: (WaviModuleCard) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Namaste, ${user.profileName}", style = MaterialTheme.typography.headlineMedium)
        Text("WAVI Ecosystem • Offline-First Foundation", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(WAVI_MODULES) { item ->
                Surface(
                    onClick = { onModuleClick(item) },
                    shape = RoundedCornerShape(22.dp),
                    color = FrostedSurface,
                    border = BorderStroke(1.dp, FrostedBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PetalGreen.copy(alpha = 0.7f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(item.icon, contentDescription = item.title, tint = MehndiGreenDark)
                            }
                        }
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.subtitle, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderTab(title: String, description: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = FrostedSurface,
            border = BorderStroke(1.dp, FrostedBorder),
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Text(description, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ProfileTab(
    user: UserProfileEntity,
    loginHistory: List<LoginHistoryEntity>,
    onLogout: (Boolean) -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(user.profileName, style = MaterialTheme.typography.headlineMedium)
                    Text("@${user.username}", style = MaterialTheme.typography.bodyMedium)
                    Text("WAVI Device ID: ${user.deviceId}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onLogout(false) }, shape = RoundedCornerShape(12.dp)) {
                            Text("Logout")
                        }
                        OutlinedButton(onClick = { onLogout(true) }, shape = RoundedCornerShape(12.dp)) {
                            Text("Logout All Devices")
                        }
                    }
                }
            }
        }
        item {
            Text("Login History", style = MaterialTheme.typography.titleMedium)
        }
        items(loginHistory) { entry ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(formatter.format(Date(entry.loginAtEpochMs)), style = MaterialTheme.typography.bodyLarge)
                        Text("Device: ${entry.deviceId.take(13)}...", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        if (entry.isActive) "Active" else "Ended",
                        color = if (entry.isActive) MehndiGreenDark else MutedSageText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
