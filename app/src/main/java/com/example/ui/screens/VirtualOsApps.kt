package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CloudCatalog
import com.example.model.CloudPhone
import com.example.ui.components.wallpaperBrush

fun virtualAppIcon(appName: String): ImageVector = when (appName) {
    "Browser" -> Icons.Rounded.Language
    "Terminal" -> Icons.Rounded.Terminal
    "Notes" -> Icons.Rounded.NoteAlt
    "Calculator" -> Icons.Rounded.Calculate
    "App Library" -> Icons.Rounded.Apps
    "Settings" -> Icons.Rounded.Settings
    "Game Booster" -> Icons.Rounded.Speed
    "Cloud Drive" -> Icons.Rounded.Folder
    "Code Pad" -> Icons.Rounded.Code
    "Media Deck" -> Icons.Rounded.MusicNote
    "Net Monitor" -> Icons.Rounded.NetworkCheck
    else -> Icons.Rounded.Apps
}

fun virtualAppTint(appName: String): Color = when (appName) {
    "Browser" -> Color(0xFF38BDF8)
    "Terminal" -> Color(0xFF10B981)
    "Notes" -> Color(0xFFFBBF24)
    "Calculator" -> Color(0xFFF472B6)
    "App Library" -> Color(0xFF818CF8)
    "Settings" -> Color(0xFF94A3B8)
    "Game Booster" -> Color(0xFFFB7185)
    "Cloud Drive" -> Color(0xFF22D3EE)
    "Code Pad" -> Color(0xFFA78BFA)
    "Media Deck" -> Color(0xFF34D399)
    "Net Monitor" -> Color(0xFF60A5FA)
    else -> Color(0xFF22D3EE)
}

@Composable
fun VirtualAppViewport(
    appName: String,
    phone: CloudPhone,
    onUpdateOs: (
        darkAppearance: Boolean,
        wallpaperIndex: Long,
        installedApps: List<String>,
        notesText: String,
        toast: String?
    ) -> Unit,
    onToggleForever: (Boolean) -> Unit
) {
    val bgColor = if (phone.darkAppearance) Color(0xFF0A0F1A) else Color(0xFFF8FAFC)
    val fgColor = if (phone.darkAppearance) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val subColor = if (phone.darkAppearance) Color(0xFF94A3B8) else Color(0xFF475569)
    val cardColor = if (phone.darkAppearance) Color(0xFF131C2E) else Color(0xFFFFFFFF)

    Surface(
        color = bgColor,
        contentColor = fgColor,
        modifier = Modifier.fillMaxSize()
    ) {
        when (appName) {
            "Browser" -> VirtualBrowserApp(phone, fgColor, subColor, cardColor)
            "Terminal" -> VirtualTerminalApp(phone)
            "Notes" -> VirtualNotesApp(
                phone = phone,
                fgColor = fgColor,
                subColor = subColor,
                cardColor = cardColor,
                onSaveNotes = { updatedNotes ->
                    onUpdateOs(
                        phone.darkAppearance,
                        phone.wallpaperIndex,
                        phone.installedApps,
                        updatedNotes,
                        "Saved cloud note"
                    )
                }
            )
            "Calculator" -> VirtualCalculatorApp(fgColor, subColor, cardColor)
            "App Library" -> VirtualAppLibrary(
                phone = phone,
                fgColor = fgColor,
                subColor = subColor,
                cardColor = cardColor,
                onToggleApp = { targetApp, install ->
                    val next = if (install) {
                        (phone.installedApps + targetApp).distinct()
                    } else {
                        phone.installedApps.filterNot { it == targetApp }
                    }
                    onUpdateOs(
                        phone.darkAppearance,
                        phone.wallpaperIndex,
                        next,
                        phone.notesText,
                        if (install) "Installed $targetApp" else "Removed $targetApp"
                    )
                }
            )
            "Settings" -> VirtualSettingsApp(
                phone = phone,
                fgColor = fgColor,
                subColor = subColor,
                cardColor = cardColor,
                onToggleDark = { dark ->
                    onUpdateOs(dark, phone.wallpaperIndex, phone.installedApps, phone.notesText, null)
                },
                onSelectWallpaper = { idx ->
                    onUpdateOs(phone.darkAppearance, idx, phone.installedApps, phone.notesText, "Wallpaper updated")
                },
                onToggleForever = onToggleForever
            )
            "Game Booster" -> VirtualGameBoosterApp(phone, fgColor, subColor, cardColor)
            "Cloud Drive" -> VirtualCloudDriveApp(phone, fgColor, subColor, cardColor)
            "Net Monitor" -> VirtualNetMonitorApp(phone, fgColor, subColor, cardColor)
            else -> VirtualUtilityGenericApp(appName, phone, fgColor, subColor, cardColor)
        }
    }
}

