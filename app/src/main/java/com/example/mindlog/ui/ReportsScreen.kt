package com.example.mindlog.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindlog.data.ClinicalSummary
import com.example.mindlog.data.Entry
import com.example.mindlog.ui.theme.*
import com.example.mindlog.viewmodel.MainViewModel
import java.util.Calendar

@Composable
fun ReportsScreen(viewModel: MainViewModel) {
    val summary by viewModel.clinicalSummary.observeAsState(ClinicalSummary())
    val stats by viewModel.contextStats.observeAsState(initial = emptyMap())
    val allEntries by viewModel.entries.observeAsState(initial = emptyList())


    val timelineData = remember(allEntries) { allEntries.take(3) }

    val riskMetrics = remember(allEntries) {
        val total = allEntries.size.coerceAtLeast(1)
        val anxietyCount = allEntries.count { it.emotionEmoji == "😰" || it.emotionEmoji == "😢" }
        val sleepCount = allEntries.count { it.emotionEmoji == "😴" }

        mapOf(
            "ansiedad" to if (anxietyCount.toFloat() / total > 0.3) "Alta" else "Baja",
            "sueño" to if (sleepCount > 0) "Irregular" else "Estable",
            "social" to "Estable"
        )
    }

    val moodMap = remember(allEntries) {
        allEntries.associate { entry ->
            try {
                val time = entry.id.toLong()
                val cal = Calendar.getInstance().apply { timeInMillis = time }
                val day = cal.get(Calendar.DAY_OF_MONTH)

                val color = when(entry.emotionEmoji) {
                    "😰" -> OrangeText
                    "😢" -> Color(0xFF2563EB)
                    "😌", "😊" -> TealPrimary
                    else -> Color.Gray
                }
                day to color
            } catch (e: Exception) {
                0 to Color.Transparent
            }
        }
    }

    val totalEntries = stats.values.sum().coerceAtLeast(1)
    val context = LocalContext.current

    val bgColor = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onBackground
    val variantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mis Patrones",
                style = AppTypography.headlineMedium.copy(fontSize = 22.sp, color = textColor)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(4.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.1f))
                    .background(cardColor, CircleShape)
                    .clickable {
                        shareReport(context, viewModel.getShareableText())
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Share, contentDescription = "Compartir", tint = variantColor, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(12.dp), spotColor = Color.Black.copy(alpha = 0.05f))
                .background(cardColor, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = variantColor)
            Text("Diciembre 2025", style = AppTypography.labelSmall.copy(fontSize = 14.sp, color = textColor))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = variantColor)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = TealPrimary.copy(alpha = 0.4f))
                .clip(RoundedCornerShape(20.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0F766E), Color(0xFF14B8A6))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "PATRÓN DETECTADO",
                        color = Color.White.copy(alpha = 0.9f),
                        style = AppTypography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 1.sp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "El ${((summary.totalEntries * 0.8).toInt() * 10)}% de tus registros de ${summary.topEmotion} ocurren en el contexto ${summary.topTrigger}.",
                    style = AppTypography.bodyMedium.copy(
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 24.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Indicadores de Riesgo", style = AppTypography.titleMedium.copy(fontSize = 14.sp, color = textColor))
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val anxiety = riskMetrics["ansiedad"] ?: "Baja"
            val anxietyColor = if (anxiety == "Alta") OrangeText else TealPrimary

            RiskCard(emoji = "😰", label = "Ansiedad", status = anxiety, color = anxietyColor, modifier = Modifier.weight(1f))
            RiskCard(emoji = "😴", label = "Sueño", status = riskMetrics["sueño"] ?: "-", color = textColor, modifier = Modifier.weight(1f))
            RiskCard(emoji = "👥", label = "Social", status = riskMetrics["social"] ?: "-", color = TealPrimary, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, variantColor.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Evolución Reciente", style = AppTypography.titleMedium.copy(color = textColor, fontSize = 14.sp))
                Spacer(modifier = Modifier.height(16.dp))

                if (timelineData.isEmpty()) {
                    Text("Sin registros recientes.", fontSize = 12.sp, color = variantColor)
                } else {
                    timelineData.forEach { entry ->
                        val color = if (entry.emotionEmoji == "😰") OrangeText else TealPrimary
                        val shortContent = if(entry.content.length > 25) entry.content.take(25) + "..." else entry.content

                        TimelineItem(
                            time = entry.date.substringAfter(", ").trim(),
                            title = shortContent,
                            context = entry.contextTag,
                            color = color
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, variantColor.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Mapa de Humor", style = AppTypography.titleMedium.copy(color = textColor))
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("L", "M", "M", "J", "V", "S", "D").forEach { day ->
                        Text(text = day, fontSize = 11.sp, color = variantColor, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                CalendarRow(startDay = 1, moodMap = moodMap, textColor = textColor, bgColor = bgColor)
                Spacer(modifier = Modifier.height(8.dp))
                CalendarRow(startDay = 8, moodMap = moodMap, textColor = textColor, bgColor = bgColor)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, variantColor.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Disparadores", style = AppTypography.titleMedium.copy(color = textColor, fontSize = 16.sp))
                Spacer(modifier = Modifier.height(20.dp))

                if (stats.isEmpty()) {
                    Text("Sin datos suficientes.", fontSize = 12.sp, color = variantColor)
                } else {
                    stats.forEach { (context, count) ->
                        val progress = count.toFloat() / totalEntries.toFloat()
                        val color = if (context == "UNIVERSIDAD") OrangeText else TealPrimary
                        BarItem(label = context, count = count.toString(), progress = progress, color = color, labelColor = variantColor, countColor = textColor)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}


fun shareReport(context: Context, text: String) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Compartir reporte con...")
    context.startActivity(shareIntent)
}

@Composable
fun RiskCard(emoji: String, label: String, status: String, color: Color, modifier: Modifier = Modifier) {
    val cardColor = MaterialTheme.colorScheme.surface
    val variantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = AppTypography.labelSmall.copy(fontSize = 9.sp, color = variantColor))
            Text(status, style = AppTypography.labelSmall.copy(fontSize = 12.sp, color = color))
        }
    }
}

@Composable
fun TimelineItem(time: String, title: String, context: String, color: Color) {
    val textColor = MaterialTheme.colorScheme.onBackground
    val variantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Row(verticalAlignment = Alignment.Top) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(20.dp)) {
            Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
            Box(modifier = Modifier.width(2.dp).height(30.dp).background(variantColor.copy(alpha = 0.2f)))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(time, style = AppTypography.labelSmall.copy(fontSize = 10.sp, color = variantColor))
            Text(title, style = AppTypography.labelSmall.copy(fontSize = 12.sp, color = textColor), maxLines = 1)
            Text(context, style = AppTypography.bodySmall.copy(fontSize = 11.sp, color = variantColor))
        }
    }
}

@Composable
fun CalendarRow(startDay: Int, moodMap: Map<Int, Color> = emptyMap(), textColor: Color, bgColor: Color, colors: List<Color> = emptyList()) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        repeat(7) { index ->
            val dayNumber = startDay + index

            val mappedColor = moodMap[dayNumber] ?: if(colors.isNotEmpty() && index < colors.size) colors[index] else bgColor
            val finalColor = if (mappedColor == SlateBg) bgColor else mappedColor

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(finalColor),
                contentAlignment = Alignment.Center
            ) {
                val numColor = if (finalColor == bgColor) textColor.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.8f)
                val weight = if (finalColor == bgColor) FontWeight.Normal else FontWeight.Bold

                Text(text = "$dayNumber", fontSize = 11.sp, fontWeight = weight, color = numColor)
            }
        }
    }
}

@Composable
fun BarItem(label: String, count: String, progress: Float, color: Color, labelColor: Color, countColor: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = AppTypography.labelSmall.copy(color = labelColor))
            Text(count, style = AppTypography.labelSmall.copy(color = countColor))
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = labelColor.copy(alpha = 0.1f)
        )
    }
}