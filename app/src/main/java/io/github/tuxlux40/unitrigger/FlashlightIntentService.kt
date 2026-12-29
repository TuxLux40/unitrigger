package io.github.tuxlux40.unitrigger

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

class FlashlightService : Service() {

    companion object {
        const val NOTIFICATION_ID = 12345
        const val NOTIFICATION_CHANNEL_ID = "unitrigger_flashlight"
        private const val TAG = "UniTrigger"
    }

    private lateinit var cameraManager: CameraManager
    private var flashEnabled = false
    private var torchCameraId: String? = null

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (torchCameraId == null || cameraId == torchCameraId) {
                flashEnabled = enabled
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        torchCameraId = findTorchCameraId()
        cameraManager.registerTorchCallback(torchCallback, null)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startAsForeground()
        val cameraId = torchCameraId
        if (cameraId == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            cameraManager.setTorchMode(cameraId, !flashEnabled)
        } catch (e: Exception) {
            Log.w(TAG, "Could not toggle torch", e)
            stopSelf()
            return START_NOT_STICKY
        }
        if (flashEnabled) {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startAsForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                getString(R.string.flashlight_on),
                NotificationManager.IMPORTANCE_LOW
            )
            channel.setSound(null, null)
            channel.enableVibration(false)
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_flashlight)
            .setContentTitle(getString(R.string.flashlight_on))
            .setContentText(getString(R.string.flashlight_on))
            .setSilent(true)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
    }

    private fun findTorchCameraId(): String? {
        return try {
            cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: cameraManager.cameraIdList.firstOrNull()
        } catch (e: Exception) {
            Log.w(TAG, "Could not list cameras", e)
            null
        }
    }

    override fun onDestroy() {
        if (::cameraManager.isInitialized) {
            cameraManager.unregisterTorchCallback(torchCallback)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
