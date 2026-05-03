package com.rk.timetogo.presentation

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.rk.timetogo.R
import com.rk.timetogo.di.AppContainer
import com.rk.timetogo.presentation.blocking.AppBlockMonitorService
import com.rk.timetogo.presentation.blocking.BlockingPermissionHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        restoreBlockingIfNeeded()
    }

    private fun restoreBlockingIfNeeded() {
        lifecycleScope.launch {
            val hasBlockedApps = withContext(Dispatchers.IO) {
                AppContainer
                    .getBlockedPackageNamesUseCase(this@MainActivity)
                    .invoke()
                    .isNotEmpty()
            }

            if (
                hasBlockedApps &&
                BlockingPermissionHelper.hasUsageStatsPermission(this@MainActivity) &&
                BlockingPermissionHelper.hasOverlayPermission(this@MainActivity)
            ) {
                AppBlockMonitorService.start(this@MainActivity)
            }
        }
    }
}