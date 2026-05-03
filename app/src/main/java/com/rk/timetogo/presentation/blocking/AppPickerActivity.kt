package com.rk.timetogo.presentation.blocking

import android.Manifest
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rk.timetogo.R
import com.rk.timetogo.domain.model.BlockedApp
import kotlinx.coroutines.launch

class AppPickerActivity : AppCompatActivity() {

    private lateinit var vm: AppPickerViewModel

    private lateinit var rvApps: RecyclerView
    private lateinit var btnSaveBlockedApps: Button
    private lateinit var adapter: InstalledAppsAdapter

    private var isPermissionDialogVisible = false

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_picker)

        vm = ViewModelProvider(
            this,
            AppPickerViewModelFactory(this)
        )[AppPickerViewModel::class.java]

        rvApps = findViewById(R.id.rv_apps)
        btnSaveBlockedApps = findViewById(R.id.btn_save_blocked_apps)

        val provider = InstalledAppsProvider(this)
        val apps = provider.getAllInstalledApps()

        adapter = InstalledAppsAdapter(apps.toMutableList())

        rvApps.apply {
            layoutManager = LinearLayoutManager(this@AppPickerActivity)
            adapter = this@AppPickerActivity.adapter
        }

        btnSaveBlockedApps.setOnClickListener {
            val selectedApps = adapter.getSelectedApps().map { app ->
                BlockedApp(
                    packageName = app.packageName,
                    appName = app.appName
                )
            }

            vm.saveSelection(selectedApps)
        }

        observeViewModel()

        vm.loadSavedSelection()
        maybeRequestNotificationPermission()
    }

    override fun onResume() {
        super.onResume()
        showPermissionDialogsIfNeeded()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.savedPackages.collect { packages ->
                        adapter.applySelectedPackages(packages)
                    }
                }

                launch {
                    vm.events.collect { event ->
                        when (event) {
                            is AppPickerEvent.SelectionSaved -> handleSelectionSaved(event)
                        }
                    }
                }
            }
        }
    }

    private fun handleSelectionSaved(event: AppPickerEvent.SelectionSaved) {
        val hasUsage = BlockingPermissionHelper.hasUsageStatsPermission(this)
        val hasOverlay = BlockingPermissionHelper.hasOverlayPermission(this)

        when {
            event.selectedCount == 0 -> {
                AppBlockMonitorService.stop(this)
                Toast.makeText(
                    this,
                    "Список порожній. Моніторинг зупинено",
                    Toast.LENGTH_SHORT
                ).show()
            }

            hasUsage && hasOverlay -> {
                AppBlockMonitorService.start(this)
                Toast.makeText(
                    this,
                    "Збережено. Блокування увімкнено",
                    Toast.LENGTH_SHORT
                ).show()
            }

            else -> {
                AppBlockMonitorService.stop(this)
                Toast.makeText(
                    this,
                    "Збережено, але потрібно видати всі дозволи",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        finish()
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun showPermissionDialogsIfNeeded() {
        if (isPermissionDialogVisible) return

        val hasUsage = BlockingPermissionHelper.hasUsageStatsPermission(this)
        val hasOverlay = BlockingPermissionHelper.hasOverlayPermission(this)

        when {
            !hasUsage -> showUsageAccessDialog()
            !hasOverlay -> showOverlayDialog()
        }
    }

    private fun showUsageAccessDialog() {
        isPermissionDialogVisible = true

        AlertDialog.Builder(this)
            .setTitle("Потрібен доступ до статистики використання")
            .setMessage("Щоб блокування застосунків працювало, потрібно надати доступ до статистики використання.")
            .setCancelable(false)
            .setPositiveButton("Відкрити налаштування") { _: DialogInterface, _: Int ->
                BlockingPermissionHelper.openUsageAccessScreen(this)
            }
            .setNegativeButton("Скасувати", null)
            .setOnDismissListener {
                isPermissionDialogVisible = false
            }
            .show()
    }

    private fun showOverlayDialog() {
        isPermissionDialogVisible = true

        AlertDialog.Builder(this)
            .setTitle("Потрібен дозвіл на накладання поверх інших вікон")
            .setMessage("Щоб показувати екран блокування, потрібно дозволити накладання поверх інших вікон.")
            .setCancelable(false)
            .setPositiveButton("Відкрити налаштування") { _: DialogInterface, _: Int ->
                BlockingPermissionHelper.openOverlayPermissionScreen(this)
            }
            .setNegativeButton("Скасувати", null)
            .setOnDismissListener {
                isPermissionDialogVisible = false
            }
            .show()
    }
}