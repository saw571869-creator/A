package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.AppDatabase
import com.example.database.BarcodeEntity
import com.example.database.BarcodeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class VoltScreen {
    HOME,
    HISTORY,
    GENERATE,
    SETTINGS,
    CAMERA,
    PROFILE
}

class VoltViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val database = AppDatabase.getDatabase(context)
    private val repository = BarcodeRepository(database.barcodeDao())
    private val sharedPrefs = context.getSharedPreferences("volt_prefs", Context.MODE_PRIVATE)

    // Navigation state
    private val _currentScreen = MutableStateFlow(VoltScreen.HOME)
    val currentScreen: StateFlow<VoltScreen> = _currentScreen.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Search active state (to show/hide search bar in top app bar)
    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    // QR generator URL input
    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    private val _titleInput = MutableStateFlow("")
    val titleInput: StateFlow<String> = _titleInput.asStateFlow()

    // History flow representing barcodes
    val barcodes: StateFlow<List<BarcodeEntity>> = combine(
        repository.allBarcodes,
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter {
                it.title.contains(query, ignoreCase = true) || 
                it.url.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Settings States (stored in SharedPreferences)
    private val _muteNotifications = MutableStateFlow(sharedPrefs.getBoolean("mute_notifications", false))
    val muteNotifications = _muteNotifications.asStateFlow()

    private val _permNotifications = MutableStateFlow(sharedPrefs.getBoolean("perm_notifications", true))
    val permNotifications = _permNotifications.asStateFlow()

    private val _permPhotos = MutableStateFlow(sharedPrefs.getBoolean("perm_photos", true))
    val permPhotos = _permPhotos.asStateFlow()

    private val _permLocation = MutableStateFlow(sharedPrefs.getBoolean("perm_location", false))
    val permLocation = _permLocation.asStateFlow()

    private val _permOverlay = MutableStateFlow(sharedPrefs.getBoolean("perm_overlay", false))
    val permOverlay = _permOverlay.asStateFlow()

    private val _permMicrophone = MutableStateFlow(sharedPrefs.getBoolean("perm_microphone", false))
    val permMicrophone = _permMicrophone.asStateFlow()

    private val _permCamera = MutableStateFlow(sharedPrefs.getBoolean("perm_camera", true))
    val permCamera = _permCamera.asStateFlow()

    // Camera Screen lens facing state (true = Front, false = Back Camera)
    private val _isFrontCamera = MutableStateFlow(false)
    val isFrontCamera = _isFrontCamera.asStateFlow()

    fun navigateTo(screen: VoltScreen) {
        _currentScreen.value = screen
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearchActive() {
        _isSearchActive.value = !_isSearchActive.value
        if (!_isSearchActive.value) {
            _searchQuery.value = ""
        }
    }

    fun setUrlInput(url: String) {
        _urlInput.value = url
    }

    fun setTitleInput(title: String) {
        _titleInput.value = title
    }

    // Save generated QR Code to history db
    fun saveBarcode(title: String, url: String) {
        viewModelScope.launch {
            if (url.isNotBlank()) {
                val cleanTitle = if (title.isNotBlank()) title else "تلقائي - URL"
                val entity = BarcodeEntity(title = cleanTitle, url = url)
                repository.insertBarcode(entity)
                Toast.makeText(context, "تم حفظ الباركود بنجاح", Toast.LENGTH_SHORT).show()
                _urlInput.value = ""
                _titleInput.value = ""
            }
        }
    }

    fun toggleFavorite(barcode: BarcodeEntity) {
        viewModelScope.launch {
            repository.updateBarcode(barcode.copy(isFavorite = !barcode.isFavorite))
        }
    }

    fun deleteBarcode(barcode: BarcodeEntity) {
        viewModelScope.launch {
            repository.deleteBarcode(barcode)
            Toast.makeText(context, "تم حذف الباركود", Toast.LENGTH_SHORT).show()
        }
    }

    // Settings toggle helpers
    fun toggleMuteNotifications() {
        val newVal = !_muteNotifications.value
        _muteNotifications.value = newVal
        sharedPrefs.edit().putBoolean("mute_notifications", newVal).apply()
    }

    fun togglePermNotifications() {
        val newVal = !_permNotifications.value
        _permNotifications.value = newVal
        sharedPrefs.edit().putBoolean("perm_notifications", newVal).apply()
    }

    fun togglePermPhotos() {
        val newVal = !_permPhotos.value
        _permPhotos.value = newVal
        sharedPrefs.edit().putBoolean("perm_photos", newVal).apply()
    }

    fun togglePermLocation() {
        val newVal = !_permLocation.value
        _permLocation.value = newVal
        sharedPrefs.edit().putBoolean("perm_location", newVal).apply()
    }

    fun togglePermOverlay() {
        val newVal = !_permOverlay.value
        _permOverlay.value = newVal
        sharedPrefs.edit().putBoolean("perm_overlay", newVal).apply()
        
        val serviceIntent = Intent(context, com.example.service.VoltFloatingBubbleService::class.java)
        if (newVal) {
            if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M || android.provider.Settings.canDrawOverlays(context)) {
                try {
                    context.startService(serviceIntent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            try {
                context.stopService(serviceIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun togglePermMicrophone() {
        val newVal = !_permMicrophone.value
        _permMicrophone.value = newVal
        sharedPrefs.edit().putBoolean("perm_microphone", newVal).apply()
    }

    fun togglePermCamera() {
        val newVal = !_permCamera.value
        _permCamera.value = newVal
        sharedPrefs.edit().putBoolean("perm_camera", newVal).apply()
    }

    // Camera toggle
    fun toggleCameraLens() {
        _isFrontCamera.value = !_isFrontCamera.value
    }

    // Launcher for Social links
    fun launchSocial(network: String) {
        val intent = when (network.lowercase()) {
            "whatsapp" -> Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/9647881054569"))
            "tiktok" -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/@voltteam"))
            "instagram" -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/volt.drinks"))
            else -> null
        }
        intent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(it)
            } catch (e: Exception) {
                Toast.makeText(context, "الرابط غير متاح حالياً", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
