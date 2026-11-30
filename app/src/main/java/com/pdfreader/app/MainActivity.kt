package com.pdfreader.app

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.IOException
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.Executors
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private enum class ReaderThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

private enum class AnnotationMode {
    HIGHLIGHT,
    PEN
}

private data class PageAnnotation(
    val mode: AnnotationMode,
    val points: List<Offset>
)

class MainActivity : ComponentActivity() {
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private var openDocumentLauncher: ActivityResultLauncher<Array<String>>? = null
    private var mergeDocumentsLauncher: ActivityResultLauncher<Array<String>>? = null
    private var createMergedPdfLauncher: ActivityResultLauncher<String>? = null
    private var splitDocumentLauncher: ActivityResultLauncher<Array<String>>? = null
    private var createSplitPdfLauncher: ActivityResultLauncher<String>? = null
    private var exportDocumentLauncher: ActivityResultLauncher<Array<String>>? = null
    private var exportFolderLauncher: ActivityResultLauncher<Uri?>? = null
    private var pendingMergeUris: List<Uri> = emptyList()
    private var splitSourceUri: Uri? = null
    private var pendingSplitRange: IntRange? = null
    private var exportSourceUri: Uri? = null
    private var pendingExportRange: IntRange? = null
    private val displayedPage = mutableStateOf<Bitmap?>(null)
    private val documentInfo = mutableStateOf("")
    private val errorMessage = mutableStateOf("")
    private val currentPage = mutableStateOf(0)
    private val pageCount = mutableStateOf(0)
    private val zoomLevel = mutableStateOf(1f)
    private val bookmarkedPages = mutableStateOf<Set<Int>>(emptySet())
    private val searchQuery = mutableStateOf("")
    private val searchResults = mutableStateOf<List<Int>>(emptyList())
    private val searchResultIndex = mutableStateOf(-1)
    private val searchStatus = mutableStateOf("")
    private val themeMode = mutableStateOf(ReaderThemeMode.SYSTEM)
    private val pageAnnotations = mutableStateOf<List<PageAnnotation>>(emptyList())
    private val annotationMode = mutableStateOf<AnnotationMode?>(null)
    private val annotationStatus = mutableStateOf("")
    private val mergeStatus = mutableStateOf("")
    private val mergeInProgress = mutableStateOf(false)
    private val splitPageCount = mutableStateOf(0)
    private val splitStartPage = mutableStateOf("1")
    private val splitEndPage = mutableStateOf("")
    private val splitStatus = mutableStateOf("")
    private val splitInProgress = mutableStateOf(false)
    private val exportPageCount = mutableStateOf(0)
    private val exportStartPage = mutableStateOf("1")
    private val exportEndPage = mutableStateOf("")
    private val exportStatus = mutableStateOf("")
    private val exportInProgress = mutableStateOf(false)
    private val searchExecutor = Executors.newSingleThreadExecutor()
    private val mergeExecutor = Executors.newSingleThreadExecutor()
    private var openDocumentUri: android.net.Uri? = null
    private val preferences by lazy {
        getSharedPreferences("pdf_reader_state", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingMergeUris = savedInstanceState
            ?.getStringArrayList("pending_merge_uris")
            ?.map(Uri::parse)
            ?: emptyList()
        splitSourceUri = savedInstanceState?.getString("split_source_uri")?.let(Uri::parse)
        splitPageCount.value = savedInstanceState?.getInt("split_page_count") ?: 0
        splitStartPage.value = savedInstanceState?.getString("split_start_page") ?: "1"
        splitEndPage.value = savedInstanceState?.getString("split_end_page") ?: ""
        pendingSplitRange = savedInstanceState?.let { state ->
            val start = state.getInt("pending_split_start", 0)
            val end = state.getInt("pending_split_end", 0)
            if (start > 0 && end >= start) start..end else null
        }
        exportSourceUri = savedInstanceState?.getString("export_source_uri")?.let(Uri::parse)
        exportPageCount.value = savedInstanceState?.getInt("export_page_count") ?: 0
        exportStartPage.value = savedInstanceState?.getString("export_start_page") ?: "1"
        exportEndPage.value = savedInstanceState?.getString("export_end_page") ?: ""
        pendingExportRange = savedInstanceState?.let { state ->
            val start = state.getInt("pending_export_start", 0)
            val end = state.getInt("pending_export_end", 0)
            if (start > 0 && end >= start) start..end else null
        }
        themeMode.value = loadThemeMode()
        applySystemBarTheme(themeMode.value)
        PDFBoxResourceLoader.init(applicationContext)

        openDocumentLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                openPdf(uri)
            }
        }

        createMergedPdfLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri ->
            val sourceUris = pendingMergeUris
            pendingMergeUris = emptyList()
            if (uri != null && sourceUris.size >= 2) {
                mergePdfs(sourceUris, uri)
            }
        }

        splitDocumentLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    splitSourceUri = uri
                    splitPageCount.value = 0
                    splitStartPage.value = "1"
                    splitEndPage.value = ""
                    inspectSplitPdf(uri)
                } catch (_: SecurityException) {
                    splitStatus.value = getString(R.string.split_access_error)
                }
            }
        }

        createSplitPdfLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri ->
            val sourceUri = splitSourceUri
            val pageRange = pendingSplitRange
            pendingSplitRange = null
            if (uri != null && sourceUri != null && pageRange != null) {
                splitPdf(sourceUri, pageRange, uri)
            }
        }

        exportDocumentLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                exportSourceUri = uri
                exportPageCount.value = 0
                exportStartPage.value = "1"
                exportEndPage.value = ""
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    inspectExportPdf(uri)
                } catch (_: SecurityException) {
                    exportStatus.value = getString(R.string.export_access_error)
                }
            }
        }

        exportFolderLauncher = registerForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { treeUri ->
            val sourceUri = exportSourceUri
            val pageRange = pendingExportRange
            pendingExportRange = null
            if (treeUri != null && sourceUri != null && pageRange != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        treeUri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                    exportPages(sourceUri, treeUri, pageRange)
                } catch (_: SecurityException) {
                    exportStatus.value = getString(R.string.export_access_error)
                }
            }
        }

        mergeDocumentsLauncher = registerForActivityResult(
            ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isEmpty()) {
                mergeStatus.value = ""
                return@registerForActivityResult
            }
            if (uris.size < 2) {
                mergeStatus.value = getString(R.string.merge_need_two_pdfs)
                return@registerForActivityResult
            }
            try {
                uris.forEach { uri ->
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                pendingMergeUris = uris
                createMergedPdfLauncher?.launch(getString(R.string.merge_default_name))
            } catch (_: SecurityException) {
                mergeStatus.value = getString(R.string.merge_access_error)
            }
        }

        setContent {
            val colorScheme = when (themeMode.value) {
                ReaderThemeMode.SYSTEM -> if (isSystemInDarkTheme()) {
                    darkColorScheme()
                } else {
                    lightColorScheme()
                }
                ReaderThemeMode.LIGHT -> lightColorScheme()
                ReaderThemeMode.DARK -> darkColorScheme()
            }
            MaterialTheme(colorScheme = colorScheme) {
                PdfReaderApp(
                    onThemeModeChange = ::setThemeMode,
                    pageBitmap = displayedPage.value,
                    documentInfo = documentInfo.value,
                    errorMessage = errorMessage.value,
                    currentPage = currentPage.value,
                    pageCount = pageCount.value,
                    zoomLevel = zoomLevel.value,
                    onOpenPdf = {
                        errorMessage.value = ""
                        openDocumentLauncher?.launch(arrayOf("application/pdf"))
                    },
                    onPreviousPage = {
                        if (currentPage.value > 0) {
                            renderPage(currentPage.value - 1)
                        }
                    },
                    onNextPage = {
                        if (currentPage.value + 1 < pageCount.value) {
                            renderPage(currentPage.value + 1)
                        }
                    },
                    onZoomIn = {
                        zoomLevel.value = (zoomLevel.value + 0.5f).coerceAtMost(3f)
                    },
                    onZoomOut = {
                        zoomLevel.value = (zoomLevel.value - 0.5f).coerceAtLeast(0.5f)
                    },
                    bookmarkedPages = bookmarkedPages.value,
                    onToggleBookmark = {
                        if (pageCount.value > 0) {
                            toggleBookmark(currentPage.value)
                        }
                    },
                    onOpenBookmark = { index ->
                        if (index in 0 until pageCount.value) {
                            renderPage(index)
                        }
                    },
                    searchQuery = searchQuery.value,
                    onSearchQueryChange = { value ->
                        searchQuery.value = value
                    },
                    searchStatus = searchStatus.value,
                    searchResults = searchResults.value,
                    searchResultIndex = searchResultIndex.value,
                    onSearch = ::searchText,
                    onPreviousSearchResult = {
                        moveToSearchResult(searchResultIndex.value - 1)
                    },
                    onNextSearchResult = {
                        moveToSearchResult(searchResultIndex.value + 1)
                    },
                    pageAnnotations = pageAnnotations.value,
                    annotationMode = annotationMode.value,
                    annotationStatus = annotationStatus.value,
                    onAnnotationModeChange = { mode ->
                        annotationMode.value = mode
                    },
                    onAddAnnotation = ::addAnnotation,
                    onUndoAnnotation = ::undoAnnotation,
                    mergeStatus = mergeStatus.value,
                    mergeInProgress = mergeInProgress.value,
                    onMergePdfs = ::selectPdfsToMerge,
                    splitPageCount = splitPageCount.value,
                    splitStartPage = splitStartPage.value,
                    splitEndPage = splitEndPage.value,
                    splitStatus = splitStatus.value,
                    splitInProgress = splitInProgress.value,
                    onSelectSplitPdf = ::selectPdfToSplit,
                    onSplitStartPageChange = { splitStartPage.value = it.filter(Char::isDigit) },
                    onSplitEndPageChange = { splitEndPage.value = it.filter(Char::isDigit) },
                    onSaveSplitPdf = ::requestSplitDestination,
                    exportPageCount = exportPageCount.value,
                    exportStartPage = exportStartPage.value,
                    exportEndPage = exportEndPage.value,
                    exportStatus = exportStatus.value,
                    exportInProgress = exportInProgress.value,
                    onSelectExportPdf = ::selectPdfToExport,
                    onExportStartPageChange = { exportStartPage.value = it.filter(Char::isDigit) },
                    onExportEndPageChange = { exportEndPage.value = it.filter(Char::isDigit) },
                    onExportPages = ::requestExportFolder
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putStringArrayList(
            "pending_merge_uris",
            ArrayList(pendingMergeUris.map(Uri::toString))
        )
        outState.putString("split_source_uri", splitSourceUri?.toString())
        outState.putInt("split_page_count", splitPageCount.value)
        outState.putString("split_start_page", splitStartPage.value)
        outState.putString("split_end_page", splitEndPage.value)
        pendingSplitRange?.let { range ->
            outState.putInt("pending_split_start", range.first)
            outState.putInt("pending_split_end", range.last)
        }
        outState.putString("export_source_uri", exportSourceUri?.toString())
        outState.putInt("export_page_count", exportPageCount.value)
        outState.putString("export_start_page", exportStartPage.value)
        outState.putString("export_end_page", exportEndPage.value)
        pendingExportRange?.let { range ->
            outState.putInt("pending_export_start", range.first)
            outState.putInt("pending_export_end", range.last)
        }
        super.onSaveInstanceState(outState)
    }

    private fun openPdf(uri: android.net.Uri) {
        closePdf()
        openDocumentUri = uri

        try {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            val descriptor = contentResolver.openFileDescriptor(uri, "r")
                ?: throw IllegalStateException("Cannot open document")
            val renderer = PdfRenderer(descriptor)

            fileDescriptor = descriptor
            pdfRenderer = renderer

            if (renderer.pageCount == 0) {
                throw IllegalStateException("Document has no pages")
            }
            pageCount.value = renderer.pageCount
            zoomLevel.value = 1f
            bookmarkedPages.value = loadBookmarks(uri)
            val savedPage = preferences.getInt(lastPageKey(uri), 0)
                .coerceIn(0, renderer.pageCount - 1)
            renderPage(savedPage)
        } catch (_: SecurityException) {
            closePdf()
            errorMessage.value = getString(R.string.open_pdf_error_permission)
        } catch (_: IOException) {
            closePdf()
            errorMessage.value = getString(R.string.open_pdf_error)
        } catch (_: IllegalArgumentException) {
            closePdf()
            errorMessage.value = getString(R.string.open_pdf_error)
        } catch (_: IllegalStateException) {
            closePdf()
            errorMessage.value = getString(R.string.open_pdf_error)
        } catch (_: OutOfMemoryError) {
            closePdf()
            errorMessage.value = getString(R.string.open_pdf_error)
        }
    }

    private fun renderPage(index: Int) {
        val renderer = pdfRenderer ?: return
        if (index < 0 || index >= renderer.pageCount) return

        try {
            val page = renderer.openPage(index)
            val sourceWidth = page.width
            val sourceHeight = page.height
            val maxSide = 1600
            val scale = minOf(
                maxSide.toFloat() / sourceWidth,
                maxSide.toFloat() / sourceHeight,
                1f
            )
            val targetWidth = (sourceWidth * scale).toInt().coerceAtLeast(1)
            val targetHeight = (sourceHeight * scale).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)

            try {
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            } finally {
                page.close()
            }

            displayedPage.value?.recycle()
            displayedPage.value = bitmap
            currentPage.value = index
            documentInfo.value = "${index + 1} / ${renderer.pageCount}"
            openDocumentUri?.let { uri ->
                preferences.edit()
                    .putInt(lastPageKey(uri), index)
                    .apply()
                annotationStatus.value = ""
                pageAnnotations.value = loadAnnotations(uri, index)
            }
        } catch (_: IllegalStateException) {
            errorMessage.value = getString(R.string.open_pdf_error)
        } catch (_: IllegalArgumentException) {
            errorMessage.value = getString(R.string.open_pdf_error)
        } catch (_: OutOfMemoryError) {
            errorMessage.value = getString(R.string.open_pdf_error)
        }
    }

    private fun closePdf() {
        pdfRenderer?.close()
        pdfRenderer = null
        fileDescriptor?.close()
        fileDescriptor = null
        displayedPage.value?.recycle()
        displayedPage.value = null
        documentInfo.value = ""
        pageCount.value = 0
        currentPage.value = 0
        zoomLevel.value = 1f
        openDocumentUri = null
        bookmarkedPages.value = emptySet()
        searchQuery.value = ""
        searchResults.value = emptyList()
        searchResultIndex.value = -1
        searchStatus.value = ""
        pageAnnotations.value = emptyList()
        annotationMode.value = null
        annotationStatus.value = ""
    }

    private fun loadThemeMode(): ReaderThemeMode =
        when (preferences.getString("theme_mode", "system")) {
            "light" -> ReaderThemeMode.LIGHT
            "dark" -> ReaderThemeMode.DARK
            else -> ReaderThemeMode.SYSTEM
        }

    private fun setThemeMode(mode: ReaderThemeMode) {
        themeMode.value = mode
        preferences.edit()
            .putString("theme_mode", mode.name.lowercase(Locale.ROOT))
            .apply()
        applySystemBarTheme(mode)
    }

    private fun applySystemBarTheme(mode: ReaderThemeMode) {
        val style = when (mode) {
            ReaderThemeMode.SYSTEM -> SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
            ReaderThemeMode.LIGHT -> SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
            ReaderThemeMode.DARK -> SystemBarStyle.dark(Color.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = style,
            navigationBarStyle = style
        )
    }

    private fun annotationsKey(uri: android.net.Uri, page: Int): String =
        "annotations:${uri}:$page"

    private fun loadAnnotations(uri: android.net.Uri, page: Int): List<PageAnnotation> {
        val saved = preferences.getString(annotationsKey(uri, page), null) ?: return emptyList()
        return try {
            val annotations = JSONArray(saved)
            buildList {
                for (index in 0 until annotations.length()) {
                    val annotation = annotations.getJSONObject(index)
                    val mode = when (annotation.getString("mode")) {
                        "HIGHLIGHT" -> AnnotationMode.HIGHLIGHT
                        "PEN" -> AnnotationMode.PEN
                        else -> throw JSONException("Unknown annotation mode")
                    }
                    val savedPoints = annotation.getJSONArray("points")
                    val points = buildList {
                        for (pointIndex in 0 until savedPoints.length()) {
                            val point = savedPoints.getJSONArray(pointIndex)
                            val x = point.getDouble(0).toFloat()
                            val y = point.getDouble(1).toFloat()
                            if (x.isFinite() && y.isFinite() && x in 0f..1f && y in 0f..1f) {
                                add(Offset(x, y))
                            }
                        }
                    }
                    if (points.size > 1) {
                        add(PageAnnotation(mode, points))
                    }
                }
            }
        } catch (_: JSONException) {
            annotationStatus.value = getString(R.string.annotation_load_error)
            emptyList()
        }
    }

    private fun addAnnotation(mode: AnnotationMode, points: List<Offset>) {
        val uri = openDocumentUri ?: return
        if (points.size < 2) return
        val updated = pageAnnotations.value + PageAnnotation(mode, points)
        pageAnnotations.value = updated
        saveAnnotations(uri, currentPage.value, updated)
        annotationStatus.value = ""
    }

    private fun undoAnnotation() {
        val uri = openDocumentUri ?: return
        val updated = pageAnnotations.value.dropLast(1)
        pageAnnotations.value = updated
        saveAnnotations(uri, currentPage.value, updated)
    }

    private fun saveAnnotations(
        uri: android.net.Uri,
        page: Int,
        annotations: List<PageAnnotation>
    ) {
        val saved = JSONArray()
        annotations.forEach { annotation ->
            val points = JSONArray()
            annotation.points.forEach { point ->
                points.put(JSONArray().put(point.x.toDouble()).put(point.y.toDouble()))
            }
            saved.put(
                JSONObject()
                    .put("mode", annotation.mode.name)
                    .put("points", points)
            )
        }
        preferences.edit()
            .putString(annotationsKey(uri, page), saved.toString())
            .apply()
    }

    private fun selectPdfsToMerge() {
        if (mergeInProgress.value) return
        mergeStatus.value = ""
        mergeDocumentsLauncher?.launch(arrayOf("application/pdf"))
    }

    private fun mergePdfs(sourceUris: List<Uri>, destinationUri: Uri) {
        mergeInProgress.value = true
        mergeStatus.value = getString(R.string.merge_in_progress)
        mergeExecutor.execute {
            val temporaryFiles = mutableListOf<File>()
            var status = getString(R.string.merge_error)
            try {
                val merger = PDFMergerUtility()
                sourceUris.forEach { sourceUri ->
                    val temporaryFile = File.createTempFile("pdf_merge_", ".pdf", cacheDir)
                    temporaryFiles.add(temporaryFile)
                    val input = contentResolver.openInputStream(sourceUri)
                        ?: throw IOException("Unable to read selected PDF")
                    input.use { source ->
                        FileOutputStream(temporaryFile).use { output ->
                            source.copyTo(output)
                        }
                    }
                    merger.addSource(temporaryFile)
                }

                val output = contentResolver.openOutputStream(destinationUri, "w")
                    ?: throw IOException("Unable to write merged PDF")
                output.use { destination ->
                    merger.setDestinationStream(destination)
                    merger.mergeDocuments(
                        MemoryUsageSetting.setupTempFileOnly().setTempDir(cacheDir)
                    )
                }
                status = getString(R.string.merge_success)
            } catch (_: IOException) {
                status = getString(R.string.merge_error)
            } catch (_: SecurityException) {
                status = getString(R.string.merge_access_error)
            } catch (_: IllegalStateException) {
                status = getString(R.string.merge_error)
            } catch (_: IllegalArgumentException) {
                status = getString(R.string.merge_error)
            } catch (_: OutOfMemoryError) {
                status = getString(R.string.merge_error)
            } finally {
                temporaryFiles.forEach { file ->
                    if (file.exists() && !file.delete()) {
                        status = getString(R.string.merge_cleanup_error)
                    }
                }
                runOnUiThread {
                    mergeStatus.value = status
                    mergeInProgress.value = false
                }
            }
        }
    }

    private fun selectPdfToSplit() {
        if (splitInProgress.value) return
        splitStatus.value = ""
        splitDocumentLauncher?.launch(arrayOf("application/pdf"))
    }

    private fun inspectSplitPdf(sourceUri: Uri) {
        splitInProgress.value = true
        splitStatus.value = getString(R.string.split_inspecting)
        mergeExecutor.execute {
            var status = getString(R.string.split_error)
            var temporaryFile: File? = null
            var discoveredPageCount = 0
            try {
                temporaryFile = File.createTempFile("pdf_split_", ".pdf", cacheDir)
                val input = contentResolver.openInputStream(sourceUri)
                    ?: throw IOException("Unable to read selected PDF")
                input.use { source ->
                    FileOutputStream(temporaryFile).use { output ->
                        source.copyTo(output)
                    }
                }
                PDDocument.load(
                    temporaryFile,
                    MemoryUsageSetting.setupTempFileOnly().setTempDir(cacheDir)
                ).use { document ->
                    discoveredPageCount = document.numberOfPages
                    if (discoveredPageCount < 1) {
                        throw IOException("Selected PDF has no pages")
                    }
                }
                status = ""
            } catch (_: SecurityException) {
                status = getString(R.string.split_access_error)
            } catch (_: IOException) {
                status = getString(R.string.split_error)
            } catch (_: IllegalStateException) {
                status = getString(R.string.split_error)
            } catch (_: IllegalArgumentException) {
                status = getString(R.string.split_error)
            } catch (_: OutOfMemoryError) {
                status = getString(R.string.split_error)
            } finally {
                if (temporaryFile?.exists() == true && !temporaryFile.delete()) {
                    status = getString(R.string.split_cleanup_error)
                }
                runOnUiThread {
                    splitPageCount.value = discoveredPageCount
                    if (discoveredPageCount > 0 && splitEndPage.value.isEmpty()) {
                        splitEndPage.value = discoveredPageCount.toString()
                    }
                    splitStatus.value = status
                    splitInProgress.value = false
                }
            }
        }
    }

    private fun requestSplitDestination() {
        if (splitInProgress.value) return
        if (splitSourceUri == null) return
        val start = splitStartPage.value.toIntOrNull()
        val end = splitEndPage.value.toIntOrNull()
        if (start == null || end == null || start < 1 || end < start || end > splitPageCount.value) {
            splitStatus.value = getString(R.string.split_invalid_range)
            return
        }
        pendingSplitRange = start..end
        splitStatus.value = ""
        createSplitPdfLauncher?.launch(getString(R.string.split_default_name))
    }

    private fun splitPdf(sourceUri: Uri, pageRange: IntRange, destinationUri: Uri) {
        splitInProgress.value = true
        splitStatus.value = getString(R.string.split_in_progress)
        mergeExecutor.execute {
            var status = getString(R.string.split_error)
            var temporaryFile: File? = null
            try {
                temporaryFile = File.createTempFile("pdf_split_", ".pdf", cacheDir)
                val input = contentResolver.openInputStream(sourceUri)
                    ?: throw IOException("Unable to read selected PDF")
                input.use { source ->
                    FileOutputStream(temporaryFile).use { output ->
                        source.copyTo(output)
                    }
                }
                PDDocument.load(
                    temporaryFile,
                    MemoryUsageSetting.setupTempFileOnly().setTempDir(cacheDir)
                ).use { sourceDocument ->
                    if (pageRange.first < 1 || pageRange.last > sourceDocument.numberOfPages) {
                        throw IllegalArgumentException("Selected page range is invalid")
                    }
                    PDDocument(
                        MemoryUsageSetting.setupTempFileOnly().setTempDir(cacheDir)
                    ).use { outputDocument ->
                        for (pageNumber in pageRange) {
                            outputDocument.importPage(sourceDocument.getPage(pageNumber - 1))
                        }
                        val output = contentResolver.openOutputStream(destinationUri, "w")
                            ?: throw IOException("Unable to write split PDF")
                        output.use { destination -> outputDocument.save(destination) }
                    }
                }
                status = getString(R.string.split_success)
            } catch (_: SecurityException) {
                status = getString(R.string.split_access_error)
            } catch (_: IOException) {
                status = getString(R.string.split_error)
            } catch (_: IllegalStateException) {
                status = getString(R.string.split_error)
            } catch (_: IllegalArgumentException) {
                status = getString(R.string.split_invalid_range)
            } catch (_: OutOfMemoryError) {
                status = getString(R.string.split_error)
            } finally {
                if (temporaryFile?.exists() == true && !temporaryFile.delete()) {
                    status = getString(R.string.split_cleanup_error)
                }
                runOnUiThread {
                    splitStatus.value = status
                    splitInProgress.value = false
                }
            }
        }
    }

    private fun selectPdfToExport() {
        if (exportInProgress.value) return
        exportStatus.value = ""
        exportDocumentLauncher?.launch(arrayOf("application/pdf"))
    }

    private fun inspectExportPdf(sourceUri: Uri) {
        exportInProgress.value = true
        exportStatus.value = getString(R.string.export_inspecting)
        mergeExecutor.execute {
            var status = getString(R.string.export_error)
            var discoveredPageCount = 0
            try {
                val descriptor = contentResolver.openFileDescriptor(sourceUri, "r")
                    ?: throw IOException("Unable to read selected PDF")
                try {
                    PdfRenderer(descriptor).use { renderer ->
                        discoveredPageCount = renderer.pageCount
                        if (discoveredPageCount < 1) {
                            throw IOException("Selected PDF has no pages")
                        }
                    }
                } finally {
                    descriptor.close()
                }
                status = ""
            } catch (_: SecurityException) {
                status = getString(R.string.export_access_error)
            } catch (_: IOException) {
                status = getString(R.string.export_error)
            } catch (_: IllegalStateException) {
                status = getString(R.string.export_error)
            } catch (_: IllegalArgumentException) {
                status = getString(R.string.export_error)
            } catch (_: UnsupportedOperationException) {
                status = getString(R.string.export_error)
            } catch (_: OutOfMemoryError) {
                status = getString(R.string.export_error)
            } finally {
                runOnUiThread {
                    exportPageCount.value = discoveredPageCount
                    if (discoveredPageCount > 0 && exportEndPage.value.isEmpty()) {
                        exportEndPage.value = discoveredPageCount.toString()
                    }
                    exportStatus.value = status
                    exportInProgress.value = false
                }
            }
        }
    }

    private fun requestExportFolder() {
        if (exportInProgress.value || exportSourceUri == null) return
        val start = exportStartPage.value.toIntOrNull()
        val end = exportEndPage.value.toIntOrNull()
        if (start == null || end == null || start < 1 || end < start || end > exportPageCount.value) {
            exportStatus.value = getString(R.string.export_invalid_range)
            return
        }
        pendingExportRange = start..end
        exportStatus.value = ""
        exportFolderLauncher?.launch(null)
    }

    private fun exportPages(sourceUri: Uri, treeUri: Uri, pageRange: IntRange) {
        exportInProgress.value = true
        exportStatus.value = getString(R.string.export_in_progress)
        mergeExecutor.execute {
            var failureStatus: String? = null
            var exportedPages = 0
            try {
                val descriptor = contentResolver.openFileDescriptor(sourceUri, "r")
                    ?: throw IOException("Unable to read selected PDF")
                try {
                    PdfRenderer(descriptor).use { renderer ->
                        if (pageRange.first < 1 || pageRange.last > renderer.pageCount) {
                            throw IllegalArgumentException("Selected page range is invalid")
                        }
                        val parentDocumentUri = DocumentsContract.buildDocumentUriUsingTree(
                            treeUri,
                            DocumentsContract.getTreeDocumentId(treeUri)
                        )
                        for (pageNumber in pageRange) {
                            val page = renderer.openPage(pageNumber - 1)
                            var bitmap: Bitmap? = null
                            try {
                                val maxSide = 2048f
                                val scale = maxSide / maxOf(page.width, page.height)
                                val width = (page.width * scale).toInt().coerceAtLeast(1)
                                val height = (page.height * scale).toInt().coerceAtLeast(1)
                                val pageBitmap = Bitmap.createBitmap(
                                    width,
                                    height,
                                    Bitmap.Config.ARGB_8888
                                )
                                bitmap = pageBitmap
                                page.render(
                                    pageBitmap,
                                    null,
                                    null,
                                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                                )
                                val fileName = String.format(
                                    Locale.ROOT,
                                    "halaman_%04d.png",
                                    pageNumber
                                )
                                val imageUri = DocumentsContract.createDocument(
                                    contentResolver,
                                    parentDocumentUri,
                                    "image/png",
                                    fileName
                                ) ?: throw IOException("Unable to create exported image")
                                val output = contentResolver.openOutputStream(imageUri, "w")
                                    ?: throw IOException("Unable to write exported image")
                                output.use { stream ->
                                    if (!pageBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                                        throw IOException("Unable to encode exported image")
                                    }
                                }
                                exportedPages++
                                val completed = exportedPages
                                runOnUiThread {
                                    exportStatus.value = getString(
                                        R.string.export_progress,
                                        completed,
                                        pageRange.count()
                                    )
                                }
                            } finally {
                                bitmap?.recycle()
                                page.close()
                            }
                        }
                    }
                } finally {
                    descriptor.close()
                }
            } catch (_: SecurityException) {
                failureStatus = getString(R.string.export_access_error)
            } catch (_: IOException) {
                failureStatus = getString(R.string.export_error)
            } catch (_: IllegalStateException) {
                failureStatus = getString(R.string.export_error)
            } catch (_: IllegalArgumentException) {
                failureStatus = getString(R.string.export_error)
            } catch (_: UnsupportedOperationException) {
                failureStatus = getString(R.string.export_error)
            } catch (_: OutOfMemoryError) {
                failureStatus = getString(R.string.export_error)
            } finally {
                val status = when {
                    failureStatus == null -> getString(R.string.export_success)
                    exportedPages > 0 -> getString(R.string.export_partial_error, exportedPages)
                    else -> failureStatus ?: getString(R.string.export_error)
                }
                runOnUiThread {
                    exportStatus.value = status
                    exportInProgress.value = false
                }
            }
        }
    }

    private fun lastPageKey(uri: android.net.Uri): String =
        "last_page:${uri.toString()}"

    private fun bookmarksKey(uri: android.net.Uri): String =
        "bookmarks:${uri.toString()}"

    private fun loadBookmarks(uri: android.net.Uri): Set<Int> =
        preferences.getString(bookmarksKey(uri), "")
            ?.split(',')
            ?.mapNotNull { value ->
                value.toIntOrNull()
            }
            ?.filter { index -> index in 0 until pageCount.value }
            ?.toSet()
            ?: emptySet()

    private fun toggleBookmark(index: Int) {
        val uri = openDocumentUri ?: return
        val updated = bookmarkedPages.value.toMutableSet()
        if (!updated.add(index)) {
            updated.remove(index)
        }
        bookmarkedPages.value = updated
        val savedValue = updated.sorted().joinToString(",")
        preferences.edit()
            .putString(bookmarksKey(uri), savedValue)
            .apply()
    }

    private fun searchText() {
        val uri = openDocumentUri ?: return
        val query = searchQuery.value.trim()
        if (query.isEmpty()) {
            searchResults.value = emptyList()
            searchResultIndex.value = -1
            searchStatus.value = ""
            return
        }

        searchStatus.value = getString(R.string.searching)
        searchResults.value = emptyList()
        searchResultIndex.value = -1

        searchExecutor.execute {
            val matches = mutableListOf<Int>()
            try {
                contentResolver.openInputStream(uri)?.use { stream ->
                    PDDocument.load(stream).use { document ->
                        val stripper = PDFTextStripper()
                        val normalizedQuery = query.lowercase(Locale.ROOT)
                        for (index in 0 until document.numberOfPages) {
                            stripper.startPage = index + 1
                            stripper.endPage = index + 1
                            val pageText = stripper.getText(document)
                                .lowercase(Locale.ROOT)
                            if (pageText.contains(normalizedQuery)) {
                                matches.add(index)
                            }
                        }
                    }
                } ?: throw IOException("Cannot open document")

                runOnUiThread {
                    searchResults.value = matches
                    if (matches.isEmpty()) {
                        searchResultIndex.value = -1
                        searchStatus.value = getString(R.string.search_no_results)
                    } else {
                        searchResultIndex.value = 0
                        searchStatus.value = "1/${matches.size}"
                        renderPage(matches.first())
                    }
                }
            } catch (_: IOException) {
                runOnUiThread {
                    searchResults.value = emptyList()
                    searchResultIndex.value = -1
                    searchStatus.value = getString(R.string.search_error)
                }
            }
        }
    }

    private fun moveToSearchResult(index: Int) {
        val results = searchResults.value
        if (results.isEmpty()) return
        val safeIndex = index.coerceIn(0, results.lastIndex)
        searchResultIndex.value = safeIndex
        searchStatus.value = "${safeIndex + 1}/${results.size}"
        renderPage(results[safeIndex])
    }

    override fun onDestroy() {
        closePdf()
        searchExecutor.shutdownNow()
        mergeExecutor.shutdownNow()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PdfReaderApp(
    onThemeModeChange: (ReaderThemeMode) -> Unit,
    pageBitmap: Bitmap?,
    documentInfo: String,
    errorMessage: String,
    currentPage: Int,
    pageCount: Int,
    zoomLevel: Float,
    onOpenPdf: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    bookmarkedPages: Set<Int>,
    onToggleBookmark: () -> Unit,
    onOpenBookmark: (Int) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchStatus: String,
    searchResults: List<Int>,
    searchResultIndex: Int,
    onSearch: () -> Unit,
    onPreviousSearchResult: () -> Unit,
    onNextSearchResult: () -> Unit,
    pageAnnotations: List<PageAnnotation>,
    annotationMode: AnnotationMode?,
    annotationStatus: String,
    onAnnotationModeChange: (AnnotationMode?) -> Unit,
    onAddAnnotation: (AnnotationMode, List<Offset>) -> Unit,
    onUndoAnnotation: () -> Unit,
    mergeStatus: String,
    mergeInProgress: Boolean,
    onMergePdfs: () -> Unit,
    splitPageCount: Int,
    splitStartPage: String,
    splitEndPage: String,
    splitStatus: String,
    splitInProgress: Boolean,
    onSelectSplitPdf: () -> Unit,
    onSplitStartPageChange: (String) -> Unit,
    onSplitEndPageChange: (String) -> Unit,
    onSaveSplitPdf: () -> Unit,
    exportPageCount: Int,
    exportStartPage: String,
    exportEndPage: String,
    exportStatus: String,
    exportInProgress: Boolean,
    onSelectExportPdf: () -> Unit,
    onExportStartPageChange: (String) -> Unit,
    onExportEndPageChange: (String) -> Unit,
    onExportPages: () -> Unit
) {
    val themeMenuExpanded = remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = stringResource(R.string.app_name))
                },
                actions = {
                    Box {
                        TextButton(onClick = { themeMenuExpanded.value = true }) {
                            Text(text = stringResource(R.string.theme))
                        }
                        DropdownMenu(
                            expanded = themeMenuExpanded.value,
                            onDismissRequest = { themeMenuExpanded.value = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.theme_system)) },
                                onClick = {
                                    onThemeModeChange(ReaderThemeMode.SYSTEM)
                                    themeMenuExpanded.value = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.theme_light)) },
                                onClick = {
                                    onThemeModeChange(ReaderThemeMode.LIGHT)
                                    themeMenuExpanded.value = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(text = stringResource(R.string.theme_dark)) },
                                onClick = {
                                    onThemeModeChange(ReaderThemeMode.DARK)
                                    themeMenuExpanded.value = false
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            if (pageBitmap == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.empty_state_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (errorMessage.isNotEmpty()) {
                            errorMessage
                        } else {
                            stringResource(R.string.empty_state_description)
                        },
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = if (errorMessage.isNotEmpty()) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Button(
                        onClick = onOpenPdf,
                        modifier = Modifier.padding(top = 24.dp)
                    ) {
                        Text(text = stringResource(R.string.open_pdf))
                    }
                    Button(
                        onClick = onMergePdfs,
                        enabled = !mergeInProgress,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(text = stringResource(R.string.merge_pdfs))
                    }
                    Text(
                        text = stringResource(R.string.merge_note),
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (mergeStatus.isNotEmpty()) {
                        Text(
                            text = mergeStatus,
                            modifier = Modifier.padding(top = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                    SplitPdfControls(
                        pageCount = splitPageCount,
                        startPage = splitStartPage,
                        endPage = splitEndPage,
                        status = splitStatus,
                        inProgress = splitInProgress,
                        onSelectPdf = onSelectSplitPdf,
                        onStartPageChange = onSplitStartPageChange,
                        onEndPageChange = onSplitEndPageChange,
                        onSavePdf = onSaveSplitPdf
                    )
                    ExportPdfControls(
                        pageCount = exportPageCount,
                        startPage = exportStartPage,
                        endPage = exportEndPage,
                        status = exportStatus,
                        inProgress = exportInProgress,
                        onSelectPdf = onSelectExportPdf,
                        onStartPageChange = onExportStartPageChange,
                        onEndPageChange = onExportEndPageChange,
                        onExportPages = onExportPages
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = documentInfo,
                        modifier = Modifier.padding(bottom = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = onMergePdfs,
                        enabled = !mergeInProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (mergeInProgress) {
                                    R.string.merge_in_progress
                                } else {
                                    R.string.merge_pdfs
                                }
                            )
                        )
                    }
                    Text(
                        text = stringResource(R.string.merge_note),
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (mergeStatus.isNotEmpty() && !mergeInProgress) {
                        Text(
                            text = mergeStatus,
                            modifier = Modifier.padding(bottom = 8.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (mergeStatus == stringResource(R.string.merge_success)) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                    }
                    SplitPdfControls(
                        pageCount = splitPageCount,
                        startPage = splitStartPage,
                        endPage = splitEndPage,
                        status = splitStatus,
                        inProgress = splitInProgress,
                        onSelectPdf = onSelectSplitPdf,
                        onStartPageChange = onSplitStartPageChange,
                        onEndPageChange = onSplitEndPageChange,
                        onSavePdf = onSaveSplitPdf
                    )
                    ExportPdfControls(
                        pageCount = exportPageCount,
                        startPage = exportStartPage,
                        endPage = exportEndPage,
                        status = exportStatus,
                        inProgress = exportInProgress,
                        onSelectPdf = onSelectExportPdf,
                        onStartPageChange = onExportStartPageChange,
                        onEndPageChange = onExportEndPageChange,
                        onExportPages = onExportPages
                    )
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        label = { Text(text = stringResource(R.string.search_text)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(onClick = onSearch) {
                            Text(text = stringResource(R.string.search))
                        }
                        Button(
                            onClick = onPreviousSearchResult,
                            enabled = searchResults.isNotEmpty() && searchResultIndex > 0
                        ) {
                            Text(text = stringResource(R.string.previous_result))
                        }
                        Button(
                            onClick = onNextSearchResult,
                            enabled = searchResults.isNotEmpty() &&
                                searchResultIndex < searchResults.lastIndex
                        ) {
                            Text(text = stringResource(R.string.next_result))
                        }
                        if (searchStatus.isNotEmpty()) {
                            Text(text = searchStatus)
                        }
                    }

                    val density = LocalDensity.current
                    val pageWidth = (pageBitmap.width / density.density).dp * zoomLevel
                    val pageHeight = (pageBitmap.height / density.density).dp * zoomLevel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(pageWidth)
                                .height(pageHeight)
                        ) {
                            Image(
                                bitmap = pageBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.pdf_page),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            val currentStroke = remember(currentPage) {
                                mutableStateOf(emptyList<Offset>())
                            }
                            val selectedMode = annotationMode
                            val drawingModifier = if (selectedMode == null) {
                                Modifier
                            } else {
                                Modifier.pointerInput(selectedMode, currentPage) {
                                    detectDragGestures(
                                        onDragStart = { position ->
                                            currentStroke.value = listOf(
                                                Offset(
                                                    position.x / size.width.coerceAtLeast(1),
                                                    position.y / size.height.coerceAtLeast(1)
                                                )
                                            )
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val point = Offset(
                                                change.position.x / size.width.coerceAtLeast(1),
                                                change.position.y / size.height.coerceAtLeast(1)
                                            )
                                            if (currentStroke.value.lastOrNull() != point) {
                                                currentStroke.value += point
                                            }
                                        },
                                        onDragEnd = {
                                            if (currentStroke.value.size > 1) {
                                                onAddAnnotation(
                                                    selectedMode,
                                                    currentStroke.value.toList()
                                                )
                                            }
                                            currentStroke.value = emptyList()
                                        },
                                        onDragCancel = {
                                            currentStroke.value = emptyList()
                                        }
                                    )
                                }
                            }

                            val penColor = MaterialTheme.colorScheme.primary
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(drawingModifier)
                            ) {
                                fun drawAnnotation(mode: AnnotationMode, points: List<Offset>) {
                                    if (points.size < 2) return
                                    val path = Path().apply {
                                        moveTo(
                                            points.first().x * size.width,
                                            points.first().y * size.height
                                        )
                                        for (index in 1 until points.size) {
                                            val point = points[index]
                                            lineTo(point.x * size.width, point.y * size.height)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = if (mode == AnnotationMode.HIGHLIGHT) {
                                            ComposeColor.Yellow.copy(alpha = 0.45f)
                                        } else {
                                            penColor
                                        },
                                        style = Stroke(
                                            width = if (mode == AnnotationMode.HIGHLIGHT) {
                                                18.dp.toPx()
                                            } else {
                                                3.dp.toPx()
                                            },
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }

                                pageAnnotations.forEach { annotation ->
                                    drawAnnotation(annotation.mode, annotation.points)
                                }
                                if (selectedMode != null) {
                                    drawAnnotation(selectedMode, currentStroke.value)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onAnnotationModeChange(AnnotationMode.HIGHLIGHT) },
                            enabled = annotationMode != AnnotationMode.HIGHLIGHT
                        ) {
                            Text(text = stringResource(R.string.annotation_highlight))
                        }
                        Button(
                            onClick = { onAnnotationModeChange(AnnotationMode.PEN) },
                            enabled = annotationMode != AnnotationMode.PEN
                        ) {
                            Text(text = stringResource(R.string.annotation_pen))
                        }
                        Button(
                            onClick = { onAnnotationModeChange(null) },
                            enabled = annotationMode != null
                        ) {
                            Text(text = stringResource(R.string.annotation_done))
                        }
                        Button(
                            onClick = onUndoAnnotation,
                            enabled = pageAnnotations.isNotEmpty()
                        ) {
                            Text(text = stringResource(R.string.annotation_undo))
                        }
                    }
                    val annotationMessage = if (annotationStatus.isNotEmpty()) {
                        annotationStatus
                    } else {
                        when (annotationMode) {
                            AnnotationMode.HIGHLIGHT ->
                                stringResource(R.string.annotation_highlight_hint)
                            AnnotationMode.PEN ->
                                stringResource(R.string.annotation_pen_hint)
                            null -> ""
                        }
                    }
                    if (annotationMessage.isNotEmpty()) {
                        Text(
                            text = annotationMessage,
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (annotationStatus.isNotEmpty()) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onPreviousPage,
                            enabled = currentPage > 0
                        ) {
                            Text(text = stringResource(R.string.previous_page))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${(zoomLevel * 100).toInt()}%")
                            Row {
                                Button(onClick = onZoomOut) {
                                    Text(text = "-")
                                }
                                Button(
                                    onClick = onZoomIn,
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(text = "+")
                                }
                            }
                        }
                        Button(
                            onClick = onNextPage,
                            enabled = currentPage + 1 < pageCount
                        ) {
                            Text(text = stringResource(R.string.next_page))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(onClick = onToggleBookmark) {
                            Text(
                                text = if (bookmarkedPages.contains(currentPage)) {
                                    stringResource(R.string.remove_bookmark)
                                } else {
                                    stringResource(R.string.add_bookmark)
                                }
                            )
                        }
                    }
                    if (bookmarkedPages.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.saved_bookmarks),
                            modifier = Modifier.padding(top = 12.dp),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bookmarkedPages.sorted().forEach { index ->
                                Button(onClick = { onOpenBookmark(index) }) {
                                    Text(text = "${index + 1}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitPdfControls(
    pageCount: Int,
    startPage: String,
    endPage: String,
    status: String,
    inProgress: Boolean,
    onSelectPdf: () -> Unit,
    onStartPageChange: (String) -> Unit,
    onEndPageChange: (String) -> Unit,
    onSavePdf: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onSelectPdf,
            enabled = !inProgress,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    if (inProgress && pageCount == 0) {
                        R.string.split_inspecting
                    } else {
                        R.string.split_select_pdf
                    }
                )
            )
        }
        if (pageCount > 0) {
            Text(
                text = stringResource(R.string.split_page_count, pageCount),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = startPage,
                    onValueChange = onStartPageChange,
                    label = { Text(text = stringResource(R.string.split_start_page)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                TextField(
                    value = endPage,
                    onValueChange = onEndPageChange,
                    label = { Text(text = stringResource(R.string.split_end_page)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Button(
                onClick = onSavePdf,
                enabled = !inProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(text = stringResource(R.string.split_save_pdf))
            }
            Text(
                text = stringResource(R.string.split_note),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (status.isNotEmpty()) {
            Text(
                text = status,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = when {
                    inProgress -> MaterialTheme.colorScheme.onSurfaceVariant
                    status == stringResource(R.string.split_success) ->
                        MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

@Composable
private fun ExportPdfControls(
    pageCount: Int,
    startPage: String,
    endPage: String,
    status: String,
    inProgress: Boolean,
    onSelectPdf: () -> Unit,
    onStartPageChange: (String) -> Unit,
    onEndPageChange: (String) -> Unit,
    onExportPages: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onSelectPdf,
            enabled = !inProgress,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    if (inProgress && pageCount == 0) {
                        R.string.export_inspecting
                    } else {
                        R.string.export_select_pdf
                    }
                )
            )
        }
        if (pageCount > 0) {
            Text(
                text = stringResource(R.string.export_page_count, pageCount),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = startPage,
                    onValueChange = onStartPageChange,
                    label = { Text(text = stringResource(R.string.split_start_page)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                TextField(
                    value = endPage,
                    onValueChange = onEndPageChange,
                    label = { Text(text = stringResource(R.string.split_end_page)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Button(
                onClick = onExportPages,
                enabled = !inProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = stringResource(
                        if (inProgress) {
                            R.string.export_in_progress
                        } else {
                            R.string.export_choose_folder
                        }
                    )
                )
            }
            Text(
                text = stringResource(R.string.export_note),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (status.isNotEmpty()) {
            Text(
                text = status,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = when {
                    inProgress -> MaterialTheme.colorScheme.onSurfaceVariant
                    status == stringResource(R.string.export_success) ->
                        MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                }
            )
        }
    }
}
