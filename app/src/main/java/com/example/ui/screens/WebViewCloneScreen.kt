package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ClonedApp
import com.example.ui.components.AppIconItem
import com.example.ui.viewmodel.SpaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewCloneScreen(
    app: ClonedApp,
    viewModel: SpaceViewModel,
    modifier: Modifier = Modifier
) {
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var isLoadingWeb by remember { mutableStateOf(true) }
    var currentProgress by remember { mutableStateOf(0) }
    var webTitle by remember { mutableStateOf(app.name) }
    var showNotepad by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf(app.customNotes) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(app.id) {
        viewModel.incrementLaunchCount(app)
        notesText = app.customNotes
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppIconItem(
                            customIconName = app.customIconName,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column {
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Isolated Private Instance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to launcher"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showNotepad = !showNotepad }) {
                        Icon(
                            imageVector = if (showNotepad) Icons.Default.EditNote else Icons.Default.Note,
                            contentDescription = "Sandbox Notepad",
                            tint = if (showNotepad) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                    IconButton(onClick = {
                        webViewInstance?.reload()
                    }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload Instance")
                    }
                    IconButton(onClick = {
                        // Clear cookies to completely log out cleanly
                        CookieManager.getInstance().removeAllCookies(null)
                        webViewInstance?.clearCache(true)
                        webViewInstance?.loadUrl(app.webUrl ?: "https://web.whatsapp.com")
                    }) {
                        Icon(imageVector = Icons.Default.CleaningServices, contentDescription = "Clear Cookies & Cache")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Web Loading Progress indicator
            if (isLoadingWeb) {
                LinearProgressIndicator(
                    progress = { currentProgress / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                // Main WebView Canvas
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = android.view.ViewGroup.LayoutParams(
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                android.view.ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            
                            // Configurations for high compability web app launches (like WhatsApp Web, Telegram Web)
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    isLoadingWeb = true
                                    currentProgress = 10
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoadingWeb = false
                                    // Try to register some standard title if possible
                                    view?.title?.let { t ->
                                        if (t.isNotBlank() && !t.contains("web.whatsapp") && !t.contains("telegram")) {
                                            webTitle = t
                                        }
                                    }
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    currentProgress = newProgress
                                }
                            }

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                cacheMode = WebSettings.LOAD_DEFAULT
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                
                                // Set modern User Agent so WhatsApp Web, Telegram Web load the Desktop or robust mobile interface
                                userAgentString = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                            }

                            loadUrl(app.webUrl ?: "https://web.whatsapp.com")
                            webViewInstance = this
                        }
                    },
                    update = {
                        // Keep instance updated if url is switched
                    }
                )

                // Split Sliding Notepad Drawer
                androidx.compose.animation.AnimatedVisibility(
                    visible = showNotepad,
                    enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                    exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(280.dp)
                        .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        .align(Alignment.CenterEnd)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Private Space Notes",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { showNotepad = false }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close notepad")
                                }
                            }

                            Text(
                                text = "Use this private ledger to jot down specific account logins, codes, or private details. They are stored securely in your SQLite Database.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = notesText,
                                onValueChange = {
                                    notesText = it
                                    viewModel.updateCloneNotes(app, it)
                                },
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                placeholder = { Text("Jot down dual account secrets...") },
                                textStyle = MaterialTheme.typography.bodyMedium
                            )

                            Button(
                                onClick = {
                                    viewModel.updateCloneNotes(app, notesText)
                                    showNotepad = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "Save Notes",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Dismiss", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
