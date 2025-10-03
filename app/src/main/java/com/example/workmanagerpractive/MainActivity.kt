package com.example.workmanagerpractive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.workmanagerpractive.ui.theme.WorkmanagerpractiveTheme
import com.google.firebase.Firebase
import com.google.firebase.initialize

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val firebase = Firebase.initialize(this)
        enableEdgeToEdge()
        setContent {
            WorkmanagerpractiveTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    UploadVideoOrFile(
                        modifier = Modifier.padding(innerPadding), this
                    )
                }
            }
        }
    }
}
