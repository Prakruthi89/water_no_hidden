package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.anthar_jalawatchnaturalresources.data.BorewellLog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorewellDetailsScreen(log: BorewellLog, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Borewell Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Edit */ }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = log.id, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailRow("Depth", "${log.depth.toInt()} ft")
                    DetailRow("Year of Digging", log.yearOfDigging.toString())
                    DetailRow("Current Yield", "${log.yield} inch")
                    DetailRow("Water Quality", log.waterQuality)
                    DetailRow("Location", "${String.format("%.4f", log.latitude)}, ${String.format("%.4f", log.longitude)}")
                    DetailRow("Last Updated", "10 May 2024")
                }
            }

            Text(text = "Location on Map", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFFE1F5FE)), contentAlignment = Alignment.Center) {
                    // Mock Map Image with Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw some grid lines
                        for (i in 0..size.width.toInt() step 100) {
                            drawLine(Color.LightGray, Offset(i.toFloat(), 0f), Offset(i.toFloat(), size.height))
                        }
                        for (i in 0..size.height.toInt() step 100) {
                            drawLine(Color.LightGray, Offset(0f, i.toFloat()), Offset(size.width, i.toFloat()))
                        }
                        // Draw a pin
                        drawCircle(Color.Red, radius = 15f, center = center)
                        drawCircle(Color.White, radius = 5f, center = center)
                    }
                    Text("Map View Preview", style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp))
                }
            }

            Text(text = "Depth Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            // Simplified Trend Graph
            Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val points = listOf(
                            Offset(0f, size.height * 0.8f),
                            Offset(size.width * 0.2f, size.height * 0.7f),
                            Offset(size.width * 0.4f, size.height * 0.9f),
                            Offset(size.width * 0.6f, size.height * 0.6f),
                            Offset(size.width * 0.8f, size.height * 0.5f),
                            Offset(size.width, size.height * 0.4f)
                        )
                        
                        val path = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        
                        drawPath(path, color = Color(0xFF1976D2), style = Stroke(width = 4.dp.toPx()))
                        points.forEach { drawCircle(Color(0xFF1976D2), radius = 4.dp.toPx(), center = it) }
                    }
                }
            }
            
            Text(text = "Impact Analysis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Water level is gradually rising due to recent recharge activities in the neighborhood.", 
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = Color.Gray)
        Text(text = value, fontWeight = FontWeight.Medium)
    }
}
