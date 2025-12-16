package com.example.mindlog.data

data class ClinicalSummary(
    val patientName: String = "Daniel I.",
    val period: String = "Últimos 7 días",
    val totalEntries: Int = 0,
    val topEmotion: String = "-",
    val topTrigger: String = "-",
    val observation: String = "Esperando más datos para generar análisis..."
)