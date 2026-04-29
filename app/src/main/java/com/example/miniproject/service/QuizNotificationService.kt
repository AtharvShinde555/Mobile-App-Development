package com.example.miniproject.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.miniproject.MainActivity
import com.example.miniproject.R
import com.google.firebase.auth.FirebaseAuth

class QuizNotificationService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val score = intent?.getIntExtra("score", 0) ?: 0
        val total = intent?.getIntExtra("total", 0) ?: 0
        val subject = intent?.getStringExtra("subject") ?: "Quiz"

        showNotification(subject, score, total)
        sendEmailResult(subject, score, total)

        stopSelf()
        return START_NOT_STICKY
    }

    private fun showNotification(subject: String, score: Int, total: Int) {
        val channelId = "quiz_results_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Quiz Results", NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Quiz Completed: $subject")
            .setContentText("Score: $score/$total. Your result is ready to share!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }

    private fun sendEmailResult(subject: String, score: Int, total: Int) {
        val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
        
        // Use ACTION_SENDTO with mailto: for better compatibility
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:") 
            putExtra(Intent.EXTRA_EMAIL, arrayOf(userEmail))
            putExtra(Intent.EXTRA_SUBJECT, "Quiz Report: $subject")
            putExtra(Intent.EXTRA_TEXT, "Hello,\n\nYou have successfully completed the $subject quiz.\n\nFinal Score: $score/$total\n\nKeep learning!\nEngineer Quiz Pro Team")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            // This will open the email app immediately
            val chooser = Intent.createChooser(intent, "Send Result Report")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(chooser)
        } catch (e: Exception) {
            // Silently fail if no email app exists
        }
    }
}
