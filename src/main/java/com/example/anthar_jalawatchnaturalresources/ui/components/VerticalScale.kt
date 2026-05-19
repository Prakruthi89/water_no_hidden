package com.example.anthar_jalawatchnaturalresources.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun VerticalScale(depth: Double, maxDepth: Double = 500.0) {
    val ratio = (depth / maxDepth).coerceIn(0.0, 1.0).toFloat()
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(16.dp)
    ) {
        Text(text = "Water Depth Visual", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(200.dp)
                .background(Color.LightGray, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(ratio)
                    .background(
                        if (ratio > 0.7) Color.Red else if (ratio > 0.4) Color.Yellow else Color.Blue,
                        RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                    )
            )
        }
        Text(text = "${depth.toInt()} ft", style = MaterialTheme.typography.bodySmall)
    }
}
