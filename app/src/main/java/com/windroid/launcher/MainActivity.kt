package com.windroid.launcher

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.windroid.core.root.RootRepository
import com.windroid.feature.launcher.ActiveWindow
import com.windroid.feature.launcher.HomeScreen
import com.windroid.feature.launcher.LauncherViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var rootRepository: RootRepository
    private val launcherViewModel: LauncherViewModel by viewModels()

    private val runtimePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        // Izin verilmezse her modul graceful fallback modunda calisir
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ilk acilista root iznini iste (Magisk / KernelSU prompt)
        lifecycleScope.launch {
            rootRepository.requestRootAccess()
        }

        requestCorePermissions()

        // Varsayilan launcher oldugu icin geri tusu masaustunu kapatmaz; acik pencere/menu varsa kapatir
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val st = launcherViewModel.state.value
                when {
                    st.startMenuOpen -> launcherViewModel.closeStartMenu()
                    st.actionCenterOpen -> launcherViewModel.closeActionCenter()
                    st.activeWindow != ActiveWindow.NONE -> launcherViewModel.closeWindow()
                }
            }
        })

        setContent {
            HomeScreen(viewModel = launcherViewModel)
        }
    }

    /** Klavye kisayollari: Win -> Baslat, Win+E -> Dosyalar, Win+I -> Ayarlar, ESC -> Kapat */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (event != null && event.isMetaPressed) {
            when (keyCode) {
                KeyEvent.KEYCODE_E -> {
                    launcherViewModel.openWindow(ActiveWindow.FILES)
                    return true
                }
                KeyEvent.KEYCODE_I -> {
                    launcherViewModel.openWindow(ActiveWindow.SETTINGS)
                    return true
                }
            }
        }
        return when (keyCode) {
            KeyEvent.KEYCODE_META_LEFT, KeyEvent.KEYCODE_META_RIGHT -> {
                launcherViewModel.toggleStartMenu()
                true
            }
            KeyEvent.KEYCODE_ESCAPE -> {
                launcherViewModel.closeStartMenu()
                launcherViewModel.closeActionCenter()
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    private fun requestCorePermissions() {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.add(Manifest.permission.BLUETOOTH_CONNECT)
            perms.add(Manifest.permission.BLUETOOTH_SCAN)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.NEARBY_WIFI_DEVICES)
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        runtimePermissionLauncher.launch(perms.toTypedArray())
    }
}
