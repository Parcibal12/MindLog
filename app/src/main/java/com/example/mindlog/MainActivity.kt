package com.example.mindlog

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.fragment.app.FragmentActivity
import com.example.mindlog.ui.MindLogApp
import com.example.mindlog.ui.theme.MindLogTheme
import com.example.mindlog.viewmodel.MainViewModel
import com.google.firebase.FirebaseApp

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.observeAsState(initial = false)

            MindLogTheme(darkTheme = isDarkTheme) {
                MindLogApp(viewModel)
            }
        }
    }
}