package com.example.mindlog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindlog.data.Entry
import com.example.mindlog.ui.theme.*

data class ElementStyle(val bgColor: Color, val textColor: Color)

fun getEmotionStyle(emoji: String): ElementStyle {
    return when (emoji) {
        "😰" -> ElementStyle(Color(0xFFFFF7ED), Color(0xFFEA580C))
        "😌" -> ElementStyle(Color(0xFFF0FDFA), Color(0xFF0D9488))
        "😢" -> ElementStyle(Color(0xFFEFF6FF), Color(0xFF2563EB))
        else -> ElementStyle(Color.White, Color.Gray)
    }
}

fun getContextStyle(tag: String): ElementStyle {
    return when (tag.uppercase()) {
        "UNIVERSIDAD", "TRABAJO", "ESTUDIOS" ->
            ElementStyle(Color(0xFFFFEDD5), Color(0xFFC2410C))

        "CASA", "FAMILIA", "SALUD" ->
            ElementStyle(Color(0xFFD1FAE5), Color(0xFF047857))

        "PAREJA", "AMIGOS", "SOCIAL" ->
            ElementStyle(Color(0xFFDBEAFE), Color(0xFF1D4ED8))

        else ->
            ElementStyle(Color(0xFFF1F5F9), Color(0xFF475569))
    }
}

@Composable
fun BottomNavigationBar(currentScreen: String, onNavigate: (String) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.shadow(16.dp, spotColor = Color.Black.copy(alpha = 0.1f))
    ) {
        NavigationBarItem(
            icon = { Icon(if (currentScreen == "dashboard") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = null) },
            label = { Text("Inicio", style = MaterialTheme.typography.labelSmall) },
            selected = currentScreen == "dashboard",
            onClick = { onNavigate("dashboard") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = Color.Transparent,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        NavigationBarItem(
            icon = { Icon(if (currentScreen == "reports") Icons.Filled.BarChart else Icons.Outlined.BarChart, contentDescription = null) },
            label = { Text("Reportes", style = MaterialTheme.typography.labelSmall) },
            selected = currentScreen == "reports",
            onClick = { onNavigate("reports") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = Color.Transparent,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
            label = { Text("Perfil", style = MaterialTheme.typography.labelSmall) },
            selected = false,
            onClick = { onNavigate("profile") },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = Color.Transparent,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
fun EntryCard(entry: Entry) {
    val emotionStyle = getEmotionStyle(entry.emotionEmoji)
    val contextStyle = getContextStyle(entry.contextTag)

    val timeDisplay = if (entry.date.contains(",")) entry.date.split(",")[1].trim() else entry.date

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = Color.Black.copy(alpha = 0.03f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(emotionStyle.bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = entry.emotionEmoji, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {

                    Surface(
                        color = contextStyle.bgColor,
                        shape = CircleShape
                    ) {
                        Text(
                            text = entry.contextTag,
                            color = contextStyle.textColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        timeDisplay,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = entry.content,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    color = Color(0xFF475569)
                )
            }
        }
    }
}