package com.example.demoemptyactivity.notifications;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Random;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.auth.UserStore;

public class NotificationHelper {

    private static final String CHANNEL_ID = "wisniet_orders";

    // Wywołaj po złożeniu zamówienia (koszyk albo "Kup teraz")
    public static void orderPlaced(Context c, int itemCount, int total) {
        Context app = c.getApplicationContext();
        String login = UserStore.getCurrentUser(app);
        if (login == null) return;

        int number = 1000 + new Random().nextInt(9000);

        send(app, login, "Zamówienie #" + number + " złożone",
                "Dziękujemy! " + itemCount + " szt., razem " + total + " zł.");

        // Demo: po 15 s przychodzi informacja o wysyłce
        new Handler(Looper.getMainLooper()).postDelayed(() ->
                send(app, login, "Zamówienie #" + number + " wysłane",
                        "Sprzedający nadał paczkę."), 15000);
    }

    // Zapisuje na liście i pokazuje powiadomienie systemowe
    public static void send(Context app, String login, String title, String message) {
        NotificationStore.add(app, login, title, message);
        showSystemNotification(app, title, message);
    }

    @SuppressLint("MissingPermission")
    private static void showSystemNotification(Context app, String title, String message) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return; // brak zgody, powiadomienie jest tylko na liście w aplikacji
        }

        createChannel(app);

        Intent intent = new Intent(app, NotificationsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pending = PendingIntent.getActivity(app, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(app, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_noti)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setColor(0xFFCC3D49)
                .setContentIntent(pending)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        try {
            NotificationManagerCompat.from(app)
                    .notify((int) (System.currentTimeMillis() % Integer.MAX_VALUE), builder.build());
        } catch (SecurityException ignored) {
        }
    }

    private static void createChannel(Context app) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Zamówienia i powiadomienia", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager nm = app.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}
