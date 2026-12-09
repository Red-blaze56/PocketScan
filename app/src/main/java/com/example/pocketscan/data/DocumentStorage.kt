package com.example.pocketscan.data

import android.content.Context
import android.net.Uri
import com.example.pocketscan.scan.ScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/** Keeps scanned pages and PDFs in the app's private folder: filesDir/docs/<folderName>/ */
class DocumentStorage(private val context: Context) {

    private val docsDir = File(context.filesDir, "docs")

    /** Copies a fresh scan into a new folder and returns that folder's name. */
    suspend fun saveScan(scan: ScanResult): String = withContext(Dispatchers.IO) {
        val folderName = UUID.randomUUID().toString()
        val folder = File(docsDir, folderName)
        folder.mkdirs()
        try {
            scan.pageImages.forEachIndexed { index, uri ->
                copy(uri, File(folder, pageFileName(index)))
            }
            scan.pdf?.let { copy(it, File(folder, PDF_NAME)) }
        } catch (e: Exception) {
            folder.deleteRecursively()   // don't leave half a document behind
            throw e
        }
        folderName                       // last line of the block = the return value
    }

    fun pageFile(folderName: String, index: Int) = File(File(docsDir, folderName), pageFileName(index))

    fun pdfFile(folderName: String) = File(File(docsDir, folderName), PDF_NAME)

    suspend fun delete(folderName: String) = withContext(Dispatchers.IO) {
        File(docsDir, folderName).deleteRecursively()
    }

    private fun copy(from: Uri, to: File) {
        val input = context.contentResolver.openInputStream(from)
            ?: throw IOException("Could not read $from")
        input.use { inp ->
            to.outputStream().use { out -> inp.copyTo(out) }
        }
    }

    private fun pageFileName(index: Int) =
        "page_" + (index + 1).toString().padStart(3, '0') + ".jpg"

    companion object {
        private const val PDF_NAME = "document.pdf"
    }
}