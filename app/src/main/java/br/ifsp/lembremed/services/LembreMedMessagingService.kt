package br.ifsp.lembremed.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import br.ifsp.lembremed.MainActivity
import br.ifsp.lembremed.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class LembreMedMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        saveTokenToFirestore(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val title = remoteMessage.notification?.title ?: "LembreMed"
        val body = remoteMessage.notification?.body ?: "É hora de tomar seu medicamento"

        val medicationId = remoteMessage.data["medicationId"] ?: ""
        val medicationName = remoteMessage.data["medicationName"] ?: ""
        val userId = remoteMessage.data["userId"] ?: ""
        val dose = remoteMessage.data["dose"]?.toIntOrNull() ?: 1
        val alarmId = remoteMessage.data["alarmId"] ?: ""  // ADICIONAR: Extrair alarmId da notificação
        val scheduledTime = remoteMessage.data["scheduledTime"] ?: ""  // ADICIONAR: Extrair scheduledTime

        android.util.Log.d("FCMNotification", "Notificação recebida - medicationId: $medicationId, alarmId: $alarmId, scheduledTime: $scheduledTime")

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null && currentUser.uid == userId) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                createNotificationChannel()
            }
            showNotification(title, body, medicationId, medicationName, userId, dose, alarmId, scheduledTime)
        }
    }

    private fun showNotification(
        title: String,
        body: String,
        medicationId: String,
        medicationName: String,
        userId: String,
        dose: Int,
        alarmId: String,
        scheduledTime: String
    ) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Usar alarmId para criar um ID único para cada notificação
        val notificationId = if (alarmId.isNotEmpty()) {
            alarmId.hashCode()
        } else {
            medicationId.hashCode() + System.currentTimeMillis().toInt()
        }

        android.util.Log.d("FCMNotification", "Criando notificação com ID: $notificationId para alarmId: $alarmId")

        val contentIntent = Intent(this, MainActivity::class.java).apply {
            action = "br.ifsp.lembremed.OPEN_MEDICATION"
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("medicationId", medicationId)
            putExtra("userId", userId)
            putExtra("medicationName", medicationName)
            putExtra("alarmId", alarmId)  // ADICIONAR: Passar alarmId
            putExtra("from", "notification")
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Criar botão de ação "Confirmar" que marca como tomado
        val takenIntent = Intent(this, br.ifsp.lembremed.receivers.MedicationActionReceiver::class.java).apply {
            action = "MEDICATION_TAKEN"
            putExtra("medicationId", medicationId)
            putExtra("medicationName", medicationName)
            putExtra("userId", userId)
            putExtra("dose", dose)
            putExtra("alarmId", alarmId)  // ADICIONAR: Passar alarmId para o receiver
            putExtra("scheduledTime", scheduledTime)  // ADICIONAR: Passar scheduledTime
        }

        val takenPendingIntent = PendingIntent.getBroadcast(
            this,
            notificationId + 1,  // ID diferente para o botão
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, "lembremed_medications")
            .setSmallIcon(R.drawable.pilulas)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    private fun saveTokenToFirestore(token: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .update("fcmToken", token)
            .addOnFailureListener { e ->
                android.util.Log.e("FCM", "Erro ao salvar token: ${e.message}")
            }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel() {
        val name = "LembreMed Medicamentos"
        val descriptionText = "Notificações para lembretes de medicamentos"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel("lembremed_medications", name, importance).apply {
            description = descriptionText
            enableVibration(true)
            enableLights(true)
            lightColor = Color.GREEN
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}
