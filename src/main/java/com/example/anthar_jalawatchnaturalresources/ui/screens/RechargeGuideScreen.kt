package com.example.anthar_jalawatchnaturalresources.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

data class GuideTopic(val title: String, val description: String, val icon: ImageVector)

@Composable
fun RechargeGuideScreen() {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
            }
        }
        ttsInstance.language = Locale.getDefault()
        tts = ttsInstance

        onDispose {
            ttsInstance.stop()
            ttsInstance.shutdown()
        }
    }

    val topics = listOf(
        GuideTopic("Rooftop Rainwater Harvesting", "Collect and store rainwater from rooftops.", Icons.Default.HomeWork),
        GuideTopic("Soak Pit", "A simple pit to allow water to seep into the ground.", Icons.Default.VerticalAlignBottom),
        GuideTopic("Recharge Shaft", "Deep shafts to recharge water to deeper layers.", Icons.Default.Straight),
        GuideTopic("Check Dam", "Small barriers across streams to slow runoff.", Icons.Default.Water)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Recharge Guide", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Text(text = "Typical Recharge Structure Diagram", style = MaterialTheme.typography.titleSmall)
        Card(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                drawLine(Color.DarkGray, Offset(0f, 50f), Offset(size.width, 50f), strokeWidth = 5f)
                drawRect(Color.Gray, Offset(size.width * 0.3f, 50f), Size(size.width * 0.4f, size.height - 100f))
                drawRect(Color.Blue, Offset(size.width * 0.45f, 0f), Size(size.width * 0.1f, size.height), style = Stroke(width = 2f))
                drawRect(Color(0xFF8D6E63), Offset(size.width * 0.3f, size.height - 80f), Size(size.width * 0.4f, 30f))
                drawRect(Color(0xFFBCAAA4), Offset(size.width * 0.3f, size.height - 110f), Size(size.width * 0.4f, 30f))
                drawRect(Color(0xFFFFE082), Offset(size.width * 0.3f, size.height - 140f), Size(size.width * 0.4f, 30f))
            }
        }

        topics.forEach { topic ->
            GuideCard(
                topic = topic, 
                onListen = {
                    if (isTtsReady) {
                        tts?.speak(topic.description, TextToSpeech.QUEUE_FLUSH, null, null)
                    }
                },
                isTtsReady = isTtsReady
            )
        }
        
        Button(
            onClick = { /* TODO */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) {
            Text("View All Guides")
        }
    }
}

@Composable
fun GuideCard(topic: GuideTopic, onListen: () -> Unit, isTtsReady: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(topic.icon, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = topic.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = topic.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            IconButton(
                onClick = onListen,
                enabled = isTtsReady
            ) {
                Icon(
                    Icons.Default.VolumeUp, 
                    contentDescription = "Listen", 
                    tint = if (isTtsReady) Color(0xFF2E7D32) else Color.Gray
                )
            }
        }
    }
}
