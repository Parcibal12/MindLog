package com.example.mindlog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode // Icono Luna
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindlog.ui.theme.*
import com.example.mindlog.viewmodel.MainViewModel

@Composable
fun ProfileScreen(viewModel: MainViewModel) {

    val isDark by viewModel.isDarkTheme.observeAsState(initial = false)

    val bgColor = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(if(isDark) TealLightDark else Color(0xFFCCFBF1))
                    .border(4.dp, cardColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("D", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = if(isDark) TealPrimary else Color(0xFF0F766E))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Daniel Irigoyen", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textColor)
        Text("Estudiante", fontSize = 14.sp, color = GrayText)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = TealPrimary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Modo Oscuro", fontWeight = FontWeight.SemiBold, color = textColor)
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = { viewModel.toggleTheme() },
                    colors = SwitchDefaults.colors(checkedThumbColor = TealPrimary, checkedTrackColor = TealLight)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardColor, RoundedCornerShape(20.dp))
                .padding(vertical = 8.dp)
        ) {
            ProfileMenuItem(Icons.Outlined.Person, "Datos Personales", textColor)
            ProfileMenuItem(Icons.Outlined.Notifications, "Notificaciones", textColor)
            ProfileMenuItem(Icons.Outlined.Lock, "Privacidad", textColor)
        }
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, textColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
    }
}