package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.ternakku.R
import com.example.ternakku.modeldata.StatusHewan
import com.example.ternakku.viewmodel.FormHewanViewModel
import com.example.ternakku.viewmodel.asString

@Composable
fun FormHewanScreen(
    editId: Int?,
    viewModel: FormHewanViewModel,
    onNavigateBack: () -> Unit,
    onSimpanSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditMode = editId != null

    LaunchedEffect(editId) {
        if (editId != null) {
            viewModel.loadHewanForEdit(editId)
        }
    }

    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            onSimpanSuccess()
        }
    }

    val pageTitle = if (isEditMode) {
        stringResource(id = R.string.title_edit_hewan)
    } else {
        stringResource(id = R.string.title_tambah_hewan)
    }

    val submitLabel = if (isEditMode) {
        stringResource(id = R.string.btn_perbarui)
    } else {
        stringResource(id = R.string.btn_simpan)
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = pageTitle,
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        if (uiState.isLoadingInitial) {
            LoadingView(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(id = R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_medium))
            ) {
                uiState.errorMessage?.let { err ->
                    MessageBanner(
                        message = err.asString(),
                        isError = true
                    )
                }

                Text(
                    text = stringResource(id = R.string.form_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = uiState.form.nama,
                    onValueChange = viewModel::onNamaChange,
                    label = { Text(text = stringResource(id = R.string.label_input_nama)) },
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_medium)),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.form.jenis,
                    onValueChange = viewModel::onJenisChange,
                    label = { Text(text = stringResource(id = R.string.label_input_jenis)) },
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_medium)),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.form.tanggalLahir,
                    onValueChange = viewModel::onTanggalLahirChange,
                    label = { Text(text = stringResource(id = R.string.label_input_tgl_lahir)) },
                    supportingText = { Text(text = stringResource(id = R.string.helper_tgl_lahir)) },
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_medium)),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.form.harga,
                    onValueChange = viewModel::onHargaChange,
                    label = { Text(text = stringResource(id = R.string.label_input_harga)) },
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_medium)),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(id = R.string.label_pilih_status),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_large))
                ) {
                    StatusHewan.opsiStatus.forEach { opsi ->
                        val labelOpsi = if (opsi == StatusHewan.TERSEDIA) {
                            stringResource(id = R.string.status_tersedia_label)
                        } else {
                            stringResource(id = R.string.status_terjual_label)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable(enabled = !uiState.isSubmitting) {
                                    viewModel.onStatusChange(opsi)
                                }
                        ) {
                            RadioButton(
                                selected = uiState.form.status == opsi,
                                onClick = { viewModel.onStatusChange(opsi) },
                                enabled = !uiState.isSubmitting
                            )
                            Text(
                                text = labelOpsi,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.space_small)))

                Button(
                    onClick = { viewModel.simpanHewan(editId) },
                    enabled = !uiState.isSubmitting,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_medium)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(id = R.dimen.button_height))
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(id = R.dimen.icon_size_medium)),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = submitLabel,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
