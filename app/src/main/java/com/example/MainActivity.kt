package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.CloudPhoneRepository
import com.example.model.CloudCatalog
import com.example.model.CloudPhone
import com.example.model.DeviceProfile
import com.example.ui.CloudPhoneViewModel
import com.example.ui.UiState
import com.example.ui.components.CreatePhoneSheet
import com.example.ui.components.CreateSnapshotDialog
import com.example.ui.components.EditSpecsDialog
import com.example.ui.components.ForeverBadge
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.FleetScreen
import com.example.ui.screens.PhoneConsoleScreen
import com.example.ui.screens.SnapshotsScreen
import com.example.ui.theme.EverCloudTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class EverCloudTab(val label: String) {
    FLEET("Fleet"),
    DEVICES("Devices"),
    SNAPSHOTS("Snapshots")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EverCloudTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {
            currentUser = Firebase.auth.currentUser
        })
    } else {
        key(user.uid) {
            EverCloudRoot(
                currentUserId = user.uid,
                userEmail = user.email
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EverCloudRoot(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CloudPhoneViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CloudPhoneViewModel(CloudPhoneRepository(db), currentUserId)
            }
        }
    )

    val phonesState by viewModel.phonesState.collectAsStateWithLifecycle()
    val snapshotsState by viewModel.snapshotsState.collectAsStateWithLifecycle()
    val selectedOsFilter by viewModel.selectedOsFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(EverCloudTab.FLEET) }
    var activePhoneId by remember { mutableStateOf<String?>(null) }
    var createSheetProfile by remember { mutableStateOf<DeviceProfile?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingSpecsPhone by remember { mutableStateOf<CloudPhone?>(null) }
    var snapshotTargetPhone by remember { mutableStateOf<CloudPhone?>(null) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val phonesList = (phonesState as? UiState.Success)?.data ?: emptyList()
    val snapshotsList = (snapshotsState as? UiState.Success)?.data ?: emptyList()
    val activePhone = activePhoneId?.let { id -> phonesList.firstOrNull { it.id == id } }

    if (activePhone != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            PhoneConsoleScreen(
                phone = activePhone,
                onBack = { activePhoneId = null },
                onTogglePower = { viewModel.togglePower(activePhone) },
                onReboot = { viewModel.rebootPhone(activePhone) },
                onSnapshot = { snapshotTargetPhone = activePhone },
                onToggleForever = { enabled -> viewModel.toggleForeverMode(activePhone, enabled) },
                onUpdateOs = { dark, wall, apps, notes, toast ->
                    viewModel.updateVirtualOsState(
                        phone = activePhone,
                        darkAppearance = dark,
                        wallpaperIndex = wall,
                        installedApps = apps,
                        notesText = notes,
                        toastMessage = toast
                    )
                }
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )
        }
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AllInclusive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            ForeverBadge(compact = true)
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { showSignOutDialog = true },
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = stringResource(R.string.cd_sign_out),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            EverCloudTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = when (tab) {
                                                EverCloudTab.FLEET -> if (selected) Icons.Rounded.PhoneIphone else Icons.Outlined.PhoneIphone
                                                EverCloudTab.DEVICES -> if (selected) Icons.Rounded.Devices else Icons.Outlined.Devices
                                                EverCloudTab.SNAPSHOTS -> if (selected) Icons.Rounded.CameraAlt else Icons.Outlined.CameraAlt
                                            },
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentTab != EverCloudTab.SNAPSHOTS) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                createSheetProfile = CloudCatalog.deviceProfiles.first()
                                showCreateSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("New Phone", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("fab_new_phone")
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            EverCloudTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = when (tab) {
                                                EverCloudTab.FLEET -> if (selected) Icons.Rounded.PhoneIphone else Icons.Outlined.PhoneIphone
                                                EverCloudTab.DEVICES -> if (selected) Icons.Rounded.Devices else Icons.Outlined.Devices
                                                EverCloudTab.SNAPSHOTS -> if (selected) Icons.Rounded.CameraAlt else Icons.Outlined.CameraAlt
                                            },
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            EverCloudTab.FLEET -> FleetScreen(
                                phonesState = phonesState,
                                snapshotCount = snapshotsList.size,
                                selectedFilter = selectedOsFilter,
                                searchQuery = searchQuery,
                                isMutating = isMutating,
                                onFilterChange = viewModel::setOsFilter,
                                onSearchChange = viewModel::setSearchQuery,
                                onOpenPhone = { phone -> activePhoneId = phone.id },
                                onTogglePower = viewModel::togglePower,
                                onEditSpecs = { phone -> editingSpecsPhone = phone },
                                onCreateSnapshot = { phone -> snapshotTargetPhone = phone },
                                onDeletePhone = { phone -> viewModel.deletePhone(phone) },
                                onOpenCreateSheet = { profile ->
                                    createSheetProfile = profile ?: CloudCatalog.deviceProfiles.first()
                                    showCreateSheet = true
                                },
                                onProvisionStarterTrio = viewModel::launchStarterTrio
                            )

                            EverCloudTab.DEVICES -> CatalogScreen(
                                onQuickLaunch = { profile ->
                                    viewModel.launchProfile(profile = profile) { newId ->
                                        activePhoneId = newId
                                    }
                                },
                                onCustomizeLaunch = { profile ->
                                    createSheetProfile = profile
                                    showCreateSheet = true
                                }
                            )

                            EverCloudTab.SNAPSHOTS -> SnapshotsScreen(
                                snapshotsState = snapshotsState,
                                onRestore = { snap -> viewModel.restoreSnapshot(snap, phonesList) },
                                onRename = viewModel::renameSnapshot,
                                onDelete = viewModel::deleteSnapshot
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        CreatePhoneSheet(
            initialProfile = createSheetProfile ?: CloudCatalog.deviceProfiles.first(),
            onDismiss = { showCreateSheet = false },
            onCreate = { profile, name, region, ram, storage, hz, forever ->
                showCreateSheet = false
                viewModel.launchProfile(
                    profile = profile,
                    customName = name,
                    region = region,
                    ramGb = ram,
                    storageGb = storage,
                    refreshHz = hz,
                    foreverMode = forever
                ) { newId ->
                    currentTab = EverCloudTab.FLEET
                    activePhoneId = newId
                }
            }
        )
    }

    val targetSpecs = editingSpecsPhone
    if (targetSpecs != null) {
        EditSpecsDialog(
            phone = targetSpecs,
            onDismiss = { editingSpecsPhone = null },
            onSave = { name, region, ram, storage, hz ->
                editingSpecsPhone = null
                viewModel.updateSpecs(targetSpecs, name, region, ram, storage, hz)
            }
        )
    }

    val targetSnap = snapshotTargetPhone
    if (targetSnap != null) {
        CreateSnapshotDialog(
            phone = targetSnap,
            onDismiss = { snapshotTargetPhone = null },
            onConfirm = { label ->
                snapshotTargetPhone = null
                viewModel.createSnapshot(targetSnap, label)
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Account & Forever Guarantee") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Signed in as ${userEmail ?: "Google User"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = stringResource(R.string.no_paywall_guarantee),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        activePhoneId = null
                        signOut(credentialManager, scope)
                    }
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
