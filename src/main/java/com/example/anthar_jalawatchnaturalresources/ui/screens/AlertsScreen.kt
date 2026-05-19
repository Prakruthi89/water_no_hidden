package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

data class Alert(
    val title: String,
    val message: String,
    val timestamp: Long,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun AlertsScreen(villageName: String) {
    val alerts = remember(villageName) {
        val calendar = Calendar.getInstance()
        
        listOf(
            Alert(
                "Water Level Dropped",
                "Water level dropped by 12ft in $villageName village cluster.",
                calendar.apply { add(Calendar.HOUR, -2) }.timeInMillis,
                Icons.Default.Warning,
                Color(0xFFD32F2F)
            ),
            Alert(
                "Community Recharge Started",
                "Neighbor started a DIY Soak Pit. View details to help!",
                calendar.apply { add(Calendar.HOUR, -5) }.timeInMillis,
                Icons.Default.WaterDrop,
                Color(0xFF1976D2)
            ),
            Alert(
                "Summer Prediction Alert",
                "Predicted 15% drop in water table by June. Plan your usage.",
                calendar.apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis,
                Icons.Default.Info,
                Color(0xFFFFA000)
            ),
            Alert(
                "Low Yield Alert",
                "Borewell BH-04 yield is critical (below 0.5 inch).",
                calendar.apply { add(Calendar.DAY_OF_YEAR, -1); set(Calendar.HOUR_OF_DAY, 10) }.timeInMillis,
                Icons.Default.NotificationsActive,
                Color(0xFF7B1FA2)
            ),
            Alert(
                "Rainfall Verified",
                "$villageName received 15mm rainfall. Recharge structures active.",
                calendar.apply { add(Calendar.DAY_OF_YEAR, -3) }.timeInMillis,
                Icons.Default.WaterDrop,
                Color(0xFF4CAF50)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Alerts & Notifications", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(text = "Community updates for your area", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(alerts) { alert ->
                AlertCard(alert)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { /* Mark all as read */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D40)),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
        ) {
            Text("Mark All as Read")
        }
    }
}

@Composable
fun AlertCard(alert: Alert) {
    val sdf = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val timeString = sdf.format(Date(alert.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = alert.color.copy(alpha = 0.1f),
                shape = androidx.compose.foundation.shape.CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(alert.icon, contentDescription = null, tint = alert.color, modifier = Modifier.size(24.dp))
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = alert.title, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Text(text = timeString, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = alert.message, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray.copy(alpha = 0.8f))
            }
        }
    }
}
