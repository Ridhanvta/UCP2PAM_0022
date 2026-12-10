package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.StatusHewan
import com.example.ternakku.viewmodel.DaftarHewanViewModel
import com.example.ternakku.viewmodel.asString
import java.util.Locale

@Composable
fun DaftarHewanScreen(
    viewModel: DaftarHewanViewModel,
    refreshTrigger: Boolean,
    onRefreshConsumed: () -> Unit,
    onItemClick: (Int) -> Unit,
    onTambahClick: () -> Unit,
    onLogoutSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger) {
            viewModel.loadHewan()
            onRefreshConsumed()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(id = R.string.title_daftar_hewan),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = viewModel::loadHewan) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(id = R.string.cd_refresh)
                        )
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(id = R.string.cd_logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTambahClick,
                containerColor = colorResource(id = R.color.accent_coral),
                contentColor = colorResource(id = R.color.white)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.cd_tambah_hewan)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = dimensionResource(id = R.dimen.padding_medium),
                        end = dimensionResource(id = R.dimen.padding_medium),
                        top = dimensionResource(id = R.dimen.padding_medium)
                    )
                    .background(
                        MaterialTheme.colorScheme.primary,
                        RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_large))
                    )
                    .padding(dimensionResource(id = R.dimen.padding_large)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_xs))
                ) {
                    Text(
                        text = stringResource(id = R.string.catalog_overview),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                    )
                    Text(
                        text = stringResource(id = R.string.catalog_count, uiState.semuaHewan.size),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = stringResource(
                            id = R.string.catalog_available,
                            uiState.semuaHewan.count { it.status.equals(StatusHewan.TERSEDIA, ignoreCase = true) }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                    )
                }
                Spacer(modifier = Modifier.size(dimensionResource(id = R.dimen.space_small)))
                Surface(
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_large)),
                    color = colorResource(id = R.color.white)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.shaun),
                        contentDescription = stringResource(id = R.string.cd_logo_ternakku),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            OutlinedTextField(
                value = uiState.queryPencarian,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text(text = stringResource(id = R.string.hint_cari_hewan)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(id = R.string.cd_cari)
                    )
                },
                trailingIcon = {
                    if (uiState.queryPencarian.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(id = R.string.cd_hapus_cari)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_large)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(id = R.dimen.padding_medium),
                        vertical = dimensionResource(id = R.dimen.padding_small)
                    )
            )

            when {
                uiState.isLoading -> {
                    LoadingView()
                }
                uiState.errorMessage != null -> {
                    ErrorView(
                        message = uiState.errorMessage!!.asString(),
                        onRetry = viewModel::loadHewan
                    )
                }
                uiState.semuaHewan.isEmpty() -> {
                    EmptyView(message = stringResource(id = R.string.empty_hewan))
                }
                uiState.hasilPencarian.isEmpty() -> {
                    EmptyView(message = stringResource(id = R.string.empty_pencarian))
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = dimensionResource(id = R.dimen.padding_medium),
                            end = dimensionResource(id = R.dimen.padding_medium),
                            top = dimensionResource(id = R.dimen.padding_small),
                            bottom = dimensionResource(id = R.dimen.padding_xl)
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.space_medium))
                    ) {
                        items(
                            items = uiState.hasilPencarian,
                            key = { it.id }
                        ) { hewan ->
                            ItemHewanCard(
                                hewan = hewan,
                                onClick = { onItemClick(hewan.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(text = stringResource(id = R.string.dialog_logout_title)) },
            text = { Text(text = stringResource(id = R.string.dialog_logout_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                        onLogoutSuccess()
                    }
                ) {
                    Text(text = stringResource(id = R.string.cd_logout))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = stringResource(id = R.string.btn_batal))
                }
            }
        )
    }
}

@Composable
private fun ItemHewanCard(
    hewan: Hewan,
    onClick: () -> Unit
) {
    val hargaFormatted = String.format(
        Locale.forLanguageTag("id-ID"),
        stringResource(id = R.string.format_harga),
        hewan.harga
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                .padding(dimensionResource(id = R.dimen.padding_medium))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status = hewan.status)
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.space_xs)))

            Surface(
                shape = RoundedCornerShape(dimensionResource(id = R.dimen.corner_radius_small)),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = hewan.jenis,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.padding_small), vertical = dimensionResource(id = R.dimen.padding_xs))
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.space_small)))

            Text(
                text = hargaFormatted,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
