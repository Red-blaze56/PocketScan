package com.example.pocketscan

import android.content.Context
import com.example.pocketscan.data.DocumentRepository
import com.example.pocketscan.data.DocumentStorage
import com.example.pocketscan.data.PocketScanDatabase

/** Creates the app's long-lived objects once, so everyone shares the same ones. */
class AppContainer(context: Context) {
    private val database = PocketScanDatabase.create(context)
    private val storage = DocumentStorage(context)
    val documentRepository = DocumentRepository(database.documentDao(), storage)
}