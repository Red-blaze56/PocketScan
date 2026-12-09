package com.example.pocketscan.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pocketscan.data.DocumentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.collections.List

data class DocumentItem(
    val id: Long,
    val name: String,
    val pageCount: Int,
    val date: String
)

val sampleDocuments = listOf<DocumentItem>(
    DocumentItem(1,"Electricity Bill", 3, "28 Nov 2026"),
    DocumentItem(2,"Admit Card", 2, "26 Jan 2025"),
    DocumentItem(3, "Physics Notes", 58, "2 Feb 2022"),
    DocumentItem(4, "Rashan ki List", 2, "14 Jun, 2026"),
    DocumentItem(5, "Document14", 5, "27 March 2024"),
    DocumentItem(6, "Cheat Codes", 8, "15 Oct 2020"),
    DocumentItem(7, "Coding Notes", 58, "5 Dec 2025"),
    DocumentItem(8, "PAN Card", 1, "31 March 2026")
)

fun DocumentEntity.toDocumentItem(): DocumentItem = DocumentItem(
    id=id,
    name = name,
    pageCount = pageCount,
    date= SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(createdAt)),
)

@Composable
fun DocumentList(documents: List<DocumentItem>,  modifier: Modifier = Modifier){
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ){
        items(documents, {it.id}){ doc ->
            DocumentCard(doc.name, doc.pageCount, doc.date)
        }
    }
}