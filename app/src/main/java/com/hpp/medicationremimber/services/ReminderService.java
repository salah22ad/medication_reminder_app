package com.hpp.medicationremimber.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.hpp.medicationremimber.R;
import com.hpp.medicationremimber.ui.activities.MainActivity;

public class ReminderService extends Service {
    
    private static final String CHANNEL_ID = "medication_reminder_channel";
    private static final int NOTIFICATION_ID = 1001;
    
    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String medicationName = intent.getStringExtra("medication_name");
            String dosage = intent.getStringExtra("dosage");
            String instructions = intent.getStringExtra("instructions");
            
            showMedicationNotification(medicationName, dosage, instructions);
        }
        
        return START_STICKY;
    }
    
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                CHANNEL_ID,
                "تذكير الأدوية",
                NotificationManager.IMPORTANCE_HIGH
            );
            serviceChannel.setDescription("قناة إشعارات تذكير الأدوية");
            serviceChannel.setShowBadge(true);
            serviceChannel.setVibrationPattern(new long[]{0, 1000, 500, 1000});
            
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }
    
    private void showMedicationNotification(String medicationName, String dosage, String instructions) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 
            0, 
            intent, 
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? 
                PendingIntent.FLAG_IMMUTABLE : PendingIntent.FLAG_UPDATE_CURRENT
        );
        
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_medication_vector)
                .setContentTitle("تذكير بتناول الدواء")
                .setContentText(medicationName + " - " + dosage)
                .setStyle(new NotificationCompat.BigTextStyle()
                    .bigText("حان وقت تناول " + medicationName + "\nالجرعة: " + dosage + 
                           (instructions != null ? "\n" + instructions : "")))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setVibrate(new long[]{0, 1000, 500, 1000})
                .setSound(null) // Don't use default sound for custom vibration
                .setContentIntent(pendingIntent)
                .setFullScreenIntent(pendingIntent, true)
                .build();
        
        startForeground(NOTIFICATION_ID, notification);
        
        // Stop service after showing notification
        stopSelf();
    }
}