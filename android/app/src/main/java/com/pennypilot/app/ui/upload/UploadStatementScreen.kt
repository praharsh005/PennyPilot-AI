package com.pennypilot.app.ui.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennypilot.app.domain.model.StatementUploadResult
import com.pennypilot.app.domain.model.Transaction
import com.pennypilot.app.ui.components.Callout
import com.pennypilot.app.ui.components.CategoryAvatar
import com.pennypilot.app.ui.components.MoneyText
import com.pennypilot.app.ui.components.PennyCard
import com.pennypilot.app.ui.components.PennyDivider
import com.pennypilot.app.ui.components.PennyTopBar
import com.pennypilot.app.ui.components.SectionHeader
import com.pennypilot.app.ui.components.StatusPill
import com.pennypilot.app.ui.theme.PennyTheme
import com.pennypilot.app.ui.util.formatMoney

data class UploadUiState(
    val fileName: String? = null,
    val mimeType: String? = null,
    val isUploading: Boolean = false,
    val error: String? = null,
    val success: StatementUploadResult? = null,
)

@Composable
fun UploadStatementScreen(
    onBack: () -> Unit,
    viewModel: UploadViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onFileSelected(uri)
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorDismissed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PennyTopBar(
                title = "Upload statement",
                subtitle = "PDF or CSV · any bank",
                onBack = onBack,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val success = uiState.success
        if (success != null) {
            UploadSuccess(
                result = success,
                onDone = onBack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
        } else {
            UploadForm(
                uiState = uiState,
                onBrowse = {
                    filePicker.launch(
                        arrayOf(
                            "application/pdf",
                            "text/csv",
                            "text/comma-separated-values",
                        ),
                    )
                },
                onUpload = viewModel::upload,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
        }
    }
}

@Composable
private fun UploadForm(
    uiState: UploadUiState,
    onBrowse: () -> Unit,
    onUpload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
            border = BorderStroke(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.FileUpload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Choose a bank statement",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "We read the transactions, categorise them and keep " +
                        "everything inside your account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedButton(
                    onClick = onBrowse,
                    shape = CircleShape,
                    enabled = !uiState.isUploading,
                ) {
                    Text(if (uiState.fileName == null) "Browse files" else "Choose a different file")
                }
            }
        }

        uiState.fileName?.let { fileName ->
            Spacer(modifier = Modifier.height(14.dp))
            PennyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = fileKind(fileName, uiState.mimeType),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = onBrowse, enabled = !uiState.isUploading) {
                        Text("Change")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        if (uiState.isUploading) {
            PennyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Uploading and parsing…", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "This usually takes a few seconds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    strokeCap = StrokeCap.Round,
                )
            }
        } else {
            Button(
                onClick = onUpload,
                enabled = uiState.fileName != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Upload and categorise")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Callout(
            icon = Icons.Default.Lock,
            title = "Private by default",
            text = "Your statement is parsed for your account only. You can " +
                "correct any category later with a tap.",
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun UploadSuccess(
    result: StatementUploadResult,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(PennyTheme.colors.income.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = PennyTheme.colors.income,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Statement imported",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${result.transactionCount} transactions added from ${result.filename}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(22.dp))

        PennyCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.bankName ?: "Bank statement",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "${result.transactionCount} transactions detected",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(text = result.parseStatus, color = PennyTheme.colors.income)
            }
        }

        if (result.transactions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(
                title = "A quick look",
                subtitle = "Your three most recent transactions",
            )
            Spacer(modifier = Modifier.height(10.dp))
            PennyCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)) {
                result.transactions.take(3).forEachIndexed { index, transaction ->
                    PreviewRow(transaction = transaction)
                    if (index != result.transactions.take(3).lastIndex) {
                        PennyDivider()
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text("Done")
        }
    }
}

@Composable
private fun PreviewRow(transaction: Transaction) {
    Row(
        modifier = Modifier.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryAvatar(category = transaction.category, size = 36.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = transaction.category,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        MoneyText(
            amount = transaction.amount,
            isCredit = transaction.transactionType == "credit",
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

private fun fileKind(fileName: String, mimeType: String?): String = when {
    fileName.endsWith(".csv", ignoreCase = true) || mimeType == "text/csv" -> "CSV file"
    fileName.endsWith(".pdf", ignoreCase = true) || mimeType == "application/pdf" -> "PDF document"
    else -> "Statement file"
}
