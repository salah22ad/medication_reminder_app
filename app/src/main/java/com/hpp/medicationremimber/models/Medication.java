package com.hpp.medicationremimber.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;
import java.util.List;

@Entity(tableName = "medications")
public class Medication implements Parcelable {
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String name;
    private String type;
    private String dosage;
    private String instructions;
    private Date startDate;
    private Date endDate;
    private ReminderType reminderType;
    private List<String> reminderTimes;
    private boolean isActive;
    private String color;
    private String notes;
    private int frequency;
    private String createdBy;
    private Date createdAt;
    private Date updatedAt;
    
    public enum ReminderType {
        DAILY("daily"),
        WEEKLY("weekly"),
        MONTHLY("monthly"),
        CUSTOM("custom");
        
        private final String value;
        
        ReminderType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static ReminderType fromString(String value) {
            for (ReminderType type : ReminderType.values()) {
                if (type.getValue().equals(value)) {
                    return type;
                }
            }
            return DAILY;
        }
    }
    
    public Medication() {}
    
    protected Medication(Parcel in) {
        id = in.readLong();
        name = in.readString();
        type = in.readString();
        dosage = in.readString();
        instructions = in.readString();
        
        long startDateLong = in.readLong();
        long endDateLong = in.readLong();
        startDate = startDateLong != -1 ? new Date(startDateLong) : null;
        endDate = endDateLong != -1 ? new Date(endDateLong) : null;
        
        reminderType = ReminderType.fromString(in.readString());
        reminderTimes = in.createStringArrayList();
        isActive = in.readByte() != 0;
        color = in.readString();
        notes = in.readString();
        frequency = in.readInt();
        createdBy = in.readString();
        
        long createdAtLong = in.readLong();
        long updatedAtLong = in.readLong();
        createdAt = createdAtLong != -1 ? new Date(createdAtLong) : null;
        updatedAt = updatedAtLong != -1 ? new Date(updatedAtLong) : null;
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    
    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    
    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    
    public ReminderType getReminderType() { return reminderType; }
    public void setReminderType(ReminderType reminderType) { this.reminderType = reminderType; }
    
    public List<String> getReminderTimes() { return reminderTimes; }
    public void setReminderTimes(List<String> reminderTimes) { this.reminderTimes = reminderTimes; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public int getFrequency() { return frequency; }
    public void setFrequency(int frequency) { this.frequency = frequency; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
    
    @Override
    public int describeContents() {
        return 0;
    }
    
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(name);
        dest.writeString(type);
        dest.writeString(dosage);
        dest.writeString(instructions);
        dest.writeLong(startDate != null ? startDate.getTime() : -1);
        dest.writeLong(endDate != null ? endDate.getTime() : -1);
        dest.writeString(reminderType != null ? reminderType.getValue() : null);
        dest.writeStringList(reminderTimes);
        dest.writeByte((byte) (isActive ? 1 : 0));
        dest.writeString(color);
        dest.writeString(notes);
        dest.writeInt(frequency);
        dest.writeString(createdBy);
        dest.writeLong(createdAt != null ? createdAt.getTime() : -1);
        dest.writeLong(updatedAt != null ? updatedAt.getTime() : -1);
    }
    
    public static final Creator<Medication> CREATOR = new Creator<Medication>() {
        @Override
        public Medication createFromParcel(Parcel in) {
            return new Medication(in);
        }
        
        @Override
        public Medication[] newArray(int size) {
            return new Medication[size];
        }
    };
    
    @Override
    public String toString() {
        return "Medication{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", dosage='" + dosage + '\'' +
                ", instructions='" + instructions + '\'' +
                ", reminderType=" + reminderType +
                ", isActive=" + isActive +
                '}';
    }
}