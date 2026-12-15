package com.wavi.app.feature.utilities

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
import com.wavi.app.core.local.QuickNoteEntity
import com.wavi.app.ui.theme.*

@Composable
fun UtilitiesScreen(
    notes: List<QuickNoteEntity>,
    onSaveNote: (String, String) -> Unit
) {
    var calcA by remember { mutableStateOf("") }
    var calcB by remember { mutableStateOf("") }
    var calcResult by remember { mutableStateOf("0") }

    var kmInput by remember { mutableStateOf("") }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Text("WAVI Utilities Toolbox", style = MaterialTheme.typography.headlineMedium)
            Text("Calculator • Converter • Offline Notes", style = MaterialTheme.typography.bodyMedium)
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick Calculator", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = calcA, onValueChange = { calcA = it }, label = { Text("A") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = calcB, onValueChange = { calcB = it }, label = { Text("B") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val a = calcA.toDoubleOrNull() ?: 0.0
                        val b = calcB.toDoubleOrNull() ?: 0.0
                        Button(onClick = { calcResult = "${a + b}" }) { Text("+") }
                        Button(onClick = { calcResult = "${a - b}" }) { Text("-") }
                        Button(onClick = { calcResult = "${a * b}" }) { Text("×") }
                        Button(onClick = { calcResult = if (b != 0.0) "${a / b}" else "Undefined" }) { Text("÷") }
                    }
                    Text("Result: $calcResult", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Unit Converter (km → miles)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = kmInput, onValueChange = { kmInput = it }, label = { Text("Kilometers") }, modifier = Modifier.fillMaxWidth())
                    val miles = (kmInput.toDoubleOrNull() ?: 0.0) * 0.621371
                    Text(String.format("%.3f miles", miles), fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Offline Notes", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = noteTitle, onValueChange = { noteTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = noteBody, onValueChange = { noteBody = it }, label = { Text("Write note...") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        onSaveNote(noteTitle, noteBody)
                        noteTitle = ""
                        noteBody = ""
                    }, shape = RoundedCornerShape(12.dp)) {
                        Text("Save Note Offline")
                    }
                }
            }
        }

        items(notes) { n ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = FrostedSurface,
                border = BorderStroke(1.dp, FrostedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(n.title, fontWeight = FontWeight.Bold)
                    Text(n.body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
