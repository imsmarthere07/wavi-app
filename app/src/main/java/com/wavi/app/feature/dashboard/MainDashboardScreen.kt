package com.wavi.app.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wavi.app.core.data.WaviEcosystemViewModel
import com.wavi.app.core.local.LoginHistoryEntity
import com.wavi.app.core.local.UserProfileEntity
import com.wavi.app.feature.ai.QueenAiScreen
import com.wavi.app.feature.calls.CallsAndMeshScreen
import com.wavi.app.feature.music.MusicRadioScreen
import com.wavi.app.feature.schedule.ScheduleScreen
import com.wavi.app.feature.social.ExploreScreen
import com.wavi.app.feature.social.MessagesScreen
import com.wavi.app.feature.socialhub.SocialHubScreen
import com.wavi.app.feature.studio.ContentStudioScreen
import com.wavi.app.feature.study.StudyScreen
import com.wavi.app.feature.utilities.UtilitiesScreen
import com.wavi.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class WaviRoute {
    HOME_GRID,
    SOCIAL_HUB,
    STUDY,
    CONTENT_STUDIO,
    MESSAGES,
    SCHEDULE,
    QUEEN_AI,
    MUSIC_RADIO,
    CALLS_MESH,
    EXPLORE,
    UTILITIES
}

data class WaviModuleCard(
    val route: WaviRoute,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val WAVI_MODULES = listOf(
    WaviModuleCard(WaviRoute.SOCIAL_HUB, "Social Hub", "Instagram, YouTube, Chrome", Icons.Rounded.Public),
    WaviModuleCard(WaviRoute.STUDY, "Your Study", "Courses, NET-JRF, MCQs", Icons.Rounded.MenuBook),
    WaviModuleCard(WaviRoute.CONTENT_STUDIO, "Content Studio", "Niche & AI Ideas", Icons.Rounded.AutoAwesome),
    WaviModuleCard(WaviRoute.MESSAGES, "Messages", "E2E & Mesh Chats", Icons.Rounded.ChatBubble),
    WaviModuleCard(WaviRoute.SCHEDULE, "My Schedule", "Tasks, Alarms, Pomodoro", Icons.Rounded.Schedule),
    WaviModuleCard(WaviRoute.QUEEN_AI, "Queen AI", "Personal AI Assistant", Icons.Rounded.Psychology),
    WaviModuleCard(WaviRoute.MUSIC_RADIO, "Music & Radio", "Player & Radio", Icons.Rounded.MusicNote),
    WaviModuleCard(WaviRoute.CALLS_MESH, "WAVI Calls", "Online & Offline Mesh", Icons.Rounded.Call),
    WaviModuleCard(WaviRoute.EXPLORE, "Explore People", "Find WAVI Users", Icons.Rounded.Explore),
    WaviModuleCard(WaviRoute.UTILITIES, "Utilities", "Calculator, Notes, Tools", Icons.Rounded.Build)
)

@Composable
fun MainDashboardScreen(
    user: UserProfileEntity,
    loginHistory: List<LoginHistoryEntity>,
    recoveryCodeBanner: String?,
    onDismissRecoveryBanner: () -> Unit,
    onLogout: (Boolean) -> Unit,
    ecoVm: WaviEcosystemViewModel = hiltViewModel()
) {
    LaunchedEffect(user.username) {
        ecoVm.bindUser(user.username)
    }

    val studyProfile by ecoVm.studyProfile.collectAsState()
    val scheduleTasks by ecoVm.scheduleTasks.collectAsState()
    val contentIdeas by ecoVm.contentIdeas.collectAsState()
    val quickNotes by ecoVm.quickNotes.collectAsState()
    val chatMessages by ecoVm.chatMessages.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeModule by remember { mutableStateOf(WaviRoute.HOME_GRID) }
    var activePeer by remember { mutableStateOf("WAVI Study Group") }

    Scaffold(
        containerColor = CreamBackground,
        bottomBar = {
            NavigationBar(containerColor = FrostedSurface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; activeModule = WaviRoute.HOME_GRID },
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

            when (selectedTab) {
                0 -> {
                    if (activeModule != WaviRoute.HOME_GRID) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            IconButton(onClick = { activeModule = WaviRoute.HOME_GRID }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Dashboard")
                            }
                            Text("Back to WAVI Home", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    when (activeModule) {
                        WaviRoute.HOME_GRID -> HomeGridContent(user = user, onModuleClick = { activeModule = it.route })
                        WaviRoute.SOCIAL_HUB -> SocialHubScreen()
                        WaviRoute.STUDY -> StudyScreen(
                            studyProfile = studyProfile,
                            onSaveOnboarding = ecoVm::saveStudyOnboarding,
                            onRecordMcq = ecoVm::recordMcqAttempt
                        )
                        WaviRoute.CONTENT_STUDIO -> ContentStudioScreen(
                            ideas = contentIdeas,
                            onGenerateIdea = ecoVm::generateAndSaveContentIdea,
                            onToggleDone = ecoVm::toggleIdeaCompleted
                        )
                        WaviRoute.MESSAGES -> MessagesScreen(
                            activePeer = activePeer,
                            senderName = user.profileName,
                            messages = chatMessages,
                            onSelectPeer = { peer ->
                                activePeer = peer
                                ecoVm.selectPeer(peer)
                            },
                            onSendMessage = ecoVm::sendChatMessage
                        )
                        WaviRoute.SCHEDULE -> ScheduleScreen(
                            tasks = scheduleTasks,
                            onAddTask = ecoVm::addScheduleTask,
                            onToggleTask = ecoVm::toggleTaskCompleted
                        )
                        WaviRoute.QUEEN_AI -> QueenAiScreen(
                            profileName = user.profileName,
                            studyProfile = studyProfile,
                            tasks = scheduleTasks
                        )
                        WaviRoute.MUSIC_RADIO -> MusicRadioScreen()
                        WaviRoute.CALLS_MESH -> CallsAndMeshScreen(deviceId = user.deviceId)
                        WaviRoute.EXPLORE -> ExploreScreen(onOpenChatWith = { peer ->
                            activePeer = peer
                            ecoVm.selectPeer(peer)
                            activeModule = WaviRoute.MESSAGES
                        })
                        WaviRoute.UTILITIES -> UtilitiesScreen(notes = quickNotes, onSaveNote = ecoVm::saveQuickNote)
                    }
                }
                1 -> ExploreScreen(onOpenChatWith = { peer ->
                    activePeer = peer
                    ecoVm.selectPeer(peer)
                    selectedTab = 0
                    activeModule = WaviRoute.MESSAGES
                })
                2 -> QueenAiScreen(profileName = user.profileName, studyProfile = studyProfile, tasks = scheduleTasks)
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
        Text("WAVI Ecosystem • All Modules Connected", style = MaterialTheme.typography.bodyMedium)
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
