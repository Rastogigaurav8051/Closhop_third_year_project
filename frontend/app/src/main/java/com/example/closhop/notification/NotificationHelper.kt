package com.example.closhop.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.closhop.MainActivity
import com.example.closhop.R
import com.example.closhop.navigation.Screen

class NotificationHelper(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "closhop_channel_id"
        private const val CHANNEL_NAME = "CloShop Notifications"
        private const val CHANNEL_DESC = "Notifications for order and payment status"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, 
                CHANNEL_NAME, 
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESC
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createClickIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            // You can add extras here to navigate to a specific screen, e.g., My Orders
            putExtra("NAVIGATE_TO", Screen.MyOrdersScreen.route)
        }
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    fun showOrderSuccessfulNotification(orderId: Int) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with a real icon
            .setContentTitle("Order Successful!")
            .setContentText("Your order #$orderId has been placed successfully.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(createClickIntent())
            .setAutoCancel(true)

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            println("POST_NOTIFICATIONS permission not granted.")
            return
        }
        
        NotificationManagerCompat.from(context).notify(orderId, builder.build())
    }

    fun showPaymentSuccessfulNotification(orderId: Int) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with a real icon
            .setContentTitle("Payment Successful!")
            .setContentText("Payment for your order #$orderId was successful.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(createClickIntent())
            .setAutoCancel(true)

         if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            println("POST_NOTIFICATIONS permission not granted.")
            return
        }

        NotificationManagerCompat.from(context).notify(orderId + 1000, builder.build()) // Use a different ID to avoid overwriting
    }
}
