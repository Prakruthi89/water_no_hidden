package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anthar_jalawatchnaturalresources.data.BorewellLog
import com.example.anthar_jalawatchnaturalresources.ui.viewmodel.BorewellViewModel
import java.util.Locale
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterMapScreen(
    viewModel: BorewellViewModel,
    onBack: () -> Unit,
    onNavigateToDetails: (BorewellLog) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Heatmap") }
    val currentLocation by viewModel.currentLocation.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    
    // Map Viewport State
    var mapCenterLat by remember { mutableStateOf(12.9716) }
    var mapCenterLon by remember { mutableStateOf(77.5946) }
    
    // Sync map center to current location initially
    LaunchedEffect(currentLocation) {
        if (selectedTab == "My Area" && currentLocation != null) {
            mapCenterLat = currentLocation!!.latitude
            mapCenterLon = currentLocation!!.longitude
        }
    }

    // Filter Logic
    var showFilters by remember { mutableStateOf(false) }
    var minDepthFilter by remember { mutableStateOf(0f) }
    
    val allLogs = viewModel.logs
    
    val filteredLogs = remember(selectedTab, currentLocation, minDepthFilter, allLogs) {
        var logs = allLogs.filter { it.depth >= minDepthFilter }
        
        if (selectedTab == "My Area" && currentLocation != null) {
            // Simple distance filter (approx 500m)
            val threshold = 0.005 
            logs = logs.filter { log ->
                val dist = sqrt(Math.pow(log.latitude - currentLocation!!.latitude, 2.0) + 
                           Math.pow(log.longitude - currentLocation!!.longitude, 2.0))
                dist < threshold
            }
        }
        logs
    }
    
    var showListOverlay by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF004D40))) {
        // Header
        TopAppBar(
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Water Map", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { /* Toggle Village Selection */ }
                    ) {
                        Text("Village: ${user?.village ?: "Honnur"}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            actions = {
                IconButton(onClick = { showFilters = true }) {
                    Icon(if (minDepthFilter > 0) Icons.Default.FilterAlt else Icons.Default.FilterList, contentDescription = "Filter", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF004D40))
        )

        // Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MapTabItem("Heatmap", selectedTab == "Heatmap") { selectedTab = "Heatmap" }
            MapTabItem("Borewells", selectedTab == "Borewells") { selectedTab = "Borewells" }
            MapTabItem("My Area", selectedTab == "My Area") { 
                selectedTab = "My Area"
                currentLocation?.let {
                    mapCenterLat = it.latitude
                    mapCenterLon = it.longitude
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            // Simulated Map
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFE8F5E9))
            ) {
                val scale = 250000f 

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)

                    // Draw grid relative to map center
                    val step = 200f
                    for (i in -10..10) {
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(center.x + i * step, 0f), Offset(center.x + i * step, size.height), strokeWidth = 1f)
                        drawLine(Color.White.copy(alpha = 0.5f), Offset(0f, center.y + i * step), Offset(size.width, center.y + i * step), strokeWidth = 1f)
                    }

                    // Draw Heatmap
                    if (selectedTab == "Heatmap" || selectedTab == "My Area") {
                        filteredLogs.forEach { log ->
                            val x = center.x + (log.longitude - mapCenterLon).toFloat() * scale
                            val y = center.y - (log.latitude - mapCenterLat).toFloat() * scale
                            
                            val stressColor = when {
                                log.depth > 400 -> Color(0xFFD32F2F)
                                log.depth > 250 -> Color(0xFFFB8C00)
                                log.depth > 150 -> Color(0xFFFBC02D)
                                else -> Color(0xFF4CAF50)
                            }
                            
                            drawCircle(stressColor.copy(alpha = 0.3f), radius = 150f, center = Offset(x, y))
                            drawCircle(stressColor.copy(alpha = 0.15f), radius = 220f, center = Offset(x, y))
                        }
                    }

                    // Draw Borewell Markers
                    if (selectedTab == "Borewells" || selectedTab == "Heatmap" || selectedTab == "My Area") {
                        filteredLogs.forEach { log ->
                            val x = center.x + (log.longitude - mapCenterLon).toFloat() * scale
                            val y = center.y - (log.latitude - mapCenterLat).toFloat() * scale
                            
                            drawCircle(Color.Black, radius = 7f, center = Offset(x, y))
                            drawCircle(Color.White, radius = 5f, center = Offset(x, y))
                        }
                    }
                    
                    // User Tracking Marker
                    if (currentLocation != null) {
                        val ux = center.x + (currentLocation!!.longitude - mapCenterLon).toFloat() * scale
                        val uy = center.y - (currentLocation!!.latitude - mapCenterLat).toFloat() * scale
                        drawCircle(Color(0xFF1976D2), radius = 10f, center = Offset(ux, uy))
                        drawCircle(Color.White, radius = 12f, center = Offset(ux, uy), style = Stroke(width = 3f))
                    }
                }

                // GPS Button (Recenter)
                Surface(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp).size(48.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    onClick = { 
                        currentLocation?.let {
                            mapCenterLat = it.latitude
                            mapCenterLon = it.longitude
                            selectedTab = "My Area"
                        }
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.MyLocation, contentDescription = "My Location", tint = Color(0xFF1976D2))
                    }
                }

                // Legend Overlay
                Card(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Water Stress", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        MapLegendItem(Color(0xFF4CAF50), "Low")
                        MapLegendItem(Color(0xFFFBC02D), "Moderate")
                        MapLegendItem(Color(0xFFFB8C00), "High")
                        MapLegendItem(Color(0xFFD32F2F), "Severe")
                    }
                }
            }

            // UI Content (Summary or List)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                // Expanded List for Borewells Tab
                AnimatedVisibility(
                    visible = selectedTab == "Borewells",
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Borewell Directory", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filteredLogs) { log ->
                                    BorewellListItem(log) { onNavigateToDetails(log) }
                                }
                            }
                        }
                    }
                }

                // Summary Card (Shown for Heatmap and My Area)
                AnimatedVisibility(
                    visible = selectedTab != "Borewells",
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            val avgDepth = remember(filteredLogs) {
                                if (filteredLogs.isNotEmpty()) filteredLogs.map { it.depth }.average() else 0.0
                            }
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

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = if (selectedTab == "My Area") "Neighborhood Summary" else "Area Summary", 
                                    style = MaterialTheme.typography.titleMedium, 
                                    fontWeight = FontWeight.Bold
                                )
                                Text("${filteredLogs.size} logs shown", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(modifier = Modifier.fillMaxWidth()) {
                                SummaryStatItem("Average Depth", String.format(Locale.getDefault(), "%.1f ft", avgDepth), modifier = Modifier.weight(1f))
                                SummaryStatItem("Total Borewells", filteredLogs.size.toString(), modifier = Modifier.weight(1f))
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(modifier = Modifier.fillMaxWidth()) {
                                SummaryStatItem("Water Stress", stressLevel, textColor = stressColor, modifier = Modifier.weight(1f))
                                SummaryStatItem("Trend", "Stable", icon = Icons.AutoMirrored.Filled.TrendingFlat, iconColor = Color.Gray, modifier = Modifier.weight(1f))
                            }
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            Button(
                                onClick = { showListOverlay = true },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D40)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("View Nearby Borewells")
                            }
                        }
                    }
                }
            }

            // Full List Overlay (When "View Nearby" is clicked)
            if (showListOverlay) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black.copy(alpha = 0.5f)
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        Card(
                            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.7f),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Borewells in Area", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { showListOverlay = false }) {
                                        Icon(Icons.Default.Close, contentDescription = "Close")
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                if (filteredLogs.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("No borewells found in this area", color = Color.Gray)
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(filteredLogs) { log ->
                                            BorewellListItem(log) {
                                                showListOverlay = false
                                                onNavigateToDetails(log)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Filter Dialog
            if (showFilters) {
                AlertDialog(
                    onDismissRequest = { showFilters = false },
                    title = { Text("Filter Map") },
                    text = {
                        Column {
                            Text("Minimum Depth: ${minDepthFilter.toInt()} ft")
                            Slider(
                                value = minDepthFilter,
                                onValueChange = { minDepthFilter = it },
                                valueRange = 0f..1000f,
                                steps = 10,
                                colors = SliderDefaults.colors(thumbColor = Color(0xFF004D40), activeTrackColor = Color(0xFF004D40))
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = { showFilters = false }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D40))) {
                            Text("Apply")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { 
                            minDepthFilter = 0f
                            showFilters = false 
                        }) {
                            Text("Reset")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BorewellListItem(log: BorewellLog, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(Color(0xFF004D40), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = log.id, fontWeight = FontWeight.Bold)
                Text(text = "Depth: ${log.depth} ft", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            
            val stressColor = when {
                log.depth > 400 -> Color(0xFFD32F2F)
                log.depth > 250 -> Color(0xFFFB8C00)
                log.depth > 150 -> Color(0xFFFBC02D)
                else -> Color(0xFF4CAF50)
            }
            
            Box(
                modifier = Modifier
                    .background(stressColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = when {
                        log.depth > 400 -> "Severe"
                        log.depth > 250 -> "High"
                        log.depth > 150 -> "Moderate"
                        else -> "Low"
                    },
                    color = stressColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@Composable
fun MapTabItem(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.padding(2.dp),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) Color.White else Color.Transparent,
        onClick = onClick
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color(0xFF004D40) else Color.White
        )
    }
}

@Composable
fun MapLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SummaryStatItem(label: String, value: String, textColor: Color = Color.Unspecified, icon: ImageVector? = null, iconColor: Color = Color.Unspecified, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}
