package com.hpp.medicationremimber.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.hpp.medicationremimber.models.User;
import com.hpp.medicationremimber.utils.FirebaseUtils;

import java.util.Date;

public class UserRepository {
    
    private Application application;
    
    public interface OnUserLoadedListener {
        void onSuccess(User user);
        void onFailure(String error);
    }
    
    public interface OnUserUpdatedListener {
        void onSuccess(User updatedUser);
        void onFailure(String error);
    }
    
    public interface OnUserDeletedListener {
        void onSuccess();
        void onFailure(String error);
    }
    
    public UserRepository(Application application) {
        this.application = application;
    }
    
    public void getUserById(String userId, OnUserLoadedListener listener) {
        FirebaseUtils.loadUserData(userId, new FirebaseUtils.OnUserDataLoadedListener() {
            @Override
            public void onSuccess(User user) {
                if (listener != null) {
                    listener.onSuccess(user);
                }
            }
            
            @Override
            public void onFailure(String error) {
                if (listener != null) {
                    listener.onFailure(error);
                }
            }
        });
    }
    
    public void createUser(User user, OnUserLoadedListener listener) {
        // Set creation timestamp
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(new Date());
        }
        user.setUpdatedAt(new Date());
        
        FirebaseUtils.saveUserData(user, new FirebaseUtils.OnUserDataSavedListener() {
            @Override
            public void onSuccess() {
                if (listener != null) {
                    listener.onSuccess(user);
                }
            }
            
            @Override
            public void onFailure(String error) {
                if (listener != null) {
                    listener.onFailure(error);
                }
            }
        });
    }
    
    public void updateUser(User user, OnUserUpdatedListener listener) {
        user.setUpdatedAt(new Date());
        
        FirebaseUtils.saveUserData(user, new FirebaseUtils.OnUserDataSavedListener() {
            @Override
            public void onSuccess() {
                if (listener != null) {
                    listener.onSuccess(user);
                }
            }
            
            @Override
            public void onFailure(String error) {
                if (listener != null) {
                    listener.onFailure(error);
                }
            }
        });
    }
    
    public void updateUserLogin(User user) {
        user.setLastLoginAt(new Date());
        
        // Update only login timestamp
        FirebaseUtils.saveUserData(user, null);
    }
    
    public void deleteUser(String userId, OnUserDeletedListener listener) {
        // Delete user from Firestore (and potentially from Firebase Auth if needed)
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        db.collection("users").document(userId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) {
                        listener.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    if (listener != null) {
                        listener.onFailure(e.getMessage());
                    }
                });
    }
    
    public void upgradeToPremium(String userId, OnUserUpdatedListener listener) {
        getUserById(userId, new OnUserLoadedListener() {
            @Override
            public void onSuccess(User user) {
                user.setUserType(User.UserType.PREMIUM);
                user.setUpdatedAt(new Date());
                updateUser(user, listener);
            }
            
            @Override
            public void onFailure(String error) {
                if (listener != null) {
                    listener.onFailure(error);
                }
            }
        });
    }
    
    public void updateAdherenceStats(String userId, int streakDays, double adherenceRate) {
        getUserById(userId, new OnUserLoadedListener() {
            @Override
            public void onSuccess(User user) {
                user.setStreakDays(streakDays);
                user.setAdherenceRate(adherenceRate);
                
                // Update best streak if current streak is better
                if (streakDays > user.getBestStreak()) {
                    user.setBestStreak(streakDays);
                }
                
                user.setUpdatedAt(new Date());
                updateUser(user, null); // Don't need callback for stats update
            }
            
            @Override
            public void onFailure(String error) {
                // Handle error silently for stats updates
            }
        });
    }
    
    public void updateNotificationSettings(String userId, boolean notifications, boolean sound, boolean vibration) {
        getUserById(userId, new OnUserLoadedListener() {
            @Override
            public void onSuccess(User user) {
                user.setNotificationsEnabled(notifications);
                user.setSoundEnabled(sound);
                user.setVibrationEnabled(vibration);
                user.setUpdatedAt(new Date());
                updateUser(user, null); // Don't need callback for settings update
            }
            
            @Override
            public void onFailure(String error) {
                // Handle error silently for settings updates
            }
        });
    }
}