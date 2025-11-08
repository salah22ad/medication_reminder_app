package com.hpp.medicationremimber.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.hpp.medicationremimber.models.Medication;
import com.hpp.medicationremimber.models.MedicationLog;
import com.hpp.medicationremimber.models.User;
import com.hpp.medicationremimber.repositories.MedicationRepository;
import com.hpp.medicationremimber.repositories.UserRepository;

import java.util.Date;
import java.util.List;

public class MainViewModel extends AndroidViewModel {
    
    private UserRepository userRepository;
    private MedicationRepository medicationRepository;
    
    private MutableLiveData<User> _currentUser = new MutableLiveData<>();
    private MutableLiveData<List<Medication>> _allMedications = new MutableLiveData<>();
    private MutableLiveData<List<MedicationLog>> _medicationLogs = new MutableLiveData<>();
    private MutableLiveData<Boolean> _isLoading = new MutableLiveData<>();
    private MutableLiveData<String> _error = new MutableLiveData<>();
    private MutableLiveData<String> _success = new MutableLiveData<>();
    
    public LiveData<User> getCurrentUser() { return _currentUser; }
    public LiveData<List<Medication>> getAllMedications() { return _allMedications; }
    public LiveData<List<MedicationLog>> getMedicationLogs() { return _medicationLogs; }
    public LiveData<Boolean> getIsLoading() { return _isLoading; }
    public LiveData<String> getError() { return _error; }
    public LiveData<String> getSuccess() { return _success; }
    
    public MainViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
        medicationRepository = new MedicationRepository(application);
    }
    
    public void loadCurrentUser(String userId) {
        _isLoading.setValue(true);
        userRepository.getUserById(userId, new UserRepository.OnUserLoadedListener() {
            @Override
            public void onSuccess(User user) {
                _currentUser.postValue(user);
                _isLoading.postValue(false);
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
                _isLoading.postValue(false);
            }
        });
    }
    
    public void loadMedications() {
        _isLoading.setValue(true);
        medicationRepository.getAllMedications(new MedicationRepository.OnMedicationsLoadedListener() {
            @Override
            public void onSuccess(List<Medication> medications) {
                _allMedications.postValue(medications);
                _isLoading.postValue(false);
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
                _isLoading.postValue(false);
            }
        });
    }
    
    public void addMedication(Medication medication) {
        _isLoading.setValue(true);
        medicationRepository.insertMedication(medication, new MedicationRepository.OnMedicationSavedListener() {
            @Override
            public void onSuccess(Medication savedMedication) {
                _success.postValue("تم إضافة الدواء بنجاح");
                loadMedications(); // Refresh the list
                _isLoading.postValue(false);
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
                _isLoading.postValue(false);
            }
        });
    }
    
    public void updateMedication(Medication medication) {
        _isLoading.setValue(true);
        medicationRepository.updateMedication(medication, new MedicationRepository.OnMedicationSavedListener() {
            @Override
            public void onSuccess(Medication savedMedication) {
                _success.postValue("تم تحديث الدواء بنجاح");
                loadMedications(); // Refresh the list
                _isLoading.postValue(false);
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
                _isLoading.postValue(false);
            }
        });
    }
    
    public void deleteMedication(Medication medication) {
        _isLoading.setValue(true);
        medicationRepository.deleteMedication(medication, new MedicationRepository.OnMedicationDeletedListener() {
            @Override
            public void onSuccess() {
                _success.postValue("تم حذف الدواء بنجاح");
                loadMedications(); // Refresh the list
                _isLoading.postValue(false);
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
                _isLoading.postValue(false);
            }
        });
    }
    
    public void logMedicationTaken(Medication medication, Date takenTime) {
        MedicationLog log = new MedicationLog();
        log.setMedicationId(medication.getId());
        log.setScheduledTime(takenTime);
        log.setTakenTime(takenTime);
        log.setStatus(MedicationLog.LogStatus.TAKEN);
        log.setCreatedBy("user"); // This should come from current user
        log.setCreatedAt(new Date());
        log.setAdherenceGood(true);
        
        medicationRepository.insertMedicationLog(log, new MedicationRepository.OnMedicationLogSavedListener() {
            @Override
            public void onSuccess(MedicationLog savedLog) {
                _success.postValue("تم تسجيل تناول الدواء");
                loadMedications(); // Refresh the list to update success rates
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
            }
        });
    }
    
    public void logMedicationMissed(Medication medication, Date scheduledTime) {
        MedicationLog log = new MedicationLog();
        log.setMedicationId(medication.getId());
        log.setScheduledTime(scheduledTime);
        log.setStatus(MedicationLog.LogStatus.MISSED);
        log.setCreatedBy("user"); // This should come from current user
        log.setCreatedAt(new Date());
        log.setAdherenceGood(false);
        
        medicationRepository.insertMedicationLog(log, new MedicationRepository.OnMedicationLogSavedListener() {
            @Override
            public void onSuccess(MedicationLog savedLog) {
                _success.postValue("تم تسجيل تفويت الدواء");
                loadMedications(); // Refresh the list to update success rates
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
            }
        });
    }
    
    public void calculateAdherenceRate(Medication medication) {
        medicationRepository.calculateAdherenceRate(medication.getId(), new MedicationRepository.OnAdherenceCalculatedListener() {
            @Override
            public void onSuccess(double rate) {
                medication.setFrequency((int) rate); // Store as percentage
                updateMedication(medication);
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
            }
        });
    }
    
    public void updateUserSettings(User user) {
        _isLoading.setValue(true);
        userRepository.updateUser(user, new UserRepository.OnUserUpdatedListener() {
            @Override
            public void onSuccess(User updatedUser) {
                _currentUser.postValue(updatedUser);
                _success.postValue("تم تحديث الإعدادات بنجاح");
                _isLoading.postValue(false);
            }
            
            @Override
            public void onFailure(String error) {
                _error.postValue(error);
                _isLoading.postValue(false);
            }
        });
    }
    
    public void refreshData() {
        _success.setValue(null);
        _error.setValue(null);
        loadMedications();
    }
}