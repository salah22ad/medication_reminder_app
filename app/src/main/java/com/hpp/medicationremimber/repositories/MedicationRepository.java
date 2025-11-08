package com.hpp.medicationremimber.repositories;

import android.app.Application;

import com.hpp.medicationremimber.models.Medication;
import com.hpp.medicationremimber.models.MedicationLog;
import com.hpp.medicationremimber.utils.FirebaseUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MedicationRepository {
    
    private Application application;
    
    public interface OnMedicationsLoadedListener {
        void onSuccess(List<Medication> medications);
        void onFailure(String error);
    }
    
    public interface OnMedicationSavedListener {
        void onSuccess(Medication savedMedication);
        void onFailure(String error);
    }
    
    public interface OnMedicationDeletedListener {
        void onSuccess();
        void onFailure(String error);
    }
    
    public interface OnMedicationLogSavedListener {
        void onSuccess(MedicationLog savedLog);
        void onFailure(String error);
    }
    
    public interface OnAdherenceCalculatedListener {
        void onSuccess(double adherenceRate);
        void onFailure(String error);
    }
    
    public interface OnMedicationLogsLoadedListener {
        void onSuccess(List<MedicationLog> logs);
        void onFailure(String error);
    }
    
    public MedicationRepository(Application application) {
        this.application = application;
    }
    
    public void getAllMedications(OnMedicationsLoadedListener listener) {
        // In a real app, this would query Firestore for medications
        // For now, return empty list as placeholder
        List<Medication> medications = new ArrayList<>();
        listener.onSuccess(medications);
    }
    
    public void insertMedication(Medication medication, OnMedicationSavedListener listener) {
        // Set timestamps
        if (medication.getCreatedAt() == null) {
            medication.setCreatedAt(new Date());
        }
        medication.setUpdatedAt(new Date());
        
        // Ensure medication has a createdBy field
        if (medication.getCreatedBy() == null) {
            medication.setCreatedBy("current_user"); // This should come from auth
        }
        
        FirebaseUtils.saveMedication(medication, new FirebaseUtils.OnMedicationSavedListener() {
            @Override
            public void onSuccess(String medicationId) {
                medication.setId(Long.parseLong(medicationId));
                if (listener != null) {
                    listener.onSuccess(medication);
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
    
    public void updateMedication(Medication medication, OnMedicationSavedListener listener) {
        medication.setUpdatedAt(new Date());
        
        FirebaseUtils.saveMedication(medication, new FirebaseUtils.OnMedicationSavedListener() {
            @Override
            public void onSuccess(String medicationId) {
                if (listener != null) {
                    listener.onSuccess(medication);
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
    
    public void deleteMedication(Medication medication, OnMedicationDeletedListener listener) {
        FirebaseUtils.deleteMedication(String.valueOf(medication.getId()));
        
        // Since Firestore deletion is asynchronous and we don't have a callback,
        // we'll consider it successful if the method completes without exception
        if (listener != null) {
            listener.onSuccess();
        }
    }
    
    public void insertMedicationLog(MedicationLog log, OnMedicationLogSavedListener listener) {
        // Set timestamps
        if (log.getCreatedAt() == null) {
            log.setCreatedAt(new Date());
        }
        
        // Ensure log has a createdBy field
        if (log.getCreatedBy() == null) {
            log.setCreatedBy("current_user"); // This should come from auth
        }
        
        FirebaseUtils.saveMedicationLog(log);
        
        // Since we don't have a callback for log saving, we'll consider it successful
        if (listener != null) {
            listener.onSuccess(log);
        }
    }
    
    public void calculateAdherenceRate(long medicationId, OnAdherenceCalculatedListener listener) {
        // In a real app, this would query logs for the medication and calculate adherence
        // For now, return a placeholder rate
        double adherenceRate = 85.0; // Placeholder
        if (listener != null) {
            listener.onSuccess(adherenceRate);
        }
    }
    
    public void getMedicationLogs(long medicationId, OnMedicationLogsLoadedListener listener) {
        // In a real app, this would query Firestore for medication logs
        // For now, return empty list as placeholder
        List<MedicationLog> logs = new ArrayList<>();
        listener.onSuccess(logs);
    }
    
    public List<Medication> getMedicationsForDate(Date date) {
        // In a real app, this would query medications scheduled for a specific date
        // For now, return empty list as placeholder
        return new ArrayList<>();
    }
    
    public void getUpcomingMedications(OnMedicationsLoadedListener listener) {
        // In a real app, this would query medications scheduled for the near future
        // For now, return empty list as placeholder
        List<Medication> medications = new ArrayList<>();
        listener.onSuccess(medications);
    }
    
    public void getOverdueMedications(OnMedicationsLoadedListener listener) {
        // In a real app, this would query medications that are past their scheduled time
        // For now, return empty list as placeholder
        List<Medication> medications = new ArrayList<>();
        listener.onSuccess(medications);
    }
    
    public void searchMedications(String query, OnMedicationsLoadedListener listener) {
        // In a real app, this would perform a search query in Firestore
        // For now, return empty list as placeholder
        List<Medication> medications = new ArrayList<>();
        listener.onSuccess(medications);
    }
}