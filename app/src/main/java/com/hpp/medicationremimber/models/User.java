package com.hpp.medicationremimber.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.List;

@Entity(tableName = "users")
public class User implements Parcelable {
    
    public enum UserType {
        GUEST("guest"),
        REGISTERED("registered"),
        PREMIUM("premium");
        
        private final String value;
        
        UserType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static UserType fromString(String value) {
            for (UserType type : UserType.values()) {
                if (type.getValue().equals(value)) {
                    return type;
                }
            }
            return GUEST;
        }
    }
    
    @PrimaryKey
    private String userId;
    
    private String displayName;
    private String email;
    private String photoUrl;
    private UserType userType;
    private boolean isEmailVerified;
    private Date createdAt;
    private Date lastLoginAt;
    private String deviceId;
    private String deviceModel;
    private String appVersion;
    private int totalMedications;
    private int streakDays;
    private int bestStreak;
    private double adherenceRate;
    private boolean notificationsEnabled;
    private boolean soundEnabled;
    private boolean vibrationEnabled;
    private String language;
    private String timezone;
    
    public User() {}
    
    protected User(Parcel in) {
        userId = in.readString();
        displayName = in.readString();
        email = in.readString();
        photoUrl = in.readString();
        userType = UserType.fromString(in.readString());
        isEmailVerified = in.readByte() != 0;
        
        long createdAtLong = in.readLong();
        long lastLoginAtLong = in.readLong();
        createdAt = createdAtLong != -1 ? new Date(createdAtLong) : null;
        lastLoginAt = lastLoginAtLong != -1 ? new Date(lastLoginAtLong) : null;
        
        deviceId = in.readString();
        deviceModel = in.readString();
        appVersion = in.readString();
        totalMedications = in.readInt();
        streakDays = in.readInt();
        bestStreak = in.readInt();
        adherenceRate = in.readDouble();
        notificationsEnabled = in.readByte() != 0;
        soundEnabled = in.readByte() != 0;
        vibrationEnabled = in.readByte() != 0;
        language = in.readString();
        timezone = in.readString();
    }
    
    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    
    public UserType getUserType() { return userType; }
    public void setUserType(UserType userType) { this.userType = userType; }
    
    public boolean isEmailVerified() { return isEmailVerified; }
    public void setEmailVerified(boolean emailVerified) { isEmailVerified = emailVerified; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public Date getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Date lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    
    public String getDeviceModel() { return deviceModel; }
    public void setDeviceModel(String deviceModel) { this.deviceModel = deviceModel; }
    
    public String getAppVersion() { return appVersion; }
    public void setAppVersion(String appVersion) { this.appVersion = appVersion; }
    
    public int getTotalMedications() { return totalMedications; }
    public void setTotalMedications(int totalMedications) { this.totalMedications = totalMedications; }
    
    public int getStreakDays() { return streakDays; }
    public void setStreakDays(int streakDays) { this.streakDays = streakDays; }
    
    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }
    
    public double getAdherenceRate() { return adherenceRate; }
    public void setAdherenceRate(double adherenceRate) { this.adherenceRate = adherenceRate; }
    
    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }
    
    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean soundEnabled) { this.soundEnabled = soundEnabled; }
    
    public boolean isVibrationEnabled() { return vibrationEnabled; }
    public void setVibrationEnabled(boolean vibrationEnabled) { this.vibrationEnabled = vibrationEnabled; }
    
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    
    public boolean isPremium() {
        return userType == UserType.PREMIUM;
    }
    
    public void updateLastLogin() {
        this.lastLoginAt = new Date();
    }
    
    @Override
    public int describeContents() {
        return 0;
    }
    
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(userId);
        dest.writeString(displayName);
        dest.writeString(email);
        dest.writeString(photoUrl);
        dest.writeString(userType != null ? userType.getValue() : null);
        dest.writeByte((byte) (isEmailVerified ? 1 : 0));
        dest.writeLong(createdAt != null ? createdAt.getTime() : -1);
        dest.writeLong(lastLoginAt != null ? lastLoginAt.getTime() : -1);
        dest.writeString(deviceId);
        dest.writeString(deviceModel);
        dest.writeString(appVersion);
        dest.writeInt(totalMedications);
        dest.writeInt(streakDays);
        dest.writeInt(bestStreak);
        dest.writeDouble(adherenceRate);
        dest.writeByte((byte) (notificationsEnabled ? 1 : 0));
        dest.writeByte((byte) (soundEnabled ? 1 : 0));
        dest.writeByte((byte) (vibrationEnabled ? 1 : 0));
        dest.writeString(language);
        dest.writeString(timezone);
    }
    
    public static final Creator<User> CREATOR = new Creator<User>() {
        @Override
        public User createFromParcel(Parcel in) {
            return new User(in);
        }
        
        @Override
        public User[] newArray(int size) {
            return new User[size];
        }
    };
    
    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", displayName='" + displayName + '\'' +
                ", email='" + email + '\'' +
                ", userType=" + userType +
                ", isEmailVerified=" + isEmailVerified +
                '}';
    }
}