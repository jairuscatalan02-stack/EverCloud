package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CloudCatalog
import com.example.model.CloudPhone
import com.example.model.DeviceProfile
import com.example.model.OsFamily
import com.example.model.PhoneStatus

fun osFamilyIcon(family: OsFamily): ImageVector = when (family) {
    OsFamily.IOS -> Icons.Rounded.PhoneIphone
    OsFamily.ANDROID -> Icons.Rounded.Android
    OsFamily.GAMING -> Icons.Rounded.SportsEsports
    OsFamily.TABLET -> Icons.Rounded.TabletMac
}

@Composable
fun osFamilyAccent(family: OsFamily): Color = when (family) {
    OsFamily.IOS -> MaterialTheme.colorScheme.primary
    OsFamily.ANDROID -> MaterialTheme.colorScheme.tertiary
    OsFamily.GAMING -> MaterialTheme.colorScheme.secondary
    OsFamily.TABLET -> Color(0xFFA78BFA)
}

fun wallpaperBrush(index: Long, family: OsFamily, dark: Boolean = true): Brush {
    val presets = if (dark) {
        listOf(
            listOf(Color(0xFF0A192F), Color(0xFF0F3D5E), Color(0xFF0A2438)),
            listOf(Color(0xFF141129), Color(0xFF2D2568), Color(0xFF111D3B)),
            listOf(Color(0xFF072221), Color(0xFF0E4B45), Color(0xFF0B2433)),
            listOf(Color(0xFF231026), Color(0xFF4F1B4A), Color(0xFF17132D)),
            listOf(Color(0xFF161A22), Color(0xFF273142), Color(0xFF0F131A)),
            listOf(Color(0xFF0D2137), Color(0xFF1A5276), Color(0xFF0B3B49))
        )
    } else {
        listOf(
            listOf(Color(0xFFE0F7FA), Color(0xFFB2EBF2), Color(0xFFE3F2FD)),
            listOf(Color(0xFFEDE7F6), Color(0xFFD1C4E9), Color(0xFFE8EAF6)),
            listOf(Color(0xFFE0F2F1), Color(0xFFB2DFDB), Color(0xFFE8F5E9)),
            listOf(Color(0xFFFCE4EC), Color(0xFFF8BBD0), Color(0xFFF3E5F5)),
            listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFFCBD5E1)),
            listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC), Color(0xFFE0F7FA))
        )
    }
    val offset = when (family) {
        OsFamily.IOS -> 0
        OsFamily.ANDROID -> 2
        OsFamily.GAMING -> 1
        OsFamily.TABLET -> 5
    }
    val chosen = presets[((index.toInt() + offset) % presets.size).coerceAtLeast(0)]
    return Brush.linearGradient(chosen)
}

@Composable
fun ForeverBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AllInclusive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
            Text(
                text = if (compact) "FOREVER" else "FOREVER FREE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun StatusPill(status: PhoneStatus, modifier: Modifier = Modifier) {
    val (dotColor, bgColor, textColor) = when (status) {
        PhoneStatus.RUNNING -> Triple(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        PhoneStatus.STANDBY -> Triple(
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        PhoneStatus.REBOOTING -> Triple(
            Color(0xFFFBBF24),
            Color(0xFF452E06),
            Color(0xFFFDE68A)
        )
    }
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
        }
    }
}

