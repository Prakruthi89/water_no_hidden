package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var locationSharingEnabled by remember { mutableStateOf(true) }
    var language by remember { mutableStateOf("English") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("General", style = MaterialTheme.typography.labelMedium)
            
            ListItem(
                headlineContent = { Text("Notifications") },
                supportingContent = { Text("Receive alerts about water table drops") },
                trailingContent = {
                    Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                }
            )
            
            ListItem(
                headlineContent = { Text("Privacy") },
                supportingContent = { Text("Share location for neighborhood averages") },
                trailingContent = {
                    Switch(checked = locationSharingEnabled, onCheckedChange = { locationSharingEnabled = it })
                }
            )

            HorizontalDivider()
            
            Text("Preferences", style = MaterialTheme.typography.labelMedium)
            
            ListItem(
                headlineContent = { Text("Language") },
                supportingContent = { Text(language) },
                modifier = Modifier.clickable { /* Language picker */ }
            )

            ListItem(
                headlineContent = { Text("Theme") },
                supportingContent = { Text("System Default") }
            )
        }
    }
}

private fun Modifier.clickable(onClick: () -> Unit): Modifier = this.then(
    Modifier.clickable(onClick = onClick)
)
