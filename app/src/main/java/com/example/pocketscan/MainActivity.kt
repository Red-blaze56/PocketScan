package com.example.pocketscan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pocketscan.ui.home.HomeScreen
import com.example.pocketscan.ui.home.HomeViewModel
import com.example.pocketscan.ui.home.sampleDocuments
import com.example.pocketscan.ui.home.toDocumentItem
import com.example.pocketscan.ui.theme.PocketScanTheme
import kotlinx.coroutines.flow.emptyFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketScanTheme {
                val vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
                val docs by vm.documents.collectAsStateWithLifecycle()

                HomeScreen(
                    documents = docs.map { it.toDocumentItem() },
                    messages = vm.messages,
                    onScanned = vm::saveScan,
                )
            }
        }
    }
}
