package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anthar_jalawatchnaturalresources.data.BorewellLog
import com.example.anthar_jalawatchnaturalresources.ui.components.AppLogo
import com.example.anthar_jalawatchnaturalresources.ui.viewmodel.BorewellViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: BorewellViewModel,
    villageName: String,
    onNavigateToLog: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToAlerts: () -> Unit,
    onNavigateToGuide: () -> Unit,
    onNavigateToInsights: () -> Unit,
    onNavigateToRainfall: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToPhoto: () -> Unit,
    onNavigateToMyLogs: () -> Unit,
    onNavigateToLogDetails: (BorewellLog) -> Unit
) {
    val weatherState by viewModel.weather.collectAsState()
    val logs = viewModel.logs
    val avgDepth = remember(logs) { viewModel.getAverageDepth() }
    
    val stressLevel = remember(avgDepth) {
        when {
            avgDepth > 300 -> "Severe"
            avgDepth > 200 -> "High"
            avgDepth > 100 -> "Moderate"
            else -> "Low"
        }
    }
    
    val stressColor = remember(stressLevel) {
        when (stressLevel) {
            "Severe" -> Color(0xFFD32F2F)
            "High" -> Color(0xFFFB8C00)
            "Moderate" -> Color(0xFFFBC02D)
            else -> Color(0xFF4CAF50)
        }
    }

    val currentDate = remember { SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF004D40),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = villageName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    text = currentDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            // Center Logo and Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogo(modifier = Modifier.size(32.dp).padding(end = 4.dp))
                Text(
                    text = "Anthar-Jala",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF004D40)
                )
            }

            IconButton(onClick = onNavigateToAlerts) {
                BadgedBox(
                    badge = { Badge(containerColor = Color.Red) { Text("3") } }
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = "Alerts",
                        tint = Color.Black
                    )
                }
            }
        }

        // Action Grid - First Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ActionIconCard(Icons.Default.Edit, "Borewell Log", Color(0xFF1976D2), onNavigateToLog)
            ActionIconCard(Icons.Default.Place, "Water Map", Color(0xFF4CAF50), onNavigateToMap)
            ActionIconCard(Icons.Default.MenuBook, "Recharge Guide", Color(0xFF673AB7), onNavigateToGuide)
            ActionIconCard(Icons.Default.Notifications, "Alerts", Color(0xFFFF9800), onNavigateToAlerts)
        }

        // Action Grid - Second Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActionIconCard(Icons.Default.Cloud, "Rainfall", Color(0xFF03A9F4), onNavigateToRainfall)
            ActionIconCard(Icons.Default.Description, "Reports", Color(0xFF607D8B), onNavigateToReports)
            ActionIconCard(Icons.Default.CameraAlt, "Add Photo", Color(0xFFE91E63), onNavigateToPhoto)
            ActionIconCard(Icons.Default.BarChart, "Insights", Color(0xFF4CAF50), onNavigateToInsights)
        }

        // Average Depth Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Average Depth (This Area)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f ft", avgDepth),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(text = stressLevel, style = MaterialTheme.typography.bodySmall, color = stressColor, fontWeight = FontWeight.Bold)
                    }
                    
                    Canvas(modifier = Modifier.size(width = 150.dp, height = 60.dp)) {
                        val points = listOf(0.8f, 0.7f, 0.75f, 0.6f, 0.4f, 0.3f, 0.2f)
                        val path = Path().apply {
                            moveTo(0f, size.height * points[0])
                            for (i in 1 until points.size) {
                                lineTo(i * (size.width / (points.size - 1)), size.height * points[i])
                            }
                        }
                        drawPath(path, Color(0xFF4CAF50), style = Stroke(width = 3.dp.toPx()))
                        points.forEachIndexed { i, p ->
                            drawCircle(Color(0xFF4CAF50), radius = 3.dp.toPx(), center = Offset(i * (size.width / (points.size - 1)), size.height * p))
                        }
                    }
                }
                
                TextButton(onClick = onNavigateToInsights, contentPadding = PaddingValues(0.dp)) {
                    Text("View Full Insights", color = Color(0xFF004D40), fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Live Weather Update Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Live Weather Update",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${weatherState.temperature}°C • ${weatherState.condition}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Humidity: ${weatherState.humidity}% | Rain: ${weatherState.rainfallChance}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
                
                val weatherIcon = when(weatherState.condition) {
                    "Clear", "Sunny" -> Icons.Default.WbSunny
                    "Partly Cloudy", "Cloudy" -> Icons.Default.Cloud
                    "Light Rain" -> Icons.Default.WaterDrop
                    else -> Icons.Default.WbSunny
                }
                
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = null,
                    tint = if (weatherState.condition == "Sunny") Color(0xFFFFB300) else Color(0xFF1976D2),
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Water Stress Heatmap Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Water Stress Heatmap", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(text = "Current Status", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = stressColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = stressLevel, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = stressColor)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(Color(0xFFE8F5E9))
                        logs.forEachIndexed { index, log ->
                            val x = size.width * (0.2f + (index % 3) * 0.3f)
                            val y = size.height * (0.2f + (index / 3) * 0.5f)
                            val color = when {
                                log.depth > 300 -> Color(0xFFD32F2F)
                                log.depth > 200 -> Color(0xFFFB8C00)
                                else -> Color(0xFF81C784)
                            }
                            drawCircle(color.copy(alpha = 0.3f), radius = 60f, center = Offset(x, y))
                        }
                        drawCircle(Color(0xFF1B5E20), radius = 8f, center = Offset(size.width * 0.5f, size.height * 0.5f))
                    }
                }
                
                TextButton(onClick = onNavigateToMap, contentPadding = PaddingValues(0.dp)) {
                    Text("Explore Detailed Map", color = Color(0xFF004D40), fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recent Borewell Logs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Recent Borewell Logs", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(text = "View All", color = Color(0xFF1976D2), fontSize = 12.sp, modifier = Modifier.clickable { onNavigateToMyLogs() })
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            logs.take(3).forEach { log ->
                RecentLogItem(log.id, "Depth: ${log.depth.toInt()} ft • ${log.yearOfDigging}", "${log.yield} in") {
                    onNavigateToLogDetails(log)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(80.dp)) 
    }
}

@Composable
fun ActionIconCard(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(80.dp)) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label, 
            fontSize = 10.sp, 
            fontWeight = FontWeight.Medium, 
            color = Color.DarkGray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 12.sp
        )
    }
}

@Composable
fun RecentLogItem(id: String, details: String, yield: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFE3F2FD), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF1976D2), modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = id, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(text = details, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Yield", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(text = yield, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
            }
        }
    }
}
