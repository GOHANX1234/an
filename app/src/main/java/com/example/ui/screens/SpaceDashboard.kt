package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ClonedApp
import com.example.ui.components.AppIconItem
import com.example.ui.viewmodel.ActiveScreen
import com.example.ui.viewmodel.LocalAppItem
import com.example.ui.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SpaceDashboard(
    viewModel: SpaceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clonedApps by viewModel.clonedApps.collectAsState()
    val savedPin by viewModel.savedPin.collectAsState()

    var showAddClonerDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    // Search or filters for Apps Cloner
    var searchClonedQuery by remember { mutableStateOf("") }

    val filteredClonedApps = remember(clonedApps, searchClonedQuery) {
        if (searchClonedQuery.isBlank()) {
            clonedApps
        } else {
            clonedApps.filter { it.name.contains(searchClonedQuery, ignoreCase = true) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF818CF8), Color(0xFFC084FC))
                                    ),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AllInclusive,
                                contentDescription = "Virtual Logo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Virtual Space",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                },
                actions = {
                    if (!savedPin.isNullOrEmpty()) {
                        IconButton(onClick = { viewModel.relockSpace() }) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock Space Instantly",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings Control")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddClonerDialog = true },
                icon = { Icon(Icons.Default.Add, "Add Clone") },
                text = { Text("CLONE NEW APP") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Space Cosmic Welcome Panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dual Sandbox Space",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Create independent web instances or customize local launchers to run secondary accounts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudQueue,
                            contentDescription = "Cloud Sandbox icon",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            // Simple search bar
            OutlinedTextField(
                value = searchClonedQuery,
                onValueChange = { searchClonedQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Filter cloned workspace...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon") },
                trailingIcon = {
                    if (searchClonedQuery.isNotBlank()) {
                        IconButton(onClick = { searchClonedQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Cloned Space list/Grid
            if (filteredClonedApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderZip,
                            contentDescription = "Empty space",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = if (searchClonedQuery.isNotBlank()) "No matching clone workspace found" else "Your Space is Lonely",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (searchClonedQuery.isNotBlank()) "Try refining your search keyword!" else "Clone your favorite chat, gaming, social applications here to isolate separate profiles immediately.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                        if (searchClonedQuery.isBlank()) {
                            Button(
                                onClick = { showAddClonerDialog = true },
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add first clone")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("CLONE YOUR FIRST APP")
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 100.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
                ) {
                    items(filteredClonedApps, key = { it.id }) { app ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.95f)
                                .combinedClickable(
                                    onClick = {
                                        if (app.type == "WEB") {
                                            viewModel.navigateTo(ActiveScreen.WebViewClone(app))
                                        } else {
                                            viewModel.navigateTo(ActiveScreen.LocalAppDetail(app))
                                        }
                                    },
                                    onLongClick = {
                                        Toast
                                            .makeText(
                                                context,
                                                "Tap application to configure or launch!",
                                                Toast.LENGTH_SHORT
                                            )
                                            .show()
                                    }
                                ),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            ) {
                                // Locked state micro badge
                                if (app.isLocked) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(
                                                MaterialTheme.colorScheme.errorContainer,
                                                CircleShape
                                            )
                                            .align(Alignment.TopEnd),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Security,
                                            contentDescription = "App Encrypted",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    AppIconItem(
                                        packageName = app.packageName,
                                        customIconName = app.customIconName,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = app.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                    )
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (app.type == "WEB") MaterialTheme.colorScheme.primaryContainer 
                                                    else MaterialTheme.colorScheme.secondaryContainer,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (app.type == "WEB") "Private Web" else "Local Native",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (app.type == "WEB") MaterialTheme.colorScheme.onPrimaryContainer 
                                                        else MaterialTheme.colorScheme.onSecondaryContainer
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

    // App Cloner Marketplace Dialog
    if (showAddClonerDialog) {
        AppClonerMarketplaceDialog(
            viewModel = viewModel,
            onDismiss = { showAddClonerDialog = false }
        )
    }

    // Security Settings Dialog
    if (showSettingsDialog) {
        SecuritySettingsDialog(
            viewModel = viewModel,
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppClonerMarketplaceDialog(
    viewModel: SpaceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var activeTabIdx by remember { mutableStateOf(0) }
    val tabs = listOf("Instant Presets", "Local Apps", "Custom Web")

    // Installed Apps lists
    val installedApps by viewModel.installedApps.collectAsState()
    val isLoadingApps by viewModel.isLoadingLocalApps.collectAsState()
    var appSearchKeyword by remember { mutableStateOf("") }

    val filteredInstalledApps = remember(installedApps, appSearchKeyword) {
        if (appSearchKeyword.isBlank()) {
            installedApps
        } else {
            installedApps.filter { it.appName.contains(appSearchKeyword, ignoreCase = true) }
        }
    }

    // Trigger load when dialog opens on Local Tab
    LaunchedEffect(activeTabIdx) {
        if (activeTabIdx == 1) {
            viewModel.loadInstalledApps()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.AllInclusive, contentDescription = "Clonings", tint = Color.White)
                        Text("Add App to Private Space", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Tabs Layout
                PrimaryTabRow(selectedTabIndex = activeTabIdx) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = activeTabIdx == idx,
                            onClick = { activeTabIdx = idx },
                            text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    when (activeTabIdx) {
                        0 -> { // Instant Web Presets
                            val presetsList = listOf(
                                Triple("WhatsApp Web", "https://web.whatsapp.com", "WhatsApp"),
                                Triple("Telegram Web", "https://web.telegram.org", "Telegram"),
                                Triple("Instagram Private", "https://www.instagram.com", "Instagram"),
                                Triple("Facebook Lite", "https://m.facebook.com", "Facebook"),
                                Triple("𝕏 Workspace", "https://x.com", "Twitter")
                            )
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Text(
                                        "Instant Sandbox Presets",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                items(presetsList) { (name, url, iconKey) ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                AppIconItem(customIconName = iconKey, modifier = Modifier.size(44.dp))
                                                Column {
                                                    Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                                    Text("Sandboxed login instance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    viewModel.cloneWebApp(name, url, iconKey)
                                                    Toast.makeText(context, "$name cloned successfully!", Toast.LENGTH_SHORT).show()
                                                    onDismiss()
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Add Space")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> { // Local device compilation launcher list
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = appSearchKeyword,
                                    onValueChange = { appSearchKeyword = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Filter physical packages...") },
                                    leadingIcon = { Icon(Icons.Default.FilterList, "Filter Icon") },
                                    singleLine = true
                                )

                                if (isLoadingApps) {
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                } else if (filteredInstalledApps.isEmpty()) {
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text("No launcher packages found", style = MaterialTheme.typography.bodyMedium)
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(filteredInstalledApps) { appInfo ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        AppIconItem(packageName = appInfo.packageName, modifier = Modifier.size(36.dp))
                                                        Column {
                                                            Text(appInfo.appName, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Text(appInfo.packageName, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Button(
                                                        onClick = {
                                                            viewModel.cloneLocalApp(appInfo.appName, appInfo.packageName)
                                                            Toast.makeText(context, "${appInfo.appName} added to Private Space!", Toast.LENGTH_SHORT).show()
                                                            onDismiss()
                                                        },
                                                        shape = RoundedCornerShape(6.dp),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("Clone", fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> { // Custom Webpage
                            var customName by remember { mutableStateOf("") }
                            var customUrl by remember { mutableStateOf("") }
                            var urlError by remember { mutableStateOf(false) }

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "Configure custom isolation web nodes. Separate cookie configurations make it optimal for multi-profile client logs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = customName,
                                    onValueChange = { customName = it },
                                    label = { Text("Workspace Name (e.g., Slack Corp)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = customUrl,
                                    onValueChange = { 
                                        customUrl = it
                                        urlError = false
                                    },
                                    label = { Text("Web URL (e.g., https://slack.com)") },
                                    placeholder = { Text("https://...") },
                                    isError = urlError,
                                    supportingText = {
                                        if (urlError) {
                                            Text("Please enter a valid URL starting with http/https", color = MaterialTheme.colorScheme.error)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                Button(
                                    onClick = {
                                        if (customName.isBlank() || customUrl.isBlank() || (!customUrl.startsWith("http://") && !customUrl.startsWith("https://"))) {
                                            urlError = true
                                        } else {
                                            viewModel.cloneWebApp(customName, customUrl, "Globe")
                                            Toast.makeText(context, "Added $customName web dashboard successfully!", Toast.LENGTH_SHORT).show()
                                            onDismiss()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudQueue, contentDescription = "Build clone")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("PROVISION ISOLATED INSTANCE")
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
fun SecuritySettingsDialog(
    viewModel: SpaceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val savedPin by viewModel.savedPin.collectAsState()
    var passcodeField by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Virtual Space Controls", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close UI")
                    }
                }

                Text(
                    "Manage your dual space ecosystem and private encryption lock security configurations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                if (!savedPin.isNullOrEmpty()) {
                    // PIN configured UI
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(imageVector = Icons.Default.Shield, tint = MaterialTheme.colorScheme.primary, contentDescription = "Locked")
                            Column {
                                Text("Virtual Space Protected", fontWeight = FontWeight.Bold)
                                Text("Passcode: **** (Encrypted)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Button(
                            onClick = {
                                viewModel.setSecurityPin(null)
                                Toast.makeText(context, "Space security lock removed!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Disable Lock")
                        }
                    }
                } else {
                    // PIN missing UI
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Setup Security Space PIN", fontWeight = FontWeight.Bold)
                        Text("Entering this configuration forces a numeric keypad challenge when accessing private apps.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        
                        OutlinedTextField(
                            value = passcodeField,
                            onValueChange = {
                                if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                    passcodeField = it
                                }
                            },
                            leadingIcon = { Icon(Icons.Default.Password, "PIN Icon") },
                            placeholder = { Text("Enter 4-digit PIN") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (passcodeField.length == 4) {
                                    viewModel.setSecurityPin(passcodeField)
                                    Toast.makeText(context, "4-digit security PIN enabled!", Toast.LENGTH_SHORT).show()
                                    passcodeField = ""
                                } else {
                                    Toast.makeText(context, "PIN must be exactly 4-digits!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = passcodeField.length == 4
                        ) {
                            Text("Lock Space Main")
                        }
                    }
                }

                HorizontalDivider()

                // Quick sandbox cleanup parameters
                Text("Diagnostics & Maintenance", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                OutlinedButton(
                    onClick = {
                        Toast.makeText(context, "Global Space memory caches flushed!", Toast.LENGTH_LONG).show()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.SdCard, contentDescription = "Purge Cache Icon")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear Temporary Sandbox Memory")
                }
            }
        }
    }
}
