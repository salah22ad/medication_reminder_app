package com.hpp.medicationremimber.utils;

import android.util.Log;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.hpp.medicationremimber.models.Medication;
import com.hpp.medicationremimber.models.MedicationLog;
import com.hpp.medicationremimber.models.HealthMetric;
import com.hpp.medicationremimber.models.User;

import java.util.HashMap;
import java.util.Map;

public class FirebaseUtils {
    
    private static final String TAG = "FirebaseUtils";
    private static FirebaseFirestore db = FirebaseFirestore.getInstance();
    
    public interface OnUserDataSavedListener {
        void onSuccess();
        void onFailure(String error);
    }
    
    public interface OnMedicationSavedListener {
        void onSuccess(String medicationId);
        void onFailure(String error);
    }
    
    public interface OnHealthMetricSavedListener {
        void onSuccess(String metricId);
        void onFailure(String error);
    }
    
    public interface OnUserDataLoadedListener {
        void onSuccess(User user);
        void onFailure(String error);
    }
    
    public static void saveUserData(User user, OnUserDataSavedListener listener) {
        DocumentReference userRef = db.collection("users").document(user.getUserId());
        
        Map<String, Object> userData = new HashMap<>();
        userData.put("displayName", user.getDisplayName());
        userData.put("email", user.getEmail());
        userData.put("photoUrl", user.getPhotoUrl());
        userData.put("userType", user.getUserType().getValue());
        userData.put("isEmailVerified", user.isEmailVerified());
        userData.put("createdAt", user.getCreatedAt());
        userData.put("lastLoginAt", user.getLastLoginAt());
        userData.put("deviceId", user.getDeviceId());
        userData.put("deviceModel", user.getDeviceModel());
        userData.put("appVersion", user.getAppVersion());
        userData.put("totalMedications", user.getTotalMedications());
        userData.put("streakDays", user.getStreakDays());
        userData.put("bestStreak", user.getBestStreak());
        userData.put("adherenceRate", user.getAdherenceRate());
        userData.put("notificationsEnabled", user.isNotificationsEnabled());
        userData.put("soundEnabled", user.isSoundEnabled());
        userData.put("vibrationEnabled", user.isVibrationEnabled());
        userData.put("language", user.getLanguage());
        userData.put("timezone", user.getTimezone());
        
        userRef.set(userData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User data saved successfully");
                    if (listener != null) {
                        listener.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving user data", e);
                    if (listener != null) {
                        listener.onFailure(e.getMessage());
                    }
                });
    }
    
    public static void loadUserData(String userId, OnUserDataLoadedListener listener) {
        DocumentReference userRef = db.collection("users").document(userId);
        userRef.get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (listener != null) {
                            listener.onSuccess(user);
                        }
                    } else {
                        if (listener != null) {
                            listener.onFailure("User data not found");
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading user data", e);
                    if (listener != null) {
                        listener.onFailure(e.getMessage());
                    }
                });
    }
    
    public static void saveMedication(Medication medication, OnMedicationSavedListener listener) {
        DocumentReference medicationRef;
        
        if (medication.getId() == 0) {
            // New medication
            medicationRef = db.collection("medications").document();
            medication.setId(Long.parseLong(medicationRef.getId()));
        } else {
            // Update existing medication
            medicationRef = db.collection("medications").document(String.valueOf(medication.getId()));
        }
        
        Map<String, Object> medicationData = new HashMap<>();
        medicationData.put("name", medication.getName());
        medicationData.put("type", medication.getType());
        medicationData.put("dosage", medication.getDosage());
        medicationData.put("instructions", medication.getInstructions());
        medicationData.put("startDate", medication.getStartDate());
        medicationData.put("endDate", medication.getEndDate());
        medicationData.put("reminderType", medication.getReminderType().getValue());
        medicationData.put("reminderTimes", medication.getReminderTimes());
        medicationData.put("isActive", medication.isActive());
        medicationData.put("color", medication.getColor());
        medicationData.put("notes", medication.getNotes());
        medicationData.put("frequency", medication.getFrequency());
        medicationData.put("createdBy", medication.getCreatedBy());
        medicationData.put("createdAt", medication.getCreatedAt());
        medicationData.put("updatedAt", medication.getUpdatedAt());
        
        medicationRef.set(medicationData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Medication saved successfully");
                    if (listener != null) {
                        listener.onSuccess(medicationRef.getId());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving medication", e);
                    if (listener != null) {
                        listener.onFailure(e.getMessage());
                    }
                });
    }
    
    public static void deleteMedication(String medicationId) {
        DocumentReference medicationRef = db.collection("medications").document(medicationId);
        medicationRef.delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Medication deleted successfully"))
                .addOnFailureListener(e -> Log.e(TAG, "Error deleting medication", e));
    }
    
    public static void saveMedicationLog(MedicationLog log) {
        DocumentReference logRef = db.collection("medication_logs").document();
        
        Map<String, Object> logData = new HashMap<>();
        logData.put("medicationId", log.getMedicationId());
        logData.put("scheduledTime", log.getScheduledTime());
        logData.put("takenTime", log.getTakenTime());
        logData.put("status", log.getStatus().getValue());
        logData.put("notes", log.getNotes());
        logData.put("isAdherenceGood", log.isAdherenceGood());
        logData.put("createdBy", log.getCreatedBy());
        logData.put("createdAt", log.getCreatedAt());
        
        logRef.set(logData)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Medication log saved successfully"))
                .addOnFailureListener(e -> Log.e(TAG, "Error saving medication log", e));
    }
    
    public static void saveHealthMetric(HealthMetric metric, OnHealthMetricSavedListener listener) {
        DocumentReference metricRef = db.collection("health_metrics").document();
        
        Map<String, Object> metricData = new HashMap<>();
        metricData.put("type", metric.getType().getValue());
        metricData.put("value", metric.getValue());
        metricData.put("unit", metric.getUnit().getValue());
        metricData.put("recordedAt", metric.getRecordedAt());
        metricData.put("notes", metric.getNotes());
        metricData.put("isNormal", metric.isNormal());
        metricData.put("category", metric.getCategory());
        metricData.put("createdBy", metric.getCreatedBy());
        metricData.put("createdAt", metric.getCreatedAt());
        metricData.put("updatedAt", metric.getUpdatedAt());
        metricData.put("secondaryValue", metric.getSecondaryValue());
        
        metricRef.set(metricData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Health metric saved successfully");
                    if (listener != null) {
                        listener.onSuccess(metricRef.getId());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving health metric", e);
                    if (listener != null) {
                        listener.onFailure(e.getMessage());
                    }
                });
    }
}