package com.example.pocketscan.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pocketscan.PocketScanApp
import com.example.pocketscan.data.DocumentEntity
import com.example.pocketscan.data.DocumentRepository
import com.example.pocketscan.scan.ScanResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: DocumentRepository) : ViewModel() {

    /** The live list of documents, newest first. */
    val documents: StateFlow<List<DocumentEntity>> = repository.documents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** One-off messages for the snackbar ("Saved", "Could not save"). */
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun saveScan(scan: ScanResult) {
        viewModelScope.launch {
            try {
                repository.saveScan(scan)
                val pages = if (scan.pageCount == 1) "1 page" else "${scan.pageCount} pages"
                _messages.send("Saved $pages")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _messages.send("Could not save: ${e.message}")
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PocketScanApp
                HomeViewModel(app.container.documentRepository)
            }
        }
    }
}