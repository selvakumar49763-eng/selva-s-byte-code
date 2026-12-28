package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.EbookCatalog
import com.example.data.PdfEbookGenerator
import com.example.model.EbookDownload
import com.example.model.EbookItem
import com.example.model.UiState
import com.example.notifications.NotificationHelper
import com.example.ui.components.StatusBadge
import com.example.ui.components.thumbnailResForKey
import com.example.ui.theme.ByteCyan
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.IceWhite
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.YouTubeCrimson
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EbooksScreen(
    downloadsState: UiState<List<EbookDownload>>,
    savedUris: Map<String, Uri>,
    notifyOnDownload: Boolean,
    onPdfSaved: (ebook: EbookItem, uri: Uri) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val downloadsMap = (downloadsState as? UiState.Success)?.data
        ?.associateBy { it.ebookKey }
        .orEmpty()

    var generatingKey by remember { mutableStateOf<String?>(null) }
    var previewBook by remember { mutableStateOf<EbookItem?>(null) }

    fun triggerDownload(book: EbookItem) {
        if (generatingKey != null) return
        generatingKey = book.key
        scope.launch {
            val result = PdfEbookGenerator.generateAndSave(context, book)
            generatingKey = null
            result.onSuccess { saved ->
                onPdfSaved(book, saved.uri)
                onShowMessage("Saved to ${saved.displayPath}")
                if (notifyOnDownload) {
                    NotificationHelper.showNotification(
                        context = context,
                        title = "E-Book Downloaded",
                        body = "${book.title} saved as PDF to ${saved.displayPath}.",
                    )
                }
            }.onFailure { err ->
                onShowMessage("Download failed: ${err.localizedMessage ?: "Storage error"}")
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text(
                    text = "DIGITAL LIBRARY",
                    style = MaterialTheme.typography.labelSmall,
                    color = ByteCyan,
                )
                Text(
                    text = "Download Coding E-Books",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IceWhite,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Offline-ready PDF handbooks built from @selvasbytecode lessons. Saved straight to your Downloads folder.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                )
            }
        }

        items(EbookCatalog.items, key = { it.key }) { book ->
            val downloadRecord = downloadsMap[book.key]
            val localUri = savedUris[book.key]
            val isDownloading = generatingKey == book.key
            val coverRes = thumbnailResForKey(book.coverKey)
            val coverPreview = if (LocalInspectionMode.current) painterResource(coverRes) else null

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(106.dp)
                                .aspectRatio(3f / 4f)
                                .clip(RoundedCornerShape(14.dp)),
                        ) {
                            AsyncImage(
                                model = coverRes,
                                contentDescription = book.title,
                                placeholder = coverPreview,
                                error = coverPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.5f to ObsidianBg.copy(alpha = 0f),
                                            1f to ObsidianBg.copy(alpha = 0.85f),
                                        )
                                    )
                            )
                            Text(
                                text = book.pagesLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = IceWhite,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusBadge(book.level, ByteCyan)
                                if (downloadRecord != null) {
                                    StatusBadge(
                                        label = "${downloadRecord.downloadCount}x Saved",
                                        accent = EmeraldOk,
                                        icon = Icons.Rounded.CheckCircle,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = IceWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = book.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${book.chapters.size} Chapters  •  by ${book.author}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ByteCyan,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { previewBook = book },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OutlineSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = IceWhite),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("preview_ebook_${book.key}"),
                        ) {
                            Icon(Icons.Rounded.AutoStories, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview")
                        }

                        if (localUri != null) {
                            Button(
                                onClick = {
                                    if (!PdfEbookGenerator.openPdf(context, localUri)) {
                                        onShowMessage("No PDF viewer app found. Check Downloads/SelvasByteCode/.")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldOk,
                                    contentColor = ObsidianBg,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_ebook_${book.key}"),
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open PDF", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { triggerDownload(book) },
                                enabled = !isDownloading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ByteCyan,
                                    contentColor = ObsidianBg,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("download_ebook_${book.key}"),
                            ) {
                                if (isDownloading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = ObsidianBg,
                                        strokeWidth = 2.dp,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Building PDF...")
                                } else {
                                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Download PDF", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewBook?.let { book ->
        EbookPreviewSheet(
            book = book,
            isDownloading = generatingKey == book.key,
            onDownload = {
                previewBook = null
                triggerDownload(book)
            },
            onDismiss = { previewBook = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EbookPreviewSheet(
    book: EbookItem,
    isDownloading: Boolean,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepNavySurface,
        contentColor = IceWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.MenuBook, null, tint = ByteCyan)
                Text(book.title, style = MaterialTheme.typography.headlineMedium, color = IceWhite)
            }
            Text(book.summary, style = MaterialTheme.typography.bodyLarge, color = SlateMuted)

            book.chapters.forEach { chapter ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "CHAPTER 0${chapter.number}",
                            style = MaterialTheme.typography.labelSmall,
                            color = YouTubeCrimson,
                        )
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(chapter.keyPoint, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = chapter.codeSnippet,
                                style = MaterialTheme.typography.labelMedium,
                                color = ByteCyan,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDownload,
                enabled = !isDownloading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ByteCyan, contentColor = ObsidianBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download Full PDF", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
