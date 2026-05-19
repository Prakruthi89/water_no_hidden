package com.example.anthar_jalawatchnaturalresources.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)
        val radius = w / 2 * 0.95f

        val circlePath = Path().apply {
            addOval(Rect(center, radius))
        }

        // Draw outer border
        drawCircle(
            color = Color(0xFF00332E),
            radius = radius,
            center = center,
            style = Stroke(width = 4.dp.toPx())
        )

        clipPath(circlePath) {
            // Background Sky
            drawRect(color = Color(0xFFF1F8E9))

            // Ground/Soil
            drawRect(
                color = Color(0xFF8D6E63),
                topLeft = Offset(0f, center.y + radius * 0.1f),
                size = Size(w, radius * 0.4f)
            )

            // Water at bottom
            val waterPath = Path().apply {
                moveTo(0f, center.y + radius * 0.5f)
                cubicTo(
                    w * 0.25f, center.y + radius * 0.4f,
                    w * 0.75f, center.y + radius * 0.6f,
                    w, center.y + radius * 0.5f
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(waterPath, color = Color(0xFF0277BD))

            // Roots
            val rootColor = Color(0xFF3E2723)
            val rootPath = Path().apply {
                moveTo(center.x - 10.dp.toPx(), center.y + radius * 0.1f)
                quadraticBezierTo(center.x - 20.dp.toPx(), center.y + radius * 0.4f, center.x - 30.dp.toPx(), center.y + radius * 0.7f)
                
                moveTo(center.x - 5.dp.toPx(), center.y + radius * 0.1f)
                quadraticBezierTo(center.x - 5.dp.toPx(), center.y + radius * 0.5f, center.x - 10.dp.toPx(), center.y + radius * 0.8f)
                
                moveTo(center.x + 5.dp.toPx(), center.y + radius * 0.1f)
                quadraticBezierTo(center.x + 10.dp.toPx(), center.y + radius * 0.4f, center.x + 20.dp.toPx(), center.y + radius * 0.75f)
            }
            drawPath(rootPath, color = rootColor, style = Stroke(width = 2.dp.toPx()))

            // Tree Trunk
            val trunkPath = Path().apply {
                moveTo(center.x - 8.dp.toPx(), center.y + radius * 0.1f)
                lineTo(center.x - 12.dp.toPx(), center.y - radius * 0.3f)
                // Left main branch
                lineTo(center.x - radius * 0.4f, center.y - radius * 0.5f)
                
                moveTo(center.x - 10.dp.toPx(), center.y - radius * 0.1f)
                lineTo(center.x, center.y - radius * 0.55f)
                
                moveTo(center.x + 2.dp.toPx(), center.y - radius * 0.1f)
                lineTo(center.x + radius * 0.35f, center.y - radius * 0.45f)
                
                moveTo(center.x + 8.dp.toPx(), center.y + radius * 0.1f)
                lineTo(center.x + 10.dp.toPx(), center.y - radius * 0.2f)
            }
            drawPath(trunkPath, color = Color(0xFF4E342E), style = Stroke(width = 5.dp.toPx()))

            // Foliage
            drawCircle(Color(0xFF2E7D32), radius = radius * 0.25f, center = Offset(center.x, center.y - radius * 0.55f))
            drawCircle(Color(0xFF388E3C), radius = radius * 0.2f, center = Offset(center.x - radius * 0.25f, center.y - radius * 0.45f))
            drawCircle(Color(0xFF388E3C), radius = radius * 0.2f, center = Offset(center.x + radius * 0.25f, center.y - radius * 0.45f))
            drawCircle(Color(0xFF43A047), radius = radius * 0.15f, center = Offset(center.x - radius * 0.1f, center.y - radius * 0.35f))
            drawCircle(Color(0xFF43A047), radius = radius * 0.15f, center = Offset(center.x + radius * 0.1f, center.y - radius * 0.35f))

            // Hand Pump
            val pumpBaseX = center.x + radius * 0.45f
            val pumpBaseY = center.y + radius * 0.1f
            
            // Pump Pipe
            drawLine(Color(0xFF455A64), Offset(pumpBaseX, pumpBaseY), Offset(pumpBaseX, center.y + radius * 0.6f), strokeWidth = 3.dp.toPx())
            
            // Pump Body
            drawRect(Color(0xFF78909C), topLeft = Offset(pumpBaseX - 6.dp.toPx(), pumpBaseY - 35.dp.toPx()), size = Size(12.dp.toPx(), 35.dp.toPx()))
            drawCircle(Color(0xFF546E7A), radius = 6.dp.toPx(), center = Offset(pumpBaseX, pumpBaseY - 35.dp.toPx()))

            // Pump Handle
            val handlePath = Path().apply {
                moveTo(pumpBaseX, pumpBaseY - 30.dp.toPx())
                lineTo(pumpBaseX - 25.dp.toPx(), pumpBaseY - 10.dp.toPx())
            }
            drawPath(handlePath, color = Color(0xFF455A64), style = Stroke(width = 3.dp.toPx()))

            // Spout
            drawRect(Color(0xFF78909C), topLeft = Offset(pumpBaseX + 6.dp.toPx(), pumpBaseY - 20.dp.toPx()), size = Size(15.dp.toPx(), 6.dp.toPx()))

            // Flowing Water
            val flowPath = Path().apply {
                moveTo(pumpBaseX + 21.dp.toPx(), pumpBaseY - 17.dp.toPx())
                quadraticBezierTo(pumpBaseX + 35.dp.toPx(), pumpBaseY - 15.dp.toPx(), pumpBaseX + 30.dp.toPx(), pumpBaseY + 10.dp.toPx())
            }
            drawPath(flowPath, color = Color(0xFF81D4FA), style = Stroke(width = 4.dp.toPx()))
            
            // Splash at root
            drawCircle(Color(0xFF81D4FA).copy(alpha = 0.5f), radius = 10.dp.toPx(), center = Offset(pumpBaseX + 30.dp.toPx(), pumpBaseY + 12.dp.toPx()))
        }
    }
}
