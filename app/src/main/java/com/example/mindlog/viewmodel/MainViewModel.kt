package com.example.mindlog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.mindlog.data.ClinicalSummary
import com.example.mindlog.data.Entry
import com.example.mindlog.data.MindLogRepository
import com.example.mindlog.data.ThemeManager

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _entries = MutableLiveData<List<Entry>>()
    val entries: LiveData<List<Entry>> = _entries
    var temporaryContent: String = ""

    private val themeManager = ThemeManager(application)
    private val _isDarkTheme = MutableLiveData(themeManager.isDarkTheme())
    val isDarkTheme: LiveData<Boolean> = _isDarkTheme

    val contextStats = MutableLiveData<Map<String, Int>>()
    private val _clinicalSummary = MutableLiveData<ClinicalSummary>()
    val clinicalSummary: LiveData<ClinicalSummary> = _clinicalSummary

    init {
        startListening()
    }

    fun toggleTheme() {
        val newSetting = !(_isDarkTheme.value ?: false)
        _isDarkTheme.value = newSetting
        themeManager.setDarkTheme(newSetting)
    }

    fun startListening() {
        MindLogRepository.listenToEntries { list ->
            _entries.value = list

            val stats = list.groupingBy { it.contextTag }.eachCount()
            contextStats.value = stats

            generateClinicalSummary(list)
        }
    }

    private fun generateClinicalSummary(list: List<Entry>) {
        if (list.isEmpty()) {
            _clinicalSummary.value = ClinicalSummary()
            return
        }

        val topEmotion = list.groupingBy { it.emotionEmoji }.eachCount().maxByOrNull { it.value }?.key ?: "-"
        val topContext = list.groupingBy { it.contextTag }.eachCount().maxByOrNull { it.value }?.key ?: "-"

        val observation = "Se detecta una recurrencia de $topEmotion vinculada a contextos de $topContext. Se sugiere indagar en los detonantes específicos de este entorno."

        _clinicalSummary.value = ClinicalSummary(
            totalEntries = list.size,
            topEmotion = topEmotion,
            topTrigger = topContext,
            observation = observation
        )
    }

    fun getShareableText(): String {
        val summary = _clinicalSummary.value ?: ClinicalSummary()
        return """
            📋 REPORTE CLÍNICO - MINDLOG
            ============================
            PACIENTE: ${summary.patientName}
            PERIODO: ${summary.period}
            
            MÉTRICAS CLAVE:
            - Total Registros: ${summary.totalEntries}
            - Emoción Predominante: ${summary.topEmotion}
            - Disparador Principal: ${summary.topTrigger}
            
            OBSERVACIÓN AUTOMÁTICA:
            ${summary.observation}
            
            Generado por MindLog App.
        """.trimIndent()
    }

    fun saveEntry(emoji: String, context: String) {
        val newEntry = Entry(
            id = System.currentTimeMillis().toString(),
            content = temporaryContent,
            emotionEmoji = emoji,
            contextTag = context,
            date = "Hoy, 14:35"
        )
        MindLogRepository.addEntry(newEntry)
        temporaryContent = ""
    }
}