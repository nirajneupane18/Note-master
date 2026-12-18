package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.util.Xml
import com.example.data.model.AppLanguage
import com.example.data.model.ScanJobItem
import com.example.data.model.ScanStatus
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID
import java.util.zip.ZipInputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class BatchOcrEngine(private val context: Context) {

    private val latinRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }
    private val devanagariRecognizer by lazy {
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    }

    private val _jobs = MutableStateFlow<List<ScanJobItem>>(emptyList())
    val jobs: StateFlow<List<ScanJobItem>> = _jobs.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var activeBatchJob: Job? = null

    fun enqueueUris(
        uris: List<Uri>,
        language: AppLanguage,
        scope: CoroutineScope
    ) {
        if (uris.isEmpty()) return
        val newItems = uris.map { uri ->
            val name = resolveDisplayName(uri)
            val ext = name.substringAfterLast('.', "").lowercase()
            val mime = context.contentResolver.getType(uri) ?: ""
            val type = when {
                ext == "pdf" || mime.contains("pdf") -> "PDF"
                ext == "docx" || mime.contains("wordprocessingml") -> "DOCX"
                ext == "md" -> "MD"
                ext == "txt" || mime.startsWith("text/") -> "TXT"
                else -> "IMAGE"
            }
            ScanJobItem(
                id = UUID.randomUUID().toString(),
                uriString = uri.toString(),
                displayName = name,
                fileType = type,
                status = ScanStatus.QUEUED
            )
        }
        _jobs.update { it + newItems }
        startProcessingPending(language, scope)
    }

    fun pause() {
        _isPaused.value = true
    }

    fun resume(language: AppLanguage, scope: CoroutineScope) {
        _isPaused.value = false
        if (!_isRunning.value) {
            startProcessingPending(language, scope)
        }
    }

    fun retryFailed(language: AppLanguage, scope: CoroutineScope) {
        _jobs.update { list ->
            list.map { item ->
                if (item.status == ScanStatus.RETRY) {
                    item.copy(status = ScanStatus.QUEUED, errorMessage = null, progress = 0f)
                } else item
            }
        }
        _isPaused.value = false
        startProcessingPending(language, scope)
    }

    fun cancelAll() {
        activeBatchJob?.cancel()
        _isRunning.value = false
        _isPaused.value = false
        _jobs.value = emptyList()
    }

    fun removeJob(id: String) {
        _jobs.update { list -> list.filterNot { it.id == id } }
    }

    private fun startProcessingPending(language: AppLanguage, scope: CoroutineScope) {
        if (_isRunning.value) return
        activeBatchJob = scope.launch(Dispatchers.Default) {
            _isRunning.value = true
            try {
                // Adaptive concurrency based on CPU cores: 2-4 parallel workers
                val workerCount = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
                val semaphore = Semaphore(workerCount)

                while (true) {
                    while (_isPaused.value) {
                        delay(250)
                    }
                    val queued = _jobs.value.filter { it.status == ScanStatus.QUEUED }
                    if (queued.isEmpty()) break

                    queued.map { item ->
                        async {
                            semaphore.withPermit {
                                while (_isPaused.value) {
                                    delay(250)
                                }
                                processSingleItem(item, language)
                            }
                        }
                    }.awaitAll()
                }
            } finally {
                _isRunning.value = false
            }
        }
    }

    private suspend fun processSingleItem(item: ScanJobItem, language: AppLanguage) {
        updateItem(item.id) { it.copy(status = ScanStatus.SCANNING, progress = 0.25f) }
        try {
            val uri = Uri.parse(item.uriString)
            val rawText = when (item.fileType) {
                "TXT", "MD" -> readPlainText(uri)
                "DOCX" -> readDocxText(uri)
                "PDF" -> extractPdfTextViaRenderer(uri, language) { frac ->
                    updateItem(item.id) { it.copy(progress = 0.25f + frac * 0.55f) }
                }
                else -> extractImageOcr(uri, language)
            }

            updateItem(item.id) { it.copy(status = ScanStatus.FORMATTING, progress = 0.88f) }
            val cleaned = NlpStudyEngine.cleanOcrText(rawText)
            if (cleaned.isBlank()) {
                updateItem(item.id) {
                    it.copy(
                        status = ScanStatus.RETRY,
                        progress = 0f,
                        errorMessage = "No readable text detected"
                    )
                }
            } else {
                updateItem(item.id) {
                    it.copy(
                        status = ScanStatus.DONE,
                        progress = 1f,
                        extractedText = cleaned,
                        errorMessage = null
                    )
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            updateItem(item.id) {
                it.copy(
                    status = ScanStatus.RETRY,
                    progress = 0f,
                    errorMessage = e.localizedMessage ?: "Scan error"
                )
            }
        }
    }

    private fun updateItem(id: String, transform: (ScanJobItem) -> ScanJobItem) {
        _jobs.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    private suspend fun readPlainText(uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).readText()
        } ?: ""
    }

    private suspend fun readDocxText(uri: Uri): String = withContext(Dispatchers.IO) {
        val sb = StringBuilder()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (entry.name == "word/document.xml") {
                        val parser = Xml.newPullParser()
                        parser.setInput(zis, "UTF-8")
                        var event = parser.eventType
                        while (event != XmlPullParser.END_DOCUMENT) {
                            when (event) {
                                XmlPullParser.START_TAG -> {
                                    if (parser.name == "p" && sb.isNotEmpty()) sb.append('\n')
                                    if (parser.name == "t") {
                                        sb.append(parser.nextText())
                                    }
                                }
                            }
                            event = parser.next()
                        }
                        break
                    }
                    entry = zis.nextEntry
                }
            }
        }
        sb.toString()
    }

    private suspend fun extractImageOcr(uri: Uri, language: AppLanguage): String =
        withContext(Dispatchers.IO) {
            val bitmap = decodeScaledBitmap(uri, 2000)
                ?: throw IllegalStateException("Unable to decode image")
            try {
                runMlKitOcr(bitmap, language)
            } finally {
                bitmap.recycle()
            }
        }

    private suspend fun extractPdfTextViaRenderer(
        uri: Uri,
        language: AppLanguage,
        onPageProgress: (Float) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val pfd: ParcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
            ?: throw IllegalStateException("Cannot open PDF")
        val sb = StringBuilder()
        pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                val total = renderer.pageCount.coerceAtMost(35)
                for (i in 0 until total) {
                    renderer.openPage(i).use { page ->
                        val width = (page.width * 2).coerceIn(800, 1800)
                        val height = (page.height * 2).coerceIn(1000, 2400)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bmp)
                        canvas.drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        try {
                            val pageText = runMlKitOcr(bmp, language)
                            if (pageText.isNotBlank()) {
                                if (total > 1) sb.append("--- Page ${i + 1} ---\n")
                                sb.append(pageText).append("\n\n")
                            }
                        } finally {
                            bmp.recycle()
                        }
                    }
                    onPageProgress((i + 1).toFloat() / total.coerceAtLeast(1))
                }
            }
        }
        sb.toString()
    }

    private suspend fun runMlKitOcr(bitmap: Bitmap, language: AppLanguage): String {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val primary = if (language == AppLanguage.EN) latinRecognizer else devanagariRecognizer
        val primaryText = recognizeWithClient(primary, inputImage)
        if (primaryText.isNotBlank()) return primaryText
        val fallback = if (language == AppLanguage.EN) devanagariRecognizer else latinRecognizer
        return recognizeWithClient(fallback, inputImage)
    }

    private suspend fun recognizeWithClient(
        recognizer: com.google.mlkit.vision.text.TextRecognizer,
        image: InputImage
    ): String = suspendCancellableCoroutine { cont ->
        recognizer.process(image)
            .addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result.text ?: "")
            }
            .addOnFailureListener { e ->
                if (cont.isActive) cont.resumeWithException(e)
            }
    }

    private fun decodeScaledBitmap(uri: Uri, maxDim: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
        var sampleSize = 1
        while (opts.outWidth / sampleSize > maxDim || opts.outHeight / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        }
    }

    private fun resolveDisplayName(uri: Uri): String {
        var name = "Document_${System.currentTimeMillis() % 10000}"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(idx) ?: name
            }
        }
        return name
    }
}
