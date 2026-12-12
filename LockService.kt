package com.profaj.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.provider.Settings

/** Fica a ouvir quando o ecrã liga e abre a pergunta ProFAJ. */
class LockService : Service() {
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_ON && Prefs.lockEnabled(context)) showQuestion(context)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH, "ProFAJ", NotificationManager.IMPORTANCE_LOW))
        nm.createNotificationChannel(NotificationChannel(CH_LOCK, "Pergunta ProFAJ", NotificationManager.IMPORTANCE_HIGH))
        val tap = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val n = Notification.Builder(this, CH)
            .setContentTitle("ProFAJ ativo")
            .setContentText("Vamos aprender falar quando ligar o ecrã")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(tap)
            .setOngoing(true)
            .build()
        startForeground(1, n)
        registerReceiver(receiver, IntentFilter(Intent.ACTION_SCREEN_ON))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        unregisterReceiver(receiver)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CH = "profaj_service"
        private const val CH_LOCK = "profaj_lock"

        fun start(ctx: Context) {
            ctx.startForegroundService(Intent(ctx, LockService::class.java))
        }

        fun showQuestion(ctx: Context) {
            val open = Intent(ctx, LockActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (Settings.canDrawOverlays(ctx)) {
                ctx.startActivity(open)
                return
            }
            // Sem permissão de sobreposição: notificação de ecrã inteiro.
            val pi = PendingIntent.getActivity(ctx, 2, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val n = Notification.Builder(ctx, CH_LOCK)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("ProFAJ")
                .setContentText("Responde para continuar")
                .setCategory(Notification.CATEGORY_ALARM)
                .setFullScreenIntent(pi, true)
                .setAutoCancel(true)
                .build()
            ctx.getSystemService(NotificationManager::class.java).notify(2, n)
        }
    }
}
