package com.yasuisoftwere.wakeupdetact

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.math.sqrt

class MotionService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelSensor: Sensor? = null
    private val client = OkHttpClient()

    override fun onCreate() {
        super.onCreate()

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        accelSensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        startForegroundProper()
    }

    private fun startForegroundProper() {
        val channelId = "motion_service_channel"

        // 通知チャンネル作成
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Motion Detection Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("動作検知中")
            .setContentText("スマホの動きを監視しています")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()

        // Android 14 以上は foregroundServiceType が必須
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                1,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SENSOR
            )
        } else {
            startForeground(1, notification)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        val ax = event.values[0]
        val ay = event.values[1]
        val az = event.values[2]

        val magnitude = sqrt(ax * ax + ay * ay + az * az)

        if (magnitude > 15) {
            sendMotionEvent()
        }
    }

    private fun sendMotionEvent() {
        Thread {
            try {
                val request = Request.Builder()
                    .url("https://example.com/api/motion")
                    .build()

                client.newCall(request).execute().use {
                    Log.d("MotionService", "API sent: ${it.code}")
                }
            } catch (e: Exception) {
                Log.e("MotionService", "API error", e)
            }
        }.start()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
