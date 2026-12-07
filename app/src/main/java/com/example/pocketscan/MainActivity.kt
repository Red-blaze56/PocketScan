package com.example.pocketscan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pocketscan.ui.home.HomeScreen
import com.example.pocketscan.ui.home.sampleDocuments
import com.example.pocketscan.ui.theme.PocketScanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketScanTheme {
                HomeScreen(documents = sampleDocuments)
            }
        }
    }
}
