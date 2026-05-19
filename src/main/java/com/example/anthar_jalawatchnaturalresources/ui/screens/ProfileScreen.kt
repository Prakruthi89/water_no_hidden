package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.example.anthar_jalawatchnaturalresources.data.User

@Composable
fun ProfileScreen(
    user: User?,
    onNavigateToLogs: () -> Unit,
    onNavigateToContributions: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToEdit: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Edit Profile Button
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onNavigateToEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = Color(0xFF004D40))
            }
        }

        // User Info
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color.Gray)
        }
        Text(text = user?.name ?: "Guest", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(text = user?.emailOrPhone ?: "", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

        Spacer(modifier = Modifier.height(32.dp))

        // Profile Menu Items
        ProfileMenuItem(icon = Icons.Default.History, label = "My Logs", count = "12", onClick = onNavigateToLogs)
        ProfileMenuItem(icon = Icons.Default.Star, label = "My Contributions", count = "18", onClick = onNavigateToContributions)
        ProfileMenuItem(icon = Icons.Default.Description, label = "My Reports", onClick = onNavigateToReports)
        ProfileMenuItem(icon = Icons.Default.Settings, label = "Settings", onClick = onNavigateToSettings)
        ProfileMenuItem(icon = Icons.Default.Help, label = "Help & Support", onClick = onNavigateToHelp)
        ProfileMenuItem(icon = Icons.Default.Info, label = "About Anthar-Jala Watch", onClick = onNavigateToAbout)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("Logout")
        }
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, label: String, count: String? = null, onClick: () -> Unit = {}) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF004D40))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, modifier = Modifier.weight(1f))
            if (count != null) {
                Text(text = count, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}
