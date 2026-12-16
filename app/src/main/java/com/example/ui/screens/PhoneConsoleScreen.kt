package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CloudPhone
import com.example.model.OsFamily
import com.example.model.PhoneStatus
import com.example.ui.components.ForeverBadge
import com.example.ui.components.osFamilyAccent
import com.example.ui.components.wallpaperBrush
import kotlinx.coroutines.delay

@Composable
fun PhoneConsoleScreen(
    phone: CloudPhone,
    onBack: () -> Unit,
    onTogglePower: () -> Unit,
    onReboot: () -> Unit,
    onSnapshot: () -> Unit,
    onToggleForever: (Boolean) -> Unit,
    onUpdateOs: (
        darkAppearance: Boolean,
        wallpaperIndex: Long,
        installedApps: List<String>,
        notesText: String,
        toast: String?
    ) -> Unit
) {
    var openApp by remember(phone.id) { mutableStateOf<String?>(null) }
    var isLocked by remember(phone.id) { mutableStateOf(false) }
    var showControlCenter by remember(phone.id) { mutableStateOf(false) }
    var virtualBrightness by remember { mutableFloatStateOf(1f) }
    var sessionSeconds by remember(phone.id) { mutableLongStateOf(0L) }

    LaunchedEffect(phone.id, phone.parsedStatus) {
        while (phone.parsedStatus == PhoneStatus.RUNNING) {
            delay(1000L)
            sessionSeconds++
        }
    }

    BackHandler {
        when {
            showControlCenter -> showControlCenter = false
            openApp != null -> openApp = null
            else -> onBack()
        }
    }

    val family = phone.parsedOsFamily
    val accent = osFamilyAccent(family)
    val status = phone.parsedStatus

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Console Telemetry Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("console_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = phone.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ForeverBadge(compact = true)
                        }
                        Text(
                            text = "${phone.deviceModel} · ${phone.refreshHz}Hz · ${phone.region}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSnapshot) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = stringResource(R.string.cd_snapshot),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onReboot) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reboot cloud phone"
                        )
                    }
                    IconButton(onClick = onTogglePower) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = stringResource(R.string.cd_power_toggle),
                            tint = if (status == PhoneStatus.RUNNING) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Virtual Device Frame Container
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val targetMaxWidth = if (family == OsFamily.TABLET) 620.dp else 390.dp
            val bezelCorner = when (family) {
                OsFamily.GAMING -> 20.dp
                OsFamily.TABLET -> 24.dp
                else -> 32.dp
            }

            Surface(
                shape = RoundedCornerShape(bezelCorner),
                color = Color(0xFF0A0D14),
                border = BorderStroke(
                    width = 2.dp,
                    color = accent.copy(alpha = if (status == PhoneStatus.RUNNING) 0.65f else 0.3f)
                ),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .widthIn(max = targetMaxWidth)
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(RoundedCornerShape(bezelCorner - 6.dp))
                        .background(wallpaperBrush(phone.wallpaperIndex, family, phone.darkAppearance))
                ) {
                    when (status) {
                        PhoneStatus.STANDBY -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xF006090F))
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PowerSettingsNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "${phone.name} is in Standby",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Your cloud apps & data remain intact forever.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = onTogglePower) {
                                    Text("Power On (Free Forever)")
                                }
                            }
                        }

                        PhoneStatus.REBOOTING -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF05080E)),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = accent)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Booting ${phone.deviceModel}…",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = phone.osVersion,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }

                        PhoneStatus.RUNNING -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Virtual OS Status Bar + Dynamic Island / Punch Hole
                                VirtualStatusBar(
                                    phone = phone,
                                    sessionSeconds = sessionSeconds,
                                    onTapStatusBar = { showControlCenter = !showControlCenter }
                                )

                                // Main Virtual Screen Body
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    if (isLocked) {
                                        VirtualLockScreen(
                                            phone = phone,
                                            accent = accent,
                                            onUnlock = { isLocked = false }
                                        )
                                    } else {
                                        AnimatedContent(
                                            targetState = openApp,
                                            label = "virtual_app_transition"
                                        ) { currentApp ->
                                            if (currentApp == null) {
                                                VirtualHomeScreen(
                                                    phone = phone,
                                                    sessionSeconds = sessionSeconds,
                                                    accent = accent,
                                                    onOpenApp = { openApp = it }
                                                )
                                            } else {
                                                VirtualAppViewport(
                                                    appName = currentApp,
                                                    phone = phone,
                                                    onUpdateOs = onUpdateOs,
                                                    onToggleForever = onToggleForever
                                                )
                                            }
                                        }
                                    }

                                    // Brightness dim overlay
                                    if (virtualBrightness < 0.99f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = (1f - virtualBrightness) * 0.65f))
                                        )
                                    }

                                    // Control Center Shade
                                    if (showControlCenter) {
                                        VirtualControlCenter(
                                            phone = phone,
                                            brightness = virtualBrightness,
                                            onBrightnessChange = { virtualBrightness = it },
                                            onToggleDark = {
                                                onUpdateOs(
                                                    !phone.darkAppearance,
                                                    phone.wallpaperIndex,
                                                    phone.installedApps,
                                                    phone.notesText,
                                                    null
                                                )
                                            },
                                            onToggleForever = onToggleForever,
                                            onLock = {
                                                showControlCenter = false
                                                isLocked = true
                                            },
                                            onDismiss = { showControlCenter = false }
                                        )
                                    }
                                }

                                // Virtual Phone Navigation Bar (Back / Home / Control Center)
                                Surface(
                                    color = Color(0x99060A12),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp, vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (showControlCenter) showControlCenter = false
                                                else openApp = null
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "Virtual Back",
                                                tint = Color.White.copy(alpha = 0.88f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                showControlCenter = false
                                                openApp = null
                                            },
                                            modifier = Modifier.testTag("virtual_home_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Home,
                                                contentDescription = "Virtual Home",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        IconButton(onClick = { showControlCenter = !showControlCenter }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Tune,
                                                contentDescription = "Virtual Control Center",
                                                tint = if (showControlCenter) accent else Color.White.copy(alpha = 0.88f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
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
private fun VirtualStatusBar(
    phone: CloudPhone,
    sessionSeconds: Long,
    onTapStatusBar: () -> Unit
) {
    val family = phone.parsedOsFamily
    val mins = (phone.uptimeMinutes + sessionSeconds / 60).coerceAtLeast(1L)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTapStatusBar)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (family == OsFamily.IOS) "9:41" else "${mins}m ∞",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        // Authentic Hardware Cutout
        when (family) {
            OsFamily.IOS -> Surface(
                color = Color.Black,
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Text(
                        text = "∞ LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF22D3EE)
                    )
                }
            }
            OsFamily.ANDROID, OsFamily.GAMING -> Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(1.dp, Color(0xFF334155), CircleShape)
            )
            OsFamily.TABLET -> Text(
                text = "iPadOS · Cloud Mesh",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (family == OsFamily.GAMING) {
                Text(
                    text = "${phone.refreshHz}FPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF22D3EE)
                )
            }
            Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun VirtualLockScreen(
    phone: CloudPhone,
    accent: Color,
    onUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onUnlock)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(18.dp))
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "9:41",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Text(
                text = "${phone.deviceModel} · Forever Active ∞",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        Surface(
            color = Color(0x99070B14),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Text("Tap to Unlock Cloud OS", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun VirtualHomeScreen(
    phone: CloudPhone,
    sessionSeconds: Long,
    accent: Color,
    onOpenApp: (String) -> Unit
) {
    val totalMins = phone.uptimeMinutes + (sessionSeconds / 60L)
    val secs = sessionSeconds % 60L
    val cols = if (phone.parsedOsFamily == OsFamily.TABLET) 5 else 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Forever Status Widget inside Virtual OS
        Surface(
            color = Color(0x88070B14),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.AllInclusive, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                        Text(
                            text = "FOREVER RUNTIME",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF10B981)
                        )
                    }
                    Text(
                        text = "${totalMins}m ${secs}s · No Time Limit",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${phone.osVersion} · ${phone.ramGb}GB RAM · ${phone.refreshHz}Hz",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
                Surface(
                    color = accent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = phone.parsedOsFamily.shortBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Virtual App Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .padding(top = 14.dp)
        ) {
            items(phone.installedApps, key = { it }) { appName ->
                val tint = virtualAppTint(appName)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenApp(appName) }
                        .padding(4.dp)
                        .testTag("virtual_app_$appName")
                ) {
                    Surface(
                        color = Color(0xCC0D1525),
                        shape = RoundedCornerShape(if (phone.parsedOsFamily == OsFamily.IOS) 15.dp else 18.dp),
                        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = virtualAppIcon(appName),
                                contentDescription = appName,
                                tint = tint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Text(
                        text = appName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Frosted Virtual Dock
        Surface(
            color = Color(0x880B1220),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Browser", "Terminal", "Notes", "Settings").forEach { dockApp ->
                    val tint = virtualAppTint(dockApp)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(tint.copy(alpha = 0.18f))
                            .clickable { onOpenApp(dockApp) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = virtualAppIcon(dockApp),
                            contentDescription = dockApp,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualControlCenter(
    phone: CloudPhone,
    brightness: Float,
    onBrightnessChange: (Float) -> Unit,
    onToggleDark: () -> Unit,
    onToggleForever: (Boolean) -> Unit,
    onLock: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA04070D))
            .clickable(onClick = onDismiss)
            .padding(14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            color = Color(0xF2121A2B),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF283858)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Control Center", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Color(0xFF38BDF8))
                        Text("Dark Virtual OS", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    Switch(checked = phone.darkAppearance, onCheckedChange = { onToggleDark() })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AllInclusive, contentDescription = null, tint = Color(0xFF10B981))
                        Text("Forever Keep-Alive", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    Switch(checked = phone.foreverMode, onCheckedChange = onToggleForever)
                }
                Column {
                    Text("Display Brightness", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                    Slider(
                        value = brightness,
                        onValueChange = onBrightnessChange,
                        valueRange = 0.25f..1f
                    )
                }
                Button(
                    onClick = onLock,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lock Screen")
                }
            }
        }
    }
}
