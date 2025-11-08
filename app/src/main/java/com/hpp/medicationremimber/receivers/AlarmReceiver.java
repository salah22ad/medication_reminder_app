package com.hpp.medicationremimber.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.hpp.medicationremimber.services.ReminderService;

public class AlarmReceiver extends BroadcastReceiver {
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String medicationName = intent.getStringExtra("medication_name");
        String dosage = intent.getStringExtra("dosage");
        String instructions = intent.getStringExtra("instructions");
        
        // Start reminder service
        Intent serviceIntent = new Intent(context, ReminderService.class);
        serviceIntent.putExtra("medication_name", medicationName);
        serviceIntent.putExtra("dosage", dosage);
        serviceIntent.putExtra("instructions", instructions);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }
}