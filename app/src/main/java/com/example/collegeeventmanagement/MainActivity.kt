package com.example.collegeeventmanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.collegeeventmanagement.ui.navigation.CollegeEventApp
import com.example.collegeeventmanagement.ui.theme.CollegeeventmanagementTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CollegeeventmanagementTheme {
                CollegeEventApp()
            }
        }
    }
}
