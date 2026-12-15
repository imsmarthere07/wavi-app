package com.wavi.app.feature.calls

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.wavi.app.core.mesh.OfflineMeshManager
import com.wavi.app.ui.theme.*

@Composable
fun CallsAndMeshScreen(deviceId: String) {
    val context = LocalContext.current
    val meshManager = remember(context) { OfflineMeshManager(context) }
    var hasPermissions by remember { mutableStateOf(meshManager.hasNearbyPermissions()) }
    var activeCallWith by remember { mutableStateOf<String?>(null) }
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(false) }
    var scanningMesh by remember { mutableStateOf(false) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasPermissions = results.values.all { it }
        if (hasPermissions) scanningMesh = true
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Text("WAVI Calls & Offline Mesh", style = MaterialTheme.typography.headlineMedium)
            Text("Online WebRTC VoIP • Nearby Wi-Fi Direct / BLE Mesh", style = MaterialTheme.typography.bodyMedium)
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Online WAVI-to-WAVI Calling (WebRTC)", style = MaterialTheme.typography.titleMedium)
                    if (activeCallWith != null) {
                        Text("In call with $activeCallWith...", fontWeight = FontWeight.Bold, color = MehndiGreenDark)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { muted = !muted }) { Text(if (muted) "Unmute" else "Mute") }
                            OutlinedButton(onClick = { speaker = !speaker }) { Text(if (speaker) "Speaker On" else "Speaker") }
                            Button(onClick = { activeCallWith = null }, colors = ButtonDefaults.buttonColors(containerColor = SoftError)) {
                                Text("End")
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { activeCallWith = "Aarav Sharma (Voice)" }, shape = RoundedCornerShape(12.dp)) {
                                Text("Voice Call")
                            }
                            OutlinedButton(onClick = { activeCallWith = "WAVI Study Group (Video)" }, shape = RoundedCornerShape(12.dp)) {
                                Text("Group Video Call")
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PetalGreen.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MehndiGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Offline Mesh Communication (Phase 5)", style = MaterialTheme.typography.titleMedium)
                    Text("Local Node ID: ${deviceId.take(18)}...", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Nearby Permission Status: ${if (hasPermissions) "Granted" else "Permission Required"}",
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasPermissions) MehndiGreenDark else SoftError
                    )
                    Text(
                        "Technical Scope: Offline mesh uses nearby Bluetooth LE / Wi-Fi Direct (~30–100m range) for local text & store-and-forward messages. Global calls require Internet or mobile carrier.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            if (!hasPermissions) {
                                permLauncher.launch(meshManager.requiredPermissions().toTypedArray())
                            } else {
                                scanningMesh = !scanningMesh
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (!hasPermissions) "Grant Nearby Mesh Permissions"
                            else if (scanningMesh) "Stop Nearby Scan"
                            else "Discover Nearby Devices"
                        )
                    }
                    if (scanningMesh && hasPermissions) {
                        Text("Scanning nearby WAVI nodes via Wi-Fi Direct / BLE...", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
