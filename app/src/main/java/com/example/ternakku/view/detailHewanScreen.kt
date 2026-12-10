package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.ternakku.R
import com.example.ternakku.viewmodel.DetailHewanViewModel
import com.example.ternakku.viewmodel.asString
import java.util.Locale

@Composable
fun DetailHewanScreen(
    hewanId: Int,
    viewModel: DetailHewanViewModel,
    refreshTrigger: Boolean,
    onRefreshConsumed: () -> Unit,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleteSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        viewModel.loadDetail(hewanId)
    }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger) {
            viewModel.loadDetail(hewanId)
            onRefreshConsumed()
        }
    }

    LaunchedEffect(uiState.deleteSuccessMessage) {
        if (uiState.deleteSuccessMessage != null) {
            onDeleteSuccess()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(id = R.string.title_detail_hewan),
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingView(modifier = Modifier.padding(innerPadding))
            }
            uiState.errorMessage != null && uiState.hewan == null -> {
                ErrorView(
                    message = uiState.errorMessage!!.asString(),
                    onRetry = { viewModel.loadDetail(hewanId) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            uiState.hewan != null -> {
                val hewan = uiState.hewan!!
                val hargaFormatted = String.format(
                    Locale.forLanguageTag("id-ID"),
                    stringResource(id = R.string.format_harga),
                    hewan.harga
                )
                val tanggalTampil = hewan.tanggalLahir?.takeIf { it.isNotBlank() }
                    ?: stringResource(id = R.string.tanggal_kosong)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(id = R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_large))
                ) {
                    uiState.errorMessage?.let { err ->
                        MessageBanner(
                            message = err.asString(),
                            isError = true
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_large)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_small))
                        ) {
                            Text(
                                text = hewan.jenis.uppercase(Locale.forLanguageTag("id-ID")),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                            )
                            Text(
                                text = hewan.nama,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = hargaFormatted,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            StatusBadge(status = hewan.status)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_large)),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = dimensionResource(id = R.dimen.card_elevation)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(id = R.dimen.padding_medium)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_medium))
                        ) {
                            Text(
                                text = stringResource(id = R.string.detail_information),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            HorizontalDivider()

                            DetailBarisItem(
                                label = stringResource(id = R.string.label_id_hewan),
                                value = hewan.id.toString()
                            )
                            DetailBarisItem(
                                label = stringResource(id = R.string.label_jenis_hewan),
                                value = hewan.jenis
                            )
                            DetailBarisItem(
                                label = stringResource(id = R.string.label_tanggal_lahir),
                                value = tanggalTampil
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_medium))
                    ) {
                        Button(
                            onClick = { onEditClick(hewan.id) },
                            enabled = !uiState.isDeleting,
                            modifier = Modifier
                                .weight(1f)
                                .height(dimensionResource(id = R.dimen.button_height))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.space_small)))
                            Text(text = stringResource(id = R.string.btn_edit))
                        }

                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !uiState.isDeleting,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(dimensionResource(id = R.dimen.button_height))
                        ) {
                            if (uiState.isDeleting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small)),
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_small))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.space_small)))
                                Text(text = stringResource(id = R.string.btn_hapus))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = stringResource(id = R.string.dialog_hapus_title)) },
            text = { Text(text = stringResource(id = R.string.dialog_hapus_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteHewan(hewanId)
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.btn_ya_hapus),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = stringResource(id = R.string.btn_batal))
                }
            }
        )
    }
}

@Composable
private fun DetailBarisItem(
    label: String,
    value: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.space_xs)))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
