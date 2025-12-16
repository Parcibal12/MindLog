package com.example.mindlog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindlog.ui.theme.*
import com.example.mindlog.viewmodel.MainViewModel

@Composable
fun TaggingScreen(viewModel: MainViewModel, onFinish: () -> Unit, onBack: () -> Unit) {
    var selectedEmotion by remember { mutableStateOf("😰") }
    var selectedContext by remember { mutableStateOf("UNIVERSIDAD") }

    val bgColor = MaterialTheme.colorScheme.background
    val textColor = MaterialTheme.colorScheme.onBackground
    val variantColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    val emotions = listOf(
        "😢" to "Triste",
        "😰" to "Ansioso",
        "😐" to "Neutro",
        "😊" to "Feliz",
        "😌" to "Calma",
        "😴" to "Cansado"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Header
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack, modifier = Modifier.size(24.dp)) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = variantColor)
            }
            Spacer(modifier = Modifier.width(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.height(8.dp).weight(1f).clip(RoundedCornerShape(4.dp)).background(surfaceColor)) {
                    Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(1f).background(TealPrimary, RoundedCornerShape(4.dp)))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "2/2", style = AppTypography.labelSmall.copy(fontSize = 12.sp, color = TealPrimary))
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Sección emociones
        Text(text = "¿Cómo te sentiste?", style = AppTypography.headlineMedium.copy(fontSize = 24.sp, color = textColor))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Selecciona la emoción predominante", style = AppTypography.bodySmall.copy(color = variantColor))

        Spacer(modifier = Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                emotions.take(3).forEach { (emoji, label) ->
                    EmotionButton(
                        emoji = emoji,
                        label = label, // Pasamos la descripción
                        isSelected = selectedEmotion == emoji,
                        unselectedBgColor = surfaceColor,
                        textColor = textColor
                    ) { selectedEmotion = emoji }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                emotions.drop(3).take(3).forEach { (emoji, label) ->
                    EmotionButton(
                        emoji = emoji,
                        label = label, // Pasamos la descripción
                        isSelected = selectedEmotion == emoji,
                        unselectedBgColor = surfaceColor,
                        textColor = textColor
                    ) { selectedEmotion = emoji }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Sección contexto
        Text(text = "¿En qué contexto?", style = AppTypography.headlineMedium.copy(fontSize = 24.sp, color = textColor))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Puedes seleccionar uno principal", style = AppTypography.bodySmall.copy(color = variantColor))

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("UNIVERSIDAD", "CASA", "PAREJA").forEach { context ->
                val isSelected = selectedContext == context
                ContextChip(text = context, isSelected = isSelected, unselectedColor = surfaceColor, textColor = variantColor, onClick = { selectedContext = context })
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("TRABAJO", "AMIGOS").forEach { context ->
                val isSelected = selectedContext == context
                ContextChip(text = context, isSelected = isSelected, unselectedColor = surfaceColor, textColor = variantColor, onClick = { selectedContext = context })
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Botón guardar
        Button(
            onClick = {
                viewModel.saveEntry(selectedEmotion, selectedContext)
                onFinish()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp).shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), spotColor = TealPrimary.copy(alpha = 0.25f)),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = "Guardar Entrada", style = AppTypography.labelSmall.copy(fontSize = 16.sp, color = White))
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun EmotionButton(
    emoji: String,
    label: String,
    isSelected: Boolean,
    unselectedBgColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(if (isSelected) TealLight else unselectedBgColor)
                .border(
                    width = if (isSelected) 3.dp else 0.dp,
                    color = if (isSelected) TealPrimary else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 36.sp, color = textColor)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if(isSelected) TealPrimary else textColor.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun ContextChip(text: String, isSelected: Boolean, unselectedColor: Color, textColor: Color, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) TealPrimary else unselectedColor,
        shape = CircleShape,
        modifier = Modifier.clickable { onClick() }.height(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = text,
                style = AppTypography.labelSmall.copy(
                    fontSize = 12.sp,
                    color = if (isSelected) White else textColor
                )
            )
        }
    }
}