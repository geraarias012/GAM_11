package com.example.gam_11

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class PushNotificationService:FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("Token;",token)
        //Retrofit-Guardar el token
        //Room- Guardar este token
        //Debemos de guardar y enviar el token as un servidor, a una base datos
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                Log.d("FCM Token", token)
            } else {
                Log.e("FCM Token", "Error al obtener el token", task.exception)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        if (message.data.isNotEmpty()) {
            Log.d("Yo: ", "Datos recibidos: ${message.data}")
            val precio = message.data["precio"]
            Log.d("Yo: ", "Valor especifico: $precio")
        }

        message.notification?.let {
            Log.d("Notificacion: ", "Mensaje de notificacion: ${it.body} Titulo: ${it.title}")
            showNotification(it.title, it.body) // Llama a la función para mostrar la notificación
        }
    }

    private fun showNotification(title: String?, message: String?) {
        val notificationId = 0
        val channelId = "mi_channel_id"

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (title != null && message != null) {
            val notificationBuilder = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(notificationId, notificationBuilder.build())
        } else {
            Log.e("Notificacion", "Título o mensaje nulo, no se puede mostrar la notificación.")
        }
    }
}