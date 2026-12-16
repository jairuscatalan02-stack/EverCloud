package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CloudCatalog
import com.example.model.CloudPhone
import com.example.model.DeviceProfile
import com.example.model.OsFamily
import com.example.model.PhoneStatus
import com.example.ui.UiState
import com.example.ui.components.ForeverBadge
import com.example.ui.components.MiniPhonePreview
import com.example.ui.components.StatusPill
import com.example.ui.components.osFamilyAccent
import com.example.ui.components.osFamilyIcon

@Composable
fun FleetScreen(
    phonesState: UiState<List<CloudPhone>>,
    snapshotCount: Int,
    selectedFilter: OsFamily?,
    searchQuery: String,
    isMutating: Boolean,
    onFilterChange: (OsFamily?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenPhone: (CloudPhone) -> Unit,
    onTogglePower: (CloudPhone) -> Unit,
    onEditSpecs: (CloudPhone) -> Unit,
    onCreateSnapshot: (CloudPhone) -> Unit,
    onDeletePhone: (CloudPhone) -> Unit,
    onOpenCreateSheet: (DeviceProfile?) -> Unit,
    onProvisionStarterTrio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allPhones = (phonesState as? UiState.Success)?.data ?: emptyList()
    val filteredPhones = allPhones.filter { phone ->
        val matchesOs = selectedFilter == null || phone.parsedOsFamily == selectedFilter
        val q = searchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            phone.name.contains(q, ignoreCase = true) ||
            phone.deviceModel.contains(q, ignoreCase = true) ||
            phone.region.contains(q, ignoreCase = true)
        matchesOs && matchesQuery
    }
    val runningCount = allPhones.count { it.parsedStatus == PhoneStatus.RUNNING }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        if (isWide) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(2) }) {
                    FleetHeaderBlock(
                        totalPhones = allPhones.size,
                        runningCount = runningCount,
                        snapshotCount = snapshotCount,
                        selectedFilter = selectedFilter,
                        searchQuery = searchQuery,
                        onFilterChange = onFilterChange,
                        onSearchChange = onSearchChange
                    )
                }

                when (phonesState) {
                    is UiState.Loading -> item(span = { GridItemSpan(2) }) {
                        LoadingFleetState()
                    }
                    is UiState.Error -> item(span = { GridItemSpan(2) }) {
                        ErrorFleetState(phonesState.message)
                    }
                    is UiState.Success -> {
                        if (allPhones.isEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                EmptyFleetCard(
                                    isMutating = isMutating,
                                    onQuickLaunch = { profile -> onOpenCreateSheet(profile) },
                                    onProvisionTrio = onProvisionStarterTrio
                                )
                            }
                        } else if (filteredPhones.isEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                NoFilterMatchCard(onReset = {
                                    onFilterChange(null)
                                    onSearchChange("")
                                })
                            }
                        } else {
                            items(filteredPhones, key = { it.id }) { phone ->
                                CloudPhoneCard(
                                    phone = phone,
                                    onOpen = { onOpenPhone(phone) },
                                    onTogglePower = { onTogglePower(phone) },
                                    onEditSpecs = { onEditSpecs(phone) },
                                    onSnapshot = { onCreateSnapshot(phone) },
                                    onDelete = { onDeletePhone(phone) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    FleetHeaderBlock(
                        totalPhones = allPhones.size,
                        runningCount = runningCount,
                        snapshotCount = snapshotCount,
                        selectedFilter = selectedFilter,
                        searchQuery = searchQuery,
                        onFilterChange = onFilterChange,
                        onSearchChange = onSearchChange
                    )
                }

                when (phonesState) {
                    is UiState.Loading -> item { LoadingFleetState() }
                    is UiState.Error -> item { ErrorFleetState(phonesState.message) }
                    is UiState.Success -> {
                        if (allPhones.isEmpty()) {
                            item {
                                EmptyFleetCard(
                                    isMutating = isMutating,
                                    onQuickLaunch = { profile -> onOpenCreateSheet(profile) },
                                    onProvisionTrio = onProvisionStarterTrio
                                )
                            }
                        } else if (filteredPhones.isEmpty()) {
                            item {
                                NoFilterMatchCard(onReset = {
                                    onFilterChange(null)
                                    onSearchChange("")
                                })
                            }
                        } else {
                            items(filteredPhones, key = { it.id }) { phone ->
                                CloudPhoneCard(
                                    phone = phone,
                                    onOpen = { onOpenPhone(phone) },
                                    onTogglePower = { onTogglePower(phone) },
                                    onEditSpecs = { onEditSpecs(phone) },
                                    onSnapshot = { onCreateSnapshot(phone) },
                                    onDelete = { onDeletePhone(phone) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FleetHeaderBlock(
    totalPhones: Int,
    runningCount: Int,
    snapshotCount: Int,
    selectedFilter: OsFamily?,
    searchQuery: String,
    onFilterChange: (OsFamily?) -> Unit,
    onSearchChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Neat Hero Banner
        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cloud_hero_1797413474295),
                    contentDescription = stringResource(R.string.cd_app_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xF2070B14),
                                    Color(0xCC070B14),
                                    Color(0x33070B14)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ForeverBadge()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Cloud Phone Fleet",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFF8FAFC)
                        )
                        Text(
                            text = "iPhone, Android & Gaming · Zero Paywall",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        HeroStat("ONLINE", "$runningCount/$totalPhones")
                        HeroStat("UPTIME", "∞ 24/7")
                        HeroStat("SNAPSHOTS", "$snapshotCount")
                    }
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search iPhone, Pixel, ROG, region…") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fleet_search_input")
        )

        // OS filter strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == null,
                onClick = { onFilterChange(null) },
                label = { Text("All Devices") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
            OsFamily.entries.forEach { family ->
                FilterChip(
                    selected = selectedFilter == family,
                    onClick = { onFilterChange(if (selectedFilter == family) null else family) },
                    label = { Text(family.shortBadge) },
                    leadingIcon = {
                        Icon(
                            imageVector = osFamilyIcon(family),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = Color(0xFF22D3EE),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CloudPhoneCard(
    phone: CloudPhone,
    onOpen: () -> Unit,
    onTogglePower: () -> Unit,
    onEditSpecs: () -> Unit,
    onSnapshot: () -> Unit,
    onDelete: () -> Unit
) {
    val family = phone.parsedOsFamily
    val status = phone.parsedStatus
    val accent = osFamilyAccent(family)
    val isRunning = status == PhoneStatus.RUNNING

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isRunning) accent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpen)
            .testTag("cloud_phone_card_${phone.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniPhonePreview(
                    osFamily = family,
                    wallpaperIndex = phone.wallpaperIndex,
                    darkAppearance = phone.darkAppearance,
                    isRunning = isRunning
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(status = status)
                        if (phone.foreverMode) {
                            ForeverBadge(compact = true)
                        }
                    }

                    Text(
                        text = phone.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = osFamilyIcon(family),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${phone.deviceModel} · ${phone.osVersion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "${phone.ramGb}GB RAM · ${phone.storageGb}GB · ${phone.refreshHz}Hz · ${phone.region}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF05131F)
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_phone_button_${phone.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Open Phone",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onTogglePower,
                    modifier = Modifier.testTag("power_phone_button_${phone.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = stringResource(R.string.cd_power_toggle),
                        tint = if (isRunning) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onEditSpecs) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Configure hardware",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onSnapshot) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = stringResource(R.string.cd_snapshot),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete phone",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFleetCard(
    isMutating: Boolean,
    onQuickLaunch: (DeviceProfile) -> Unit,
    onProvisionTrio: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AllInclusive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Launch Your First Cloud Phone",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Spin up an iPhone 16 Pro Max, Pixel 9 Pro XL, or ROG Gaming node in one tap—free forever with zero timers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onProvisionTrio,
                enabled = !isMutating,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("provision_starter_fleet_button")
            ) {
                if (isMutating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Provisioning Cloud Nodes…")
                } else {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Spin Up Starter Trio (iPhone + Pixel + ROG)")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CloudCatalog.deviceProfiles.take(3).forEach { profile ->
                    OutlinedButton(
                        onClick = { onQuickLaunch(profile) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = profile.modelName.substringBefore(" Pro"),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NoFilterMatchCard(onReset: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("No cloud phones match this filter", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = onReset) { Text("Show All Devices") }
        }
    }
}

@Composable
private fun LoadingFleetState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorFleetState(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(16.dp)
        )
    }
}
