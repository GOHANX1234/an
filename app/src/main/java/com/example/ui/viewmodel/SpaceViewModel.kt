package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ClonedApp
import com.example.data.SpaceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LocalAppItem(
    val appName: String,
    val packageName: String,
    val isSystem: Boolean
)

sealed interface ActiveScreen {
    object Dashboard : ActiveScreen
    data class WebViewClone(val app: ClonedApp) : ActiveScreen
    data class LocalAppDetail(val app: ClonedApp) : ActiveScreen
}

class SpaceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SpaceRepository
    
    // Reactive flow of cloned apps from database
    val clonedApps: StateFlow<List<ClonedApp>>

    // Local system apps cached state
    private val _installedApps = MutableStateFlow<List<LocalAppItem>>(emptyList())
    val installedApps: StateFlow<List<LocalAppItem>> = _installedApps.asStateFlow()

    // Loading indicator for fetching local apps
    private val _isLoadingLocalApps = MutableStateFlow(false)
    val isLoadingLocalApps: StateFlow<Boolean> = _isLoadingLocalApps.asStateFlow()

    // Security Lock states
    private val _savedPin = MutableStateFlow<String?>(null)
    val savedPin: StateFlow<String?> = _savedPin.asStateFlow()

    private val _isSpaceUnlocked = MutableStateFlow(false)
    val isSpaceUnlocked: StateFlow<Boolean> = _isSpaceUnlocked.asStateFlow()

    // Navigation and interactive states
    private val _activeScreen = MutableStateFlow<ActiveScreen>(ActiveScreen.Dashboard)
    val activeScreen: StateFlow<ActiveScreen> = _activeScreen.asStateFlow()

    init {
        val database = AppDatabase.getInstance(application)
        repository = SpaceRepository(database.dao())
        clonedApps = repository.allClonedApps.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Load security pin and app launcher configurations
        viewModelScope.launch {
            val pin = repository.getConfig("security_pin")
            _savedPin.value = pin
            _isSpaceUnlocked.value = pin.isNullOrEmpty()
        }
    }

    fun navigateTo(screen: ActiveScreen) {
        _activeScreen.value = screen
    }

    fun navigateBack() {
        _activeScreen.value = ActiveScreen.Dashboard
    }

    // Security locks
    fun setSecurityPin(pin: String?) {
        viewModelScope.launch {
            if (pin.isNullOrEmpty()) {
                repository.saveConfig("security_pin", "")
                _savedPin.value = null
                _isSpaceUnlocked.value = true
            } else {
                repository.saveConfig("security_pin", pin)
                _savedPin.value = pin
                _isSpaceUnlocked.value = false
            }
        }
    }

    fun unlockSpace(pinEntered: String): Boolean {
        return if (pinEntered == _savedPin.value) {
            _isSpaceUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun relockSpace() {
        if (!_savedPin.value.isNullOrEmpty()) {
            _isSpaceUnlocked.value = false
        }
    }

    // Load installed apps using package manager in background
    fun loadInstalledApps() {
        if (_installedApps.value.isNotEmpty()) return // already loaded

        viewModelScope.launch {
            _isLoadingLocalApps.value = true
            val apps = withContext(Dispatchers.IO) {
                getInstalledLauncherApps(getApplication())
            }
            _installedApps.value = apps
            _isLoadingLocalApps.value = false
        }
    }

    private fun getInstalledLauncherApps(context: Context): List<LocalAppItem> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        return resolveInfos.mapNotNull { info ->
            val ai = info.activityInfo.applicationInfo
            val packageName = info.activityInfo.packageName
            // Skip our own app
            if (packageName == context.packageName) return@mapNotNull null
            
            val appName = pm.getApplicationLabel(ai).toString()
            val isSystem = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            LocalAppItem(appName, packageName, isSystem)
        }.distinctBy { it.packageName }.sortedBy { it.appName.lowercase() }
    }

    // Clone Actions
    fun cloneWebApp(name: String, url: String, iconKey: String) {
        viewModelScope.launch {
            val webApp = ClonedApp(
                name = name,
                type = "WEB",
                packageName = null,
                webUrl = url,
                customIconName = iconKey,
                createdTimestamp = System.currentTimeMillis()
            )
            repository.insertClonedApp(webApp)
        }
    }

    fun cloneLocalApp(name: String, packageName: String) {
        viewModelScope.launch {
            val localApp = ClonedApp(
                name = name,
                type = "LOCAL",
                packageName = packageName,
                webUrl = null,
                customIconName = "Android",
                createdTimestamp = System.currentTimeMillis()
            )
            repository.insertClonedApp(localApp)
        }
    }

    fun deleteClone(app: ClonedApp) {
        viewModelScope.launch {
            repository.deleteClonedApp(app)
            if (_activeScreen.value is ActiveScreen.WebViewClone && 
                (_activeScreen.value as ActiveScreen.WebViewClone).app.id == app.id) {
                _activeScreen.value = ActiveScreen.Dashboard
            } else if (_activeScreen.value is ActiveScreen.LocalAppDetail && 
                (_activeScreen.value as ActiveScreen.LocalAppDetail).app.id == app.id) {
                _activeScreen.value = ActiveScreen.Dashboard
            }
        }
    }

    fun incrementLaunchCount(app: ClonedApp) {
        viewModelScope.launch {
            val updated = app.copy(launchCount = app.launchCount + 1)
            repository.insertClonedApp(updated)
            // also update active screen reference if matches
            when (val screen = _activeScreen.value) {
                is ActiveScreen.WebViewClone -> {
                    if (screen.app.id == app.id) {
                        _activeScreen.value = ActiveScreen.WebViewClone(updated)
                    }
                }
                is ActiveScreen.LocalAppDetail -> {
                    if (screen.app.id == app.id) {
                        _activeScreen.value = ActiveScreen.LocalAppDetail(updated)
                    }
                }
                else -> {}
            }
        }
    }

    fun updateCloneNotes(app: ClonedApp, notes: String) {
        viewModelScope.launch {
            val updated = app.copy(customNotes = notes)
            repository.insertClonedApp(updated)
            // also update active screen reference if matches
            when (val screen = _activeScreen.value) {
                is ActiveScreen.LocalAppDetail -> {
                    if (screen.app.id == app.id) {
                        _activeScreen.value = ActiveScreen.LocalAppDetail(updated)
                    }
                }
                is ActiveScreen.WebViewClone -> {
                    if (screen.app.id == app.id) {
                        _activeScreen.value = ActiveScreen.WebViewClone(updated)
                    }
                }
                else -> {}
            }
        }
    }

    fun toggleCloneLock(app: ClonedApp) {
        viewModelScope.launch {
            val updated = app.copy(isLocked = !app.isLocked)
            repository.insertClonedApp(updated)
            when (val screen = _activeScreen.value) {
                is ActiveScreen.LocalAppDetail -> {
                    if (screen.app.id == app.id) {
                        _activeScreen.value = ActiveScreen.LocalAppDetail(updated)
                    }
                }
                is ActiveScreen.WebViewClone -> {
                    if (screen.app.id == app.id) {
                        _activeScreen.value = ActiveScreen.WebViewClone(updated)
                    }
                }
                else -> {}
            }
        }
    }
}
