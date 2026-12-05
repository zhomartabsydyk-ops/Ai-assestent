package com.atlas.assistant

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlas.assistant.ui.SurfaceDark
import com.atlas.assistant.ui.Violet
import com.atlas.assistant.ui.VioletLight

@Composable
fun HomeScreen() {
    var listening by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "orb")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (listening) 1.12f else 1.03f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "orbScale"
    )

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(Modifier.size(220.dp).scale(scale), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Violet.copy(alpha = 0.55f), Color.Transparent)),
                    radius = size.minDimension / 2
                )
                drawCircle(
                    color = VioletLight.copy(alpha = 0.5f),
                    radius = size.minDimension / 3,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Violet.copy(alpha = 0.35f),
                    radius = size.minDimension / 2.3f,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            Text("A", fontSize = 72.sp, fontWeight = FontWeight.Light, color = VioletLight)
        }

        Spacer(Modifier.height(12.dp))
        Text("Привет!", fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
        Text(
            if (listening) "Атлас слушает…" else "Чем могу помочь?",
            color = VioletLight,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { listening = !listening },
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(if (listening) "■" else "🎤", fontSize = 28.sp)
        }

        Spacer(Modifier.weight(1f))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickCard("💬", "Задать вопрос", Modifier.weight(1f))
                QuickCard("⚡", "Получить совет", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickCard("📊", "Решить задачу", Modifier.weight(1f))
                QuickCard("⋯", "Ещё функции", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickCard(icon: String, title: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable { },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = BorderStroke(1.dp, Violet.copy(alpha = 0.35f))
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 15.sp)
        }
    }
}