@Composable
fun MiniPhonePreview(
    osFamily: OsFamily,
    wallpaperIndex: Long,
    darkAppearance: Boolean,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = osFamilyAccent(osFamily)
    val frameWidth = if (osFamily == OsFamily.TABLET) 62.dp else 50.dp
    val frameCorner = if (osFamily == OsFamily.GAMING) 10.dp else 14.dp

    Box(
        modifier = modifier
            .width(frameWidth)
            .height(92.dp)
            .clip(RoundedCornerShape(frameCorner))
            .background(Color(0xFF0A0E17))
            .border(1.5.dp, accent.copy(alpha = if (isRunning) 0.75f else 0.35f), RoundedCornerShape(frameCorner))
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(RoundedCornerShape(frameCorner - 3.dp))
                .background(
                    if (isRunning) wallpaperBrush(wallpaperIndex, osFamily, darkAppearance)
                    else Brush.verticalGradient(listOf(Color(0xFF141820), Color(0xFF0E1117)))
                )
                .padding(4.dp)
        ) {
            // Top notch / Dynamic Island / Punch hole
            when (osFamily) {
                OsFamily.IOS -> Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(16.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                )
                OsFamily.ANDROID, OsFamily.GAMING -> Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                )
                OsFamily.TABLET -> Unit
            }

            if (isRunning) {
                // Miniature neat app grid dots
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    repeat(2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(if (osFamily == OsFamily.TABLET) 4 else 3) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(RoundedCornerShape(2.5.dp))
                                        .background(Color.White.copy(alpha = 0.78f))
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "ZZZ",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Bottom indicator pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(16.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.65f))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatePhoneSheet(
    initialProfile: DeviceProfile = CloudCatalog.deviceProfiles.first(),
    onDismiss: () -> Unit,
    onCreate: (
        profile: DeviceProfile,
        name: String,
        region: String,
        ramGb: Long,
        storageGb: Long,
        refreshHz: Long,
        foreverMode: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedProfile by remember(initialProfile) { mutableStateOf(initialProfile) }
    var customName by remember(initialProfile) { mutableStateOf(initialProfile.modelName) }
    var selectedRegion by remember { mutableStateOf(CloudCatalog.regions.first().name) }
    var selectedRam by remember(initialProfile) { mutableLongStateOf(initialProfile.defaultRamGb) }
    var selectedStorage by remember(initialProfile) { mutableLongStateOf(initialProfile.defaultStorageGb) }
    var selectedHz by remember(initialProfile) { mutableLongStateOf(initialProfile.defaultRefreshHz) }
    var foreverMode by remember { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "New Cloud Phone",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "All hardware tiers unlocked · Zero paywall",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ForeverBadge()
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Device Architecture",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CloudCatalog.deviceProfiles.forEach { profile ->
                        val isSelected = profile.id == selectedProfile.id
                        val accent = osFamilyAccent(profile.osFamily)
                        Surface(
                            modifier = Modifier
                                .width(154.dp)
                                .clickable {
                                    selectedProfile = profile
                                    customName = profile.modelName
                                    selectedRam = profile.defaultRamGb
                                    selectedStorage = profile.defaultStorageGb
                                    selectedHz = profile.defaultRefreshHz
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) accent.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = osFamilyIcon(profile.osFamily),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = profile.osFamily.shortBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                                Text(
                                    text = profile.modelName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = profile.osVersion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = customName,
                onValueChange = { if (it.length <= 50) customName = it },
                label = { Text("Instance Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_phone_name_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Cloud Node Region",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CloudCatalog.regions.forEach { region ->
                        val selected = selectedRegion == region.name
                        FilterChip(
                            selected = selected,
                            onClick = { selectedRegion = region.name },
                            label = { Text("${region.name} · ${region.pingMs}ms") },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Virtual Hardware (100% Free)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(8L, 12L, 16L, 24L).forEach { ram ->
                        FilterChip(
                            selected = selectedRam == ram,
                            onClick = { selectedRam = ram },
                            label = { Text("${ram}GB") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(128L, 256L, 512L, 1024L).forEach { storage ->
                        FilterChip(
                            selected = selectedStorage == storage,
                            onClick = { selectedStorage = storage },
                            label = { Text(if (storage == 1024L) "1TB" else "${storage}G") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(60L, 120L, 144L).forEach { hz ->
                        FilterChip(
                            selected = selectedHz == hz,
                            onClick = { selectedHz = hz },
                            label = { Text("${hz}Hz") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Forever Runtime Keep-Alive",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Runs 24/7 with zero auto-expiry or session timers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = foreverMode,
                        onCheckedChange = { foreverMode = it }
                    )
                }
            }

            Button(
                onClick = {
                    onCreate(
                        selectedProfile,
                        customName,
                        selectedRegion,
                        selectedRam,
                        selectedStorage,
                        selectedHz,
                        foreverMode
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_launch_phone_button")
            ) {
                Text(
                    text = "Launch Cloud Phone · Free Forever",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditSpecsDialog(
    phone: CloudPhone,
    onDismiss: () -> Unit,
    onSave: (name: String, region: String, ramGb: Long, storageGb: Long, refreshHz: Long) -> Unit
) {
    var name by remember(phone) { mutableStateOf(phone.name) }
    var region by remember(phone) { mutableStateOf(phone.region) }
    var ramGb by remember(phone) { mutableLongStateOf(phone.ramGb) }
    var storageGb by remember(phone) { mutableLongStateOf(phone.storageGb) }
    var refreshHz by remember(phone) { mutableLongStateOf(phone.refreshHz) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure ${phone.deviceModel}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 50) name = it },
                    label = { Text("Instance Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Region", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CloudCatalog.regions.forEach { reg ->
                        FilterChip(
                            selected = region == reg.name,
                            onClick = { region = reg.name },
                            label = { Text(reg.name) }
                        )
                    }
                }
                Text("RAM", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(8L, 12L, 16L, 24L).forEach { r ->
                        FilterChip(
                            selected = ramGb == r,
                            onClick = { ramGb = r },
                            label = { Text("${r}G") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Refresh Rate", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60L, 120L, 144L).forEach { hz ->
                        FilterChip(
                            selected = refreshHz == hz,
                            onClick = { refreshHz = hz },
                            label = { Text("${hz}Hz") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onSave(name.trim(), region, ramGb, storageGb, refreshHz)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CreateSnapshotDialog(
    phone: CloudPhone,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var label by remember(phone) { mutableStateOf("${phone.name} Backup") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Cloud Snapshot") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Captures ${phone.installedApps.size} installed apps and virtual OS state for instant 1-tap restore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { if (it.length <= 60) label = it },
                    label = { Text("Snapshot Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(label.trim().ifBlank { "${phone.name} Snapshot" }) }
            ) {
                Text("Save Free")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
