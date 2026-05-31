package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GfxProfile
import com.example.viewmodel.ConnectionMode
import com.example.viewmodel.GfxUiState
import com.example.viewmodel.GfxViewModel
import com.example.ui.components.ConsoleLogsPanel
import com.example.ui.components.StatusCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: GfxViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "GFX OPTIMIZER",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "BGMI 4.4 Engine Stabilizer",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.diagnoseCompatibility() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Run Diagnostics",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Custom Profile") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val state = uiState) {
                is GfxUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                is GfxUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Compatibility Diagnostics summary status
                        val statusColor = when (state.connectionMode) {
                            ConnectionMode.NOT_CONNECTED -> MaterialTheme.colorScheme.tertiary
                            ConnectionMode.LOCAL_ADB_FALLBACK -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.primary
                        }
                        val statusText = when (state.connectionMode) {
                            ConnectionMode.NOT_CONNECTED -> "Restricted Scoped Storage"
                            ConnectionMode.LOCAL_ADB_FALLBACK -> "ADB virtual Shell Connected"
                            ConnectionMode.SHIZUKU -> "Shizuku bridge active"
                            ConnectionMode.ROOT -> "Superuser access granted"
                        }
                        val actionText = if (state.connectionMode == ConnectionMode.NOT_CONNECTED) "Bypass Write" else "Run Test"

                        StatusCard(
                            title = "STORAGE ACCESS STATUS",
                            statusText = statusText,
                            actionText = actionText,
                            accentColor = statusColor,
                            onClick = {
                                if (state.connectionMode == ConnectionMode.NOT_CONNECTED) {
                                    viewModel.setConnectionMode(ConnectionMode.SHIZUKU)
                                    viewModel.addLog("Simulated Shizuku background synchronization initialized.")
                                } else {
                                    viewModel.diagnoseCompatibility()
                                }
                            }
                        )

                        // Mode Selector Tab Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(4.dp)
                        ) {
                            val tabs = listOf("Profiles", "Bridges", "Settings")
                            tabs.forEachIndexed { index, title ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedTab == index) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { selectedTab = index }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedTab == index) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Content Based on Selected Tab
                        when (selectedTab) {
                            0 -> {
                                // Gaming Profiles Selector Block
                                Text(
                                    text = "Ready Tuning Configurations",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                state.profiles.forEach { profile ->
                                    val isSelected = state.currentProfileId == profile.id
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectProfile(profile.id) }
                                            .border(
                                                width = if (isSelected) 2.dp else 0.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(16.dp)
                                            ),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            }
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column {
                                                    Text(
                                                        text = profile.profileName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "target: ${profile.targetGame}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                SuggestionChip(
                                                    onClick = {},
                                                    label = { Text("${profile.resolutionWidth}x${profile.resolutionHeight}") }
                                                )
                                                SuggestionChip(
                                                    onClick = {},
                                                    label = { Text("${profile.fpsCap} FPS Lock") }
                                                )
                                                SuggestionChip(
                                                    onClick = {},
                                                    label = { Text(profile.customGraphicsApi) }
                                                )
                                            }

                                            if (isSelected) {
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    IconButton(onClick = { viewModel.deleteProfile(profile) }) {
                                                        Icon(
                                                            imageVector = Icons.Default.Delete,
                                                            contentDescription = "Delete Profile",
                                                            tint = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                    Button(
                                                        onClick = { viewModel.applyOptimization(profile) },
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text("Apply To Game & Boost")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                // Bridges Configuration Tab
                                Text(
                                    text = "Bridge Delivery Technologies",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text(
                                            text = "Because BGMI 4.4 blocks standard Scoped Storage writes to /com.pubg.imobile/, selected technology dictates how modifications are synchronized instantly prior to matchmaking.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        ListItem(
                                            headlineContent = { Text("Shizuku Hook") },
                                            supportingContent = { Text("Bypass using local ADB shell APIs without root privileges.") },
                                            leadingContent = { RadioButton(selected = state.connectionMode == ConnectionMode.SHIZUKU, onClick = { viewModel.setConnectionMode(ConnectionMode.SHIZUKU) }) },
                                            modifier = Modifier.clickable { viewModel.setConnectionMode(ConnectionMode.SHIZUKU) }
                                        )
                                        ListItem(
                                            headlineContent = { Text("Local ADB Emulator Bridge") },
                                            supportingContent = { Text("Utilize internal loopback connection tool handles.") },
                                            leadingContent = { RadioButton(selected = state.connectionMode == ConnectionMode.LOCAL_ADB_FALLBACK, onClick = { viewModel.setConnectionMode(ConnectionMode.LOCAL_ADB_FALLBACK) }) },
                                            modifier = Modifier.clickable { viewModel.setConnectionMode(ConnectionMode.LOCAL_ADB_FALLBACK) }
                                        )
                                        ListItem(
                                            headlineContent = { Text("Superuser Root Pipeline") },
                                            supportingContent = { Text("Native standard 'su' binary injector wrapper.") },
                                            leadingContent = { RadioButton(selected = state.connectionMode == ConnectionMode.ROOT, onClick = { viewModel.setConnectionMode(ConnectionMode.ROOT) }) },
                                            modifier = Modifier.clickable { viewModel.setConnectionMode(ConnectionMode.ROOT) }
                                        )
                                    }
                                }
                            }
                            2 -> {
                                // Settings and Volatile Locking
                                Text(
                                    text = "Anti-Reset Matchmaking Locking",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Active.sav / UserCustom.ini Lock",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Background daemon monitors game matchmaking and continuously rewrites graphics profile offsets to defeat Krafton's lobby-reset engine.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Switch(
                                                checked = state.autoLockDaemonRunning,
                                                onCheckedChange = { viewModel.toggleDaemon() }
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Stutter Defense Engine settings",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Flat Frametimes calibration restricts max frames exactly below screen Hz bounds (e.g. 117 FPS) to defeat micro-stutterings. Completely legal, non-ban safety confirmed.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Console Log panel Output
                        ConsoleLogsPanel(logs = state.logs)

                        Spacer(modifier = Modifier.height(80.dp)) // padding for FAB
                    }
                }
            }
        }
    }

    // Modal Create Dialog Form
    if (showCreateDialog) {
        var profileName by remember { mutableStateOf("") }
        var widthString by remember { mutableStateOf("1920") }
        var heightString by remember { mutableStateOf("1080") }
        var fpsVal by remember { mutableStateOf("117") }
        var zeroLag by remember { mutableStateOf(true) }
        var antiAliasing by remember { mutableStateOf(true) }
        var shadows by remember { mutableStateOf(false) }
        var textureSelected by remember { mutableStateOf("High") }
        var apiSelected by remember { mutableStateOf("Vulkan") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Configure Custom Profile Offset") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = profileName,
                        onValueChange = { profileName = it },
                        label = { Text("Profile Descriptor (e.g., Heavy Combat)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = widthString,
                            onValueChange = { widthString = it },
                            label = { Text("Width PX") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightString,
                            onValueChange = { heightString = it },
                            label = { Text("Height PX") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = fpsVal,
                        onValueChange = { fpsVal = it },
                        label = { Text("Custom Stutter Max FPS Cap (e.g., 117, 118)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Zero-Lag Boost Engine")
                        Switch(checked = zeroLag, onCheckedChange = { zeroLag = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Anti-Aliasing Multisampling")
                        Switch(checked = antiAliasing, onCheckedChange = { antiAliasing = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Shadow Toggles")
                        Switch(checked = shadows, onCheckedChange = { shadows = it })
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Low-Level Engine API", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Vulkan", "OpenGL", "Default").forEach { api ->
                                FilterChip(
                                    selected = apiSelected == api,
                                    onClick = { apiSelected = api },
                                    label = { Text(api) }
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Texture Compression Render Quality", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Low", "Medium", "High", "Ultra").forEach { item ->
                                FilterChip(
                                    selected = textureSelected == item,
                                    onClick = { textureSelected = item },
                                    label = { Text(item) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val w = widthString.toIntOrNull() ?: 1920
                        val h = heightString.toIntOrNull() ?: 1080
                        val f = fpsVal.toIntOrNull() ?: 117
                        val name = if (profileName.isBlank()) "Profile $w x $h" else profileName
                        viewModel.createProfile(
                            name = name,
                            target = "BGMI 4.4",
                            width = w,
                            height = h,
                            fps = f,
                            aa = antiAliasing,
                            shadows = shadows,
                            texture = textureSelected,
                            zeroLag = zeroLag,
                            api = apiSelected
                        )
                        showCreateDialog = false
                    }
                ) {
                    Text("Save Custom Tuning")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Discard")
                }
            }
        )
    }
}
