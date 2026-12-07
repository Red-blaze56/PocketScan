package com.example.pocketscan.scan

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult

data class ScanResult(
    val pageImages: List<Uri>,  // one JPEG per page, in order
    val pdf: Uri?,              // all pages combined into one PDF
    val pageCount: Int,
)

/**
 * Sets up Google's document scanner and returns a function that opens it.
 *
 * Usage, inside a @Composable:

 *     val startScan = rememberDocumentScanner(
 *         onScanned = { result -> /* use result.pageCount, result.pdf, ... */ },
 *         onError = { message -> /* show the message */ },
 *     )
 *     Button(onClick = { startScan() }) { ... }

 * If the user backs out of the scanner without finishing, neither callback runs.
 */

@Composable
fun rememberDocumentScanner( onScanned: (ScanResult) -> Unit, onError: (String) -> Unit, ): () -> Unit {
    // Skip Play Services setup in Compose Preview
    if (LocalInspectionMode.current) return {}

    val context = LocalContext.current

    // Always call the newest callbacks, even if the screen redraws with new ones.
    val currentOnScanned by rememberUpdatedState(onScanned)
    val currentOnError by rememberUpdatedState(onError)

    val scanner = remember {
        val options = GmsDocumentScannerOptions.Builder()
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .setGalleryImportAllowed(true)
            .setPageLimit(100)
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG,
                GmsDocumentScannerOptions.RESULT_FORMAT_PDF,
            )
            .build()
        GmsDocumentScanning.getClient(options)
    }

    // Opens the scanner screen and receives its result when the user taps Save/Done.
    val launcher = rememberLauncherForActivityResult( ActivityResultContracts.StartIntentSenderForResult())
    { activityResult ->
        if (activityResult.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult

        val scan = GmsDocumentScanningResult.fromActivityResultIntent(activityResult.data)
        if (scan == null) {
            currentOnError("The scanner returned no pages")
            return@rememberLauncherForActivityResult
        }
        val pages = scan.pages.orEmpty().map { it.imageUri }
        currentOnScanned(
            ScanResult(
                pageImages = pages,
                pdf = scan.pdf?.uri,
                pageCount = scan.pdf?.pageCount ?: pages.size,
            )
        )
    }

    return remember(scanner, launcher, context) {
        {
            val activity = context.findActivity()
            if (activity == null) {
                currentOnError("Could not open the scanner")
            } else {
                scanner.getStartScanIntent(activity)
                    .addOnSuccessListener { intentSender ->
                        launcher.launch(IntentSenderRequest.Builder(intentSender).build())
                    }
                    .addOnFailureListener { e ->
                        currentOnError(e.message ?: "Could not open the scanner")
                    }
            }
        }
    }
}

/** Walks up from a Compose Context to the Activity (screen window) that holds it. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
