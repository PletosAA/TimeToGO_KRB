package com.rk.timetogo.presentation.blocking

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.rk.timetogo.R
import com.rk.timetogo.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppBlockMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var monitorJob: Job? = null

    private var overlayView: View? = null
    private lateinit var windowManager: WindowManager

    private var lastBlockedPackage: String? = null
    private var lastRedirectTimestamp: Long = 0L

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForegroundWithNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!BlockingPermissionHelper.hasUsageStatsPermission(this) ||
            !BlockingPermissionHelper.hasOverlayPermission(this)
        ) {
            stopSelf()
            return START_NOT_STICKY
        }

        startMonitoring()
        return START_STICKY
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        hideOverlay()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundWithNotification() {
        val channelId = "blocking_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "App blocking monitor",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("TimeToGO")
            .setContentText("Моніторинг заблокованих застосунків активний")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()

        startForeground(1001, notification)
    }

    private fun startMonitoring() {
        if (monitorJob?.isActive == true) return

        monitorJob = serviceScope.launch {
            while (isActive) {
                val blockedPackages = withContext(Dispatchers.IO) {
                    AppContainer
                        .getBlockedPackageNamesUseCase(applicationContext)
                        .invoke()
                }

                if (blockedPackages.isEmpty()) {
                    hideOverlay()
                    stopSelf()
                    return@launch
                }

                val topPackage = getTopPackageName()

                val shouldBlock = topPackage != null &&
                        topPackage != packageName &&
                        blockedPackages.contains(topPackage)

                if (shouldBlock) {
                    showOverlay(topPackage!!)
                    redirectToHomeIfNeeded(topPackage)
                } else {
                    lastBlockedPackage = null
                    hideOverlay()
                }

                delay(500)
            }
        }
    }

    private fun getTopPackageName(): String? {
        val usageStatsManager =
            getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 10_000

        val events = usageStatsManager.queryEvents(beginTime, endTime)
        val event = UsageEvents.Event()

        var lastPackage: String? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)

            val isForegroundEvent =
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                event.eventType == UsageEvents.Event.ACTIVITY_RESUMED)

            if (isForegroundEvent) {
                lastPackage = event.packageName
            }
        }

        if (lastPackage != null) return lastPackage

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            endTime - 60_000,
            endTime
        )

        return stats
            .maxByOrNull(UsageStats::getLastTimeUsed)
            ?.packageName
    }

    private fun redirectToHomeIfNeeded(blockedPackage: String) {
        val now = SystemClock.elapsedRealtime()
        val isSamePackage = lastBlockedPackage == blockedPackage
        val redirectedRecently = now - lastRedirectTimestamp < 1200L

        if (isSamePackage && redirectedRecently) return

        lastBlockedPackage = blockedPackage
        lastRedirectTimestamp = now

        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        startActivity(homeIntent)
    }

    private fun showOverlay(blockedPackage: String) {
        if (overlayView != null) {
            overlayView?.findViewById<TextView>(R.id.tvBlockedOverlayMessage)?.text =
                "Застосунок заблоковано:\n$blockedPackage"
            return
        }

        val inflater = LayoutInflater.from(this)
        overlayView = inflater.inflate(R.layout.view_block_overlay, null)

        overlayView?.findViewById<TextView>(R.id.tvBlockedOverlayMessage)?.text =
            "Застосунок заблоковано:\n$blockedPackage"

        overlayView?.findViewById<Button>(R.id.btnCloseBlockedOverlay)?.setOnClickListener {
            redirectToHomeIfNeeded(blockedPackage)
            hideOverlay()
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        try {
            windowManager.addView(overlayView, params)
        } catch (_: Exception) {
            overlayView = null
        }
    }

    private fun hideOverlay() {
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        overlayView = null
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, AppBlockMonitorService::class.java)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AppBlockMonitorService::class.java))
        }
    }
}