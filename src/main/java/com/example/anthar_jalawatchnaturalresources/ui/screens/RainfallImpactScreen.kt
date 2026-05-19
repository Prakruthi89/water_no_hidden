package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RainfallImpactScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rainfall & Impact") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(text = "This Month", style = MaterialTheme.typography.labelSmall)
                        Text(text = "42 mm", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "vs Last Month", style = MaterialTheme.typography.labelSmall)
                        Text(text = "-38%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.Red)
                    }
                }
            }

            Text(text = "Rainfall (mm)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val data = listOf(20f, 45f, 30f, 60f, 42f)
                        val maxVal = 70f
                        val barWidth = size.width / (data.size * 2)
                        
                        data.forEachIndexed { index, valData ->
                            val barHeight = (valData / maxVal) * size.height
                            drawRect(
                                color = Color(0xFFBBDEFB),
                                topLeft = Offset(index * barWidth * 2 + barWidth/2, size.height - barHeight),
                                size = Size(barWidth, barHeight)
                            )
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                listOf("Jan", "Feb", "Mar", "Apr", "May").forEach { Text(it, fontSize = 10.sp) }
            }

            Text(text = "Impact on Water Level", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "Low rainfall may impact groundwater levels in the coming weeks. Increase recharge activities to compensate.",
                style = MaterialTheme.typography.bodyMedium
            )
            
            Button(onClick = { /* See Forecast */ }, modifier = Modifier.fillMaxWidth()) {
                Text("See Forecast")
            }
        }
    }
}
