package com.example.pocketscan.data

import com.example.pocketscan.scan.ScanResult
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DocumentRepository(
    private val dao: DocumentDao,
    private val storage: DocumentStorage,
) {
    val documents: Flow<List<DocumentEntity>> = dao.observeAll()

    suspend fun saveScan(scan: ScanResult, folderId: Long? = null): Long {
        val storageFolder = storage.saveScan(scan)
        val now = System.currentTimeMillis()
        return try {
            dao.insert(
                DocumentEntity(
                    name = defaultName(now),
                    folderId = folderId,
                    storageFolder = storageFolder,
                    pageCount = scan.pageCount,
                    hasPdf = scan.pdf != null,
                    createdAt = now,
                )
            )
        } catch (e: Exception) {
            storage.delete(storageFolder)   // row failed → remove the files too
            throw e
        }
    }

    suspend fun delete(doc: DocumentEntity) {
        dao.delete(doc)
        storage.delete(doc.storageFolder)
    }

    private fun defaultName(time: Long): String =
        "Scan " + SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(time))
}