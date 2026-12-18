package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.UiStrings
import com.example.data.model.ScanJobItem
import com.example.data.model.ScanStatus
import com.example.ui.theme.EmeraldStudy
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateSilver
import com.example.ui.theme.StarWhite

@Composable
fun BatchScannerScreen(
    strings: UiStrings,
    jobs: List<ScanJobItem>,
    isRunning: Boolean,
    isPaused: Boolean,
    onEnqueueUris: (List<android.net.Uri>) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetryFailed: () -> Unit,
    onSaveCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Zero-permission Android Photo Picker supporting up to 100 images at once
    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 100)
    ) { uris ->
        if (uris.isNotEmpty()) onEnqueueUris(uris)
    }

    // Zero-permission SAF multi-document picker for PDF, DOCX, TXT, MD
    val multiDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onEnqueueUris(uris)
    }

    val doneCount = jobs.count { it.status == ScanStatus.DONE }
    val retryCount = jobs.count { it.status == ScanStatus.RETRY }
    val overallProgress = if (jobs.isEmpty()) 0f else jobs.map { it.progress }.average().toFloat()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(IndigoSurface)
                        .border(1.dp, NeuralCyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = strings.batchScanTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = StarWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.batchScanSubtitle,
                        color = SlateSilver,
                        fontSize = 13.5.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                multiPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("pick_images_100_btn")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.pickImages100, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                multiDocPicker.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                        "text/plain",
                                        "text/markdown",
                                        "image/*"
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f).height(50.dp).testTag("pick_docs_btn")
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = NeuralCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.pickDocs, color = NeuralCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (jobs.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(IndigoElevated)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Batch Progress: $doneCount / ${jobs.size} Done",
                                color = StarWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(overallProgress * 100).toInt()}%",
                                color = RoyalGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            color = NeuralCyan,
                            trackColor = IndigoSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isRunning || isPaused) {
                                OutlinedButton(
                                    onClick = { if (isPaused) onResume() else onPause() },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                        contentDescription = null,
                                        tint = RoyalGold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isPaused) strings.resumeBatch else strings.pauseBatch, color = RoyalGold)
                                }
                            }
                            if (retryCount > 0) {
                                OutlinedButton(
                                    onClick = onRetryFailed,
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = RoseAlert)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${strings.retryFailed} ($retryCount)", color = RoseAlert)
                                }
                            }
                            if (doneCount > 0) {
                                Button(
                                    onClick = onSaveCompleted,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldStudy, contentColor = ObsidianVoid),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("save_scans_btn")
                                ) {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.saveAllToLibrary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }
            }

            items(jobs, key = { it.id }) { item ->
                val badgeColor = when (item.status) {
                    ScanStatus.QUEUED -> MutedBlueGrey
                    ScanStatus.SCANNING -> NeuralCyan
                    ScanStatus.FORMATTING -> RoyalGold
                    ScanStatus.DONE -> EmeraldStudy
                    ScanStatus.RETRY -> RoseAlert
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IndigoSurface)
                        .border(1.dp, IndigoBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.displayName,
                                color = StarWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.fileType} • ${item.errorMessage ?: "Ready"}",
                                color = MutedBlueGrey,
                                fontSize = 11.5.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(badgeColor.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = item.status.name,
                                color = badgeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (item.extractedText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.extractedText,
                            color = SlateSilver,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