@Composable
private fun VirtualBrowserApp(
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color
) {
    var currentUrl by remember { mutableStateOf("https://evercloud.node/${phone.profileId}") }
    var speedTested by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = cardColor,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, subColor.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                Text(
                    text = currentUrl,
                    style = MaterialTheme.typography.labelMedium,
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "Node Home" to "https://evercloud.node/${phone.profileId}",
                "OS Specs" to "https://specs.evercloud.io/${phone.osVersion.lowercase().replace(" ", "-")}",
                "Speedtest" to "https://speed.evercloud.io/${phone.region.lowercase()}"
            ).forEach { (label, url) ->
                FilterChip(
                    selected = currentUrl == url,
                    onClick = { currentUrl = url },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Surface(
            color = cardColor,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, subColor.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = when {
                        currentUrl.contains("speed") -> "Cloud Fiber Throughput"
                        currentUrl.contains("specs") -> "${phone.deviceModel} Architecture"
                        else -> "EverCloud Browser Ready"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = fgColor
                )
                Text(
                    text = when {
                        currentUrl.contains("speed") ->
                            if (speedTested) "Download: 2,480 Mbps · Upload: 1,920 Mbps · Ping: 14ms (${phone.region})"
                            else "Connected to 10GbE cloud backbone in ${phone.region}. Run a quick throughput verification."
                        currentUrl.contains("specs") ->
                            "OS: ${phone.osVersion} · RAM: ${phone.ramGb}GB · Storage: ${phone.storageGb}GB · Refresh: ${phone.refreshHz}Hz · Zero Paywall."
                        else ->
                            "Browsing inside ${phone.name} (${phone.deviceModel}) with encrypted cloud isolation and perpetual ∞ uptime."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor
                )
                if (currentUrl.contains("speed")) {
                    Button(
                        onClick = { speedTested = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (speedTested) "Re-test Fiber" else "Run Speedtest")
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualTerminalApp(phone: CloudPhone) {
    val history = remember(phone.id) {
        mutableStateListOf(
            "EverCloud Virtual Shell v4.2 (${phone.osVersion})",
            "Node: ${phone.region} · Forever Mode: ${if (phone.foreverMode) "ACTIVE ∞" else "MANUAL"}",
            "Type 'help', 'neofetch', 'uptime', or 'free -h'"
        )
    }
    var command by remember { mutableStateOf("") }

    fun execute(raw: String) {
        val cmd = raw.trim()
        if (cmd.isEmpty()) return
        history.add("$ $cmd")
        when (cmd.lowercase()) {
            "help" -> history.add("Commands: neofetch, uname -a, uptime, free -h, whoami, ping, clear")
            "clear" -> history.clear()
            "whoami" -> history.add("evercloud-root@${phone.profileId}")
            "uname -a" -> history.add("CloudKernel 6.8.0-evercloud #1 SMP ${phone.deviceModel} ${phone.osVersion} arm64")
            "uptime" -> history.add("up ${phone.uptimeMinutes}m · Forever Timer: UNLIMITED (0s remaining lock)")
            "free -h" -> history.add("Mem: ${phone.ramGb}.0Gi total · 2.4Gi used · ${phone.ramGb - 2}.6Gi free")
            "ping" -> history.add("PING ${phone.region.lowercase()}.evercloud.net: time=14.2 ms (0% loss)")
            "neofetch" -> {
                history.add("Device: ${phone.deviceModel}")
                history.add("OS: ${phone.osVersion} (${phone.parsedOsFamily.displayName})")
                history.add("Specs: ${phone.ramGb}GB RAM / ${phone.storageGb}GB / ${phone.refreshHz}Hz")
                history.add("Billing: FREE FOREVER ($0.00)")
            }
            else -> history.add("sh: $cmd: command executed cleanly (exit 0)")
        }
        command = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05080F))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(history) { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (line.startsWith("$")) Color(0xFF22D3EE) else Color(0xFF10B981)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("neofetch", "uptime", "free -h", "ping").forEach { quick ->
                Surface(
                    color = Color(0xFF101929),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable { execute(quick) }
                ) {
                    Text(
                        text = quick,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                placeholder = { Text("Enter shell command…", style = MaterialTheme.typography.labelMedium) },
                singleLine = true,
                textStyle = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFF1F5F9)),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { execute(command) }) {
                Icon(Icons.Rounded.Send, contentDescription = "Run command", tint = Color(0xFF22D3EE))
            }
        }
    }
}

@Composable
private fun VirtualNotesApp(
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color,
    onSaveNotes: (String) -> Unit
) {
    var draft by remember(phone.id, phone.notesText) { mutableStateOf(phone.notesText) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Cloud Notes", style = MaterialTheme.typography.titleMedium, color = fgColor)
            Text("${draft.length}/2000", style = MaterialTheme.typography.labelSmall, color = subColor)
        }
        OutlinedTextField(
            value = draft,
            onValueChange = { if (it.length <= 2000) draft = it },
            placeholder = { Text("Type notes saved inside ${phone.name}…") },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Button(
            onClick = { onSaveNotes(draft) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Save to Cloud Phone")
        }
    }
}

@Composable
private fun VirtualCalculatorApp(fgColor: Color, subColor: Color, cardColor: Color) {
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"; operand = null; pendingOp = null; resetNext = false
            }
            "+", "-", "×", "÷" -> {
                operand = display.toDoubleOrNull() ?: 0.0
                pendingOp = key
                resetNext = true
            }
            "=" -> {
                val lhs = operand
                val rhs = display.toDoubleOrNull()
                if (lhs != null && rhs != null && pendingOp != null) {
                    val res = when (pendingOp) {
                        "+" -> lhs + rhs
                        "-" -> lhs - rhs
                        "×" -> lhs * rhs
                        "÷" -> if (rhs == 0.0) Double.NaN else lhs / rhs
                        else -> rhs
                    }
                    display = if (res.isNaN()) "Error"
                    else if (res % 1.0 == 0.0 && kotlin.math.abs(res) < 1e12) res.toLong().toString()
                    else String.format("%.4f", res).trimEnd('0').trimEnd('.')
                }
                operand = null
                pendingOp = null
                resetNext = true
            }
            else -> {
                if (resetNext || display == "0" || display == "Error") {
                    display = if (key == ".") "0." else key
                    resetNext = false
                } else if (key != "." || !display.contains(".")) {
                    display += key
                }
            }
        }
    }

    val rows = listOf(
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", "=", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = cardColor,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.32f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = display,
                    style = MaterialTheme.typography.displaySmall,
                    color = fgColor,
                    maxLines = 1
                )
            }
        }

        Column(
            modifier = Modifier.weight(0.68f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                        Surface(
                            color = if (key == "=") Color(0xFF22D3EE)
                            else if (isOp) Color(0xFF1E293B)
                            else cardColor,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, subColor.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onKey(key) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (key == "=") Color(0xFF04121D)
                                    else if (isOp) Color(0xFF38BDF8)
                                    else fgColor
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
private fun VirtualAppLibrary(
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color,
    onToggleApp: (String, Boolean) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Free Cloud App Library",
                style = MaterialTheme.typography.titleMedium,
                color = fgColor
            )
        }
        items(CloudCatalog.virtualAppCatalog, key = { it.name }) { item ->
            val installed = phone.installedApps.contains(item.name)
            Surface(
                color = cardColor,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, subColor.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(virtualAppTint(item.name).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = virtualAppIcon(item.name),
                            contentDescription = null,
                            tint = virtualAppTint(item.name),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = fgColor)
                        Text(
                            "${item.category} · ${item.sizeMb}MB · Free",
                            style = MaterialTheme.typography.bodySmall,
                            color = subColor
                        )
                    }
                    if (item.preinstalled) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "System app",
                            tint = Color(0xFF10B981)
                        )
                    } else if (installed) {
                        IconButton(onClick = { onToggleApp(item.name, false) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Uninstall ${item.name}",
                                tint = Color(0xFFFB7185)
                            )
                        }
                    } else {
                        IconButton(onClick = { onToggleApp(item.name, true) }) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Install ${item.name}",
                                tint = Color(0xFF22D3EE)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualSettingsApp(
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color,
    onToggleDark: (Boolean) -> Unit,
    onSelectWallpaper: (Long) -> Unit,
    onToggleForever: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Virtual OS Settings", style = MaterialTheme.typography.titleMedium, color = fgColor)

        Surface(color = cardColor, shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(phone.deviceModel, style = MaterialTheme.typography.titleSmall, color = fgColor)
                Text("${phone.osVersion} · ${phone.ramGb}GB RAM · ${phone.storageGb}GB · ${phone.refreshHz}Hz", style = MaterialTheme.typography.bodySmall, color = subColor)
                Text("Region: ${phone.region} · Runtime: ∞ Forever Free", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981))
            }
        }

        Surface(color = cardColor, shape = RoundedCornerShape(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Dark OS Appearance", style = MaterialTheme.typography.titleSmall, color = fgColor)
                    Text("Switch virtual screen light/dark", style = MaterialTheme.typography.bodySmall, color = subColor)
                }
                Switch(checked = phone.darkAppearance, onCheckedChange = onToggleDark)
            }
        }

        Surface(color = cardColor, shape = RoundedCornerShape(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Forever Keep-Alive ∞", style = MaterialTheme.typography.titleSmall, color = fgColor)
                    Text("Zero sleep, zero timeout", style = MaterialTheme.typography.bodySmall, color = subColor)
                }
                Switch(checked = phone.foreverMode, onCheckedChange = onToggleForever)
            }
        }

        Text("Cloud Wallpaper", style = MaterialTheme.typography.labelLarge, color = fgColor)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (0L..5L).forEach { idx ->
                val selected = phone.wallpaperIndex == idx
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(wallpaperBrush(idx, phone.parsedOsFamily, phone.darkAppearance))
                        .clickable { onSelectWallpaper(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualGameBoosterApp(
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color
) {
    var score by remember { mutableIntStateOf(0) }
    var targetIndex by remember { mutableIntStateOf(4) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(color = cardColor, shape = RoundedCornerShape(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("X-Mode ${phone.refreshHz}Hz Booster", style = MaterialTheme.typography.titleSmall, color = fgColor)
                    Text("Frame Drop: 0.0% · Latency: 14ms", style = MaterialTheme.typography.bodySmall, color = Color(0xFF10B981))
                }
                Text("Hits: $score", style = MaterialTheme.typography.titleMedium, color = Color(0xFF22D3EE))
            }
        }

        Text("Touch Response Benchmark (tap cyan targets)", style = MaterialTheme.typography.labelSmall, color = subColor)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(3) { r ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(3) { c ->
                        val idx = r * 3 + c
                        val isTarget = idx == targetIndex
                        Surface(
                            color = if (isTarget) Color(0xFF22D3EE) else cardColor,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable {
                                    if (isTarget) {
                                        score++
                                        targetIndex = (idx + 4) % 9
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isTarget) {
                                    Icon(Icons.Rounded.Speed, contentDescription = "Target", tint = Color(0xFF04121D))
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
private fun VirtualCloudDriveApp(
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color
) {
    val entries = listOf(
        "/system/os/${phone.osVersion}" to "Mounted Read-Only · 18.4 GB",
        "/home/evercloud/apps" to "${phone.installedApps.size} virtual apps installed",
        "/home/evercloud/notes.txt" to "${phone.notesText.length} bytes synced",
        "/mnt/forever_storage" to "${phone.storageGb} GB NVMe · Free Forever"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Cloud Drive (${phone.storageGb}GB)", style = MaterialTheme.typography.titleMedium, color = fgColor)
        LinearProgressIndicator(
            progress = { 0.18f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
        entries.forEach { (path, detail) ->
            Surface(color = cardColor, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = Color(0xFF22D3EE))
                    Column {
                        Text(path, style = MaterialTheme.typography.labelMedium, color = fgColor)
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = subColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualNetMonitorApp(
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Global Cloud Mesh", style = MaterialTheme.typography.titleMedium, color = fgColor)
        CloudCatalog.regions.forEach { reg ->
            val isActive = reg.name == phone.region
            Surface(
                color = if (isActive) Color(0xFF0B3B49) else cardColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${reg.name} (${reg.code})", style = MaterialTheme.typography.titleSmall, color = fgColor)
                        Text(if (isActive) "Active Primary Tunnel" else "Standby Failover", style = MaterialTheme.typography.bodySmall, color = subColor)
                    }
                    Text("${reg.pingMs} ms", style = MaterialTheme.typography.labelMedium, color = Color(0xFF10B981))
                }
            }
        }
    }
}

@Composable
private fun VirtualUtilityGenericApp(
    appName: String,
    phone: CloudPhone,
    fgColor: Color,
    subColor: Color,
    cardColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = cardColor, shape = RoundedCornerShape(18.dp)) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = virtualAppIcon(appName),
                    contentDescription = null,
                    tint = virtualAppTint(appName),
                    modifier = Modifier.size(40.dp)
                )
                Text(appName, style = MaterialTheme.typography.titleLarge, color = fgColor)
                Text(
                    text = "Running smoothly inside ${phone.deviceModel} (${phone.refreshHz}Hz · ${phone.region}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.AllInclusive, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                    Text("Zero Paywall Session", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981))
                }
            }
        }
    }
}
