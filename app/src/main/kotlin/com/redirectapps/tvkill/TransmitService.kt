/**
 * Simplified modern Kotlin port of TransmitService
 * Original: Jonas Lochmann / Sebastian Kappes
 * GPLv3
 */
package com.redirectapps.tvkill

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.MutableLiveData
import java.io.Serializable
import java.util.concurrent.Executors

sealed class TransmitServiceRequest : Serializable
data class TransmitServiceSendRequest(
    val action: TransmitServiceAction,
    val forever: Boolean,
    val brandName: String?
) : TransmitServiceRequest()
object TransmitServiceCancelRequest : TransmitServiceRequest()

enum class TransmitServiceAction { Off, Mute }
data class TransmitServiceProgress(val current: Int, val max: Int)
data class TransmitServiceStatus(
    val request: TransmitServiceSendRequest,
    val progress: TransmitServiceProgress?
)

class TransmitService : Service() {
    companion object {
        private const val EXTRA_REQUEST = "request"
        private const val NOTIFICATION_ID = 1
        const val NOTIFICATION_CHANNEL = "tvkill_transmission"
        val status = MutableLiveData<TransmitServiceStatus?>()

        fun buildIntent(request: TransmitServiceRequest, context: Context): Intent =
            Intent(context, TransmitService::class.java).apply {
                putExtra(EXTRA_REQUEST, request)
            }

        fun executeRequest(request: TransmitServiceRequest, context: Context) {
            val intent = buildIntent(request, context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }
    }

    private val executor = Executors.newSingleThreadExecutor()
    private var wakeLock: PowerManager.WakeLock? = null
    @Volatile private var cancelled = false

    override fun onCreate() {
        super.onCreate()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TVKILL::Transmit")
        wakeLock?.acquire(10 * 60 * 1000L)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(NOTIFICATION_CHANNEL, "TV Kill Transmission", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        @Suppress("DEPRECATION")
        val request = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getSerializableExtra(EXTRA_REQUEST, TransmitServiceRequest::class.java)
        } else {
            intent?.getSerializableExtra(EXTRA_REQUEST) as? TransmitServiceRequest
        } ?: return START_NOT_STICKY
        if (request is TransmitServiceCancelRequest) {
            cancelled = true
            stopSelf()
            return START_NOT_STICKY
        }
        if (request is TransmitServiceSendRequest) {
            cancelled = false
            startForeground(NOTIFICATION_ID, buildNotification("Transmitting..."))
            executor.submit {
                try {
                    status.postValue(TransmitServiceStatus(request, null))
                    if (request.forever) {
                        while (!cancelled) {
                            doTransmit(request)
                            Thread.sleep(500)
                        }
                    } else doTransmit(request)
                } catch (_: Exception) {
                } finally {
                    status.postValue(null)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun doTransmit(request: TransmitServiceSendRequest) {
        val brands = if (request.brandName == null) BrandContainer.allBrands
        else BrandContainer.allBrands.filter { it.designation == request.brandName }.toTypedArray()
        brands.forEach { brand ->
            if (cancelled) return
            when (request.action) {
                TransmitServiceAction.Off -> brand.kill(this)
                TransmitServiceAction.Mute -> brand.mute(this)
            }
        }
    }

    private fun buildNotification(text: String) =
        NotificationCompat.Builder(this, NOTIFICATION_CHANNEL)
            .setContentTitle("TV KILL").setContentText(text)
            .setSmallIcon(android.R.drawable.ic_media_play).setOngoing(true).build()

    override fun onDestroy() {
        cancelled = true
        wakeLock?.release()
        status.postValue(null)
        MainActivity.progressDialog?.dismiss()
        MainActivity.progressDialog = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
