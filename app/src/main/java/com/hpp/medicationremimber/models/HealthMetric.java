package com.hpp.medicationremimber.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "health_metrics")
public class HealthMetric implements Parcelable {
    
    public enum MetricType {
        WEIGHT("weight"),
        BLOOD_PRESSURE("blood_pressure"),
        GLUCOSE("glucose"),
        TEMPERATURE("temperature"),
        PULSE("pulse"),
        HEART_RATE("heart_rate"),
        OXYGEN_SATURATION("oxygen_saturation"),
        CHOLESTEROL("cholesterol");
        
        private final String value;
        
        MetricType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static MetricType fromString(String value) {
            for (MetricType type : MetricType.values()) {
                if (type.getValue().equals(value)) {
                    return type;
                }
            }
            return WEIGHT;
        }
    }
    
    public enum Unit {
        KG("kg"),
        MMHG("mmHg"),
        MGD_L("mg/dL"),
        CELSIUS("°C"),
        BPM("bpm"),
        PERCENT("%");
        
        private final String value;
        
        Unit(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static Unit fromString(String value) {
            for (Unit unit : Unit.values()) {
                if (unit.getValue().equals(value)) {
                    return unit;
                }
            }
            return KG;
        }
    }
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private MetricType type;
    private double value;
    private Unit unit;
    private Date recordedAt;
    private String notes;
    private boolean isNormal;
    private String category; // normal, high, low, critical
    private String createdBy;
    private Date createdAt;
    private Date updatedAt;
    
    // For compound measurements like blood pressure
    private double secondaryValue; // e.g., diastolic pressure
    
    public HealthMetric() {}
    
    protected HealthMetric(Parcel in) {
        id = in.readLong();
        type = MetricType.fromString(in.readString());
        value = in.readDouble();
        unit = Unit.fromString(in.readString());
        
        long recordedAtLong = in.readLong();
        long createdAtLong = in.readLong();
        long updatedAtLong = in.readLong();
        
        recordedAt = recordedAtLong != -1 ? new Date(recordedAtLong) : null;
        createdAt = createdAtLong != -1 ? new Date(createdAtLong) : null;
        updatedAt = updatedAtLong != -1 ? new Date(updatedAtLong) : null;
        
        notes = in.readString();
        isNormal = in.readByte() != 0;
        category = in.readString();
        createdBy = in.readString();
        secondaryValue = in.readDouble();
    }
    
    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    
    public MetricType getType() { return type; }
    public void setType(MetricType type) { this.type = type; }
    
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    
    public Unit getUnit() { return unit; }
    public void setUnit(Unit unit) { this.unit = unit; }
    
    public Date getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Date recordedAt) { this.recordedAt = recordedAt; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public boolean isNormal() { return isNormal; }
    public void setNormal(boolean normal) { isNormal = normal; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
    
    public double getSecondaryValue() { return secondaryValue; }
    public void setSecondaryValue(double secondaryValue) { this.secondaryValue = secondaryValue; }
    
    public String getFormattedValue() {
        if (type == MetricType.BLOOD_PRESSURE) {
            return String.format("%.0f/%.0f %s", value, secondaryValue, unit.getValue());
        } else {
            return String.format("%.1f %s", value, unit.getValue());
        }
    }
    
    @Override
    public int describeContents() {
        return 0;
    }
    
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(type != null ? type.getValue() : null);
        dest.writeDouble(value);
        dest.writeString(unit != null ? unit.getValue() : null);
        dest.writeLong(recordedAt != null ? recordedAt.getTime() : -1);
        dest.writeLong(createdAt != null ? createdAt.getTime() : -1);
        dest.writeLong(updatedAt != null ? updatedAt.getTime() : -1);
        dest.writeString(notes);
        dest.writeByte((byte) (isNormal ? 1 : 0));
        dest.writeString(category);
        dest.writeString(createdBy);
        dest.writeDouble(secondaryValue);
    }
    
    public static final Creator<HealthMetric> CREATOR = new Creator<HealthMetric>() {
        @Override
        public HealthMetric createFromParcel(Parcel in) {
            return new HealthMetric(in);
        }
        
        @Override
        public HealthMetric[] newArray(int size) {
            return new HealthMetric[size];
        }
    };
    
    @Override
    public String toString() {
        return "HealthMetric{" +
                "id=" + id +
                ", type=" + type +
                ", value=" + value +
                ", unit=" + unit +
                ", recordedAt=" + recordedAt +
                ", category='" + category + '\'' +
                '}';
    }
}