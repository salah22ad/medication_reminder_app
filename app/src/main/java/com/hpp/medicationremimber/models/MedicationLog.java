package com.hpp.medicationremimber.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import java.util.Date;

import static androidx.room.ForeignKey.CASCADE;

@Entity(tableName = "medication_logs", 
        foreignKeys = @ForeignKey(entity = Medication.class, 
                                parentColumns = "id", 
                                childColumns = "medicationId", 
                                onDelete = CASCADE))
public class MedicationLog implements Parcelable {
    
    public enum LogStatus {
        TAKEN("taken"),
        MISSED("missed"),
        SNOOZED("snoozed"),
        SKIPPED("skipped");
        
        private final String value;
        
        LogStatus(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static LogStatus fromString(String value) {
            for (LogStatus status : LogStatus.values()) {
                if (status.getValue().equals(value)) {
                    return status;
                }
            }
            return MISSED;
        }
    }
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private long medicationId;
    private Date scheduledTime;
    private Date takenTime;
    private LogStatus status;
    private String notes;
    private boolean isAdherenceGood;
    private String createdBy;
    private Date createdAt;
    
    public MedicationLog() {}
    
    protected MedicationLog(Parcel in) {
        id = in.readLong();
        medicationId = in.readLong();
        
        long scheduledTimeLong = in.readLong();
        long takenTimeLong = in.readLong();
        scheduledTime = scheduledTimeLong != -1 ? new Date(scheduledTimeLong) : null;
        takenTime = takenTimeLong != -1 ? new Date(takenTimeLong) : null;
        
        status = LogStatus.fromString(in.readString());
        notes = in.readString();
        isAdherenceGood = in.readByte() != 0;
        createdBy = in.readString();
        
        long createdAtLong = in.readLong();
        createdAt = createdAtLong != -1 ? new Date(createdAtLong) : null;
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public long getMedicationId() { return medicationId; }
    public void setMedicationId(long medicationId) { this.medicationId = medicationId; }
    
    public Date getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(Date scheduledTime) { this.scheduledTime = scheduledTime; }
    
    public Date getTakenTime() { return takenTime; }
    public void setTakenTime(Date takenTime) { this.takenTime = takenTime; }
    
    public LogStatus getStatus() { return status; }
    public void setStatus(LogStatus status) { this.status = status; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public boolean isAdherenceGood() { return isAdherenceGood; }
    public void setAdherenceGood(boolean adherenceGood) { isAdherenceGood = adherenceGood; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    @Override
    public int describeContents() {
        return 0;
    }
    
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeLong(medicationId);
        dest.writeLong(scheduledTime != null ? scheduledTime.getTime() : -1);
        dest.writeLong(takenTime != null ? takenTime.getTime() : -1);
        dest.writeString(status != null ? status.getValue() : null);
        dest.writeString(notes);
        dest.writeByte((byte) (isAdherenceGood ? 1 : 0));
        dest.writeString(createdBy);
        dest.writeLong(createdAt != null ? createdAt.getTime() : -1);
    }
    
    public static final Creator<MedicationLog> CREATOR = new Creator<MedicationLog>() {
        @Override
        public MedicationLog createFromParcel(Parcel in) {
            return new MedicationLog(in);
        }
        
        @Override
        public MedicationLog[] newArray(int size) {
            return new MedicationLog[size];
        }
    };
    
    @Override
    public String toString() {
        return "MedicationLog{" +
                "id=" + id +
                ", medicationId=" + medicationId +
                ", scheduledTime=" + scheduledTime +
                ", takenTime=" + takenTime +
                ", status=" + status +
                ", isAdherenceGood=" + isAdherenceGood +
                '}';
    }
}