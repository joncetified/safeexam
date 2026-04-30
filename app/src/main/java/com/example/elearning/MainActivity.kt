package com.example.elearning

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var appBarConfiguration: AppBarConfiguration
    private var lockTaskRequested = false

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF && isExamActive()) {
                PortalRepositoryProvider.repository.recordSecurityEvent(
                    type = "SCREEN_OFF",
                    message = "Perangkat dimatikan atau layar terkunci saat ujian berlangsung.",
                )
            }
        }
    }

    private val topLevelDestinations = setOf(
        R.id.loginFragment,
        R.id.portalFragment,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PortalRepositoryProvider.initialize(applicationContext)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootLayout) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.setPadding(
                binding.toolbar.paddingLeft,
                systemBars.top,
                binding.toolbar.paddingRight,
                binding.toolbar.paddingBottom,
            )
            binding.bottomNav.setPadding(
                binding.bottomNav.paddingLeft,
                binding.bottomNav.paddingTop,
                binding.bottomNav.paddingRight,
                systemBars.bottom,
            )
            insets
        }

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(topLevelDestinations)
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)

        if (PortalRepositoryProvider.repository.isLoggedIn() &&
            navController.currentDestination?.id == R.id.loginFragment
        ) {
            navController.navigate(R.id.action_loginFragment_to_portalFragment)
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isLoggedIn = PortalRepositoryProvider.repository.isLoggedIn()
            binding.bottomNav.isVisible = false
            binding.toolbar.isVisible = destination.id == R.id.loginFragment && !isLoggedIn
            if (destination.id == R.id.loginFragment) {
                binding.toolbar.title = getString(R.string.app_name)
            }
        }

        registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    fun activateExamLock() {
        if (lockTaskRequested) {
            return
        }

        lockTaskRequested = true
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )

        try {
            startLockTask()
        } catch (_: IllegalStateException) {
            PortalRepositoryProvider.repository.recordSecurityEvent(
                type = "LOCK_TASK_UNAVAILABLE",
                message = "Mode kiosk tidak dapat diaktifkan penuh pada perangkat ini.",
            )
        }
    }

    fun releaseExamLock() {
        if (!lockTaskRequested) {
            return
        }

        try {
            stopLockTask()
        } catch (_: IllegalStateException) {
            // Device may not be in lock task mode; restoring UI is still valid.
        }
        lockTaskRequested = false
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (isExamActive()) {
            PortalRepositoryProvider.repository.recordSecurityEvent(
                type = "APP_LEAVE_ATTEMPT",
                message = "Siswa mencoba meninggalkan aplikasi ujian.",
            )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus && isExamActive()) {
            PortalRepositoryProvider.repository.recordSecurityEvent(
                type = "WINDOW_FOCUS_LOST",
                message = "Jendela ujian kehilangan fokus.",
            )
        }
    }

    override fun onDestroy() {
        unregisterReceiver(screenOffReceiver)
        super.onDestroy()
    }

    private fun isExamActive(): Boolean {
        return PortalRepositoryProvider.repository.getCurrentExamSession() != null
    }
}
