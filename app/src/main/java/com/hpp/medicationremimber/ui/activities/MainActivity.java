package com.hpp.medicationremimber.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.hpp.medicationremimber.R;
import com.hpp.medicationremimber.adapters.MedicationAdapter;
import com.hpp.medicationremimber.models.Medication;
import com.hpp.medicationremimber.models.User;
import com.hpp.medicationremimber.ui.fragments.HealthMetricsFragment;
import com.hpp.medicationremimber.ui.fragments.HomeFragment;
import com.hpp.medicationremimber.ui.fragments.ReportsFragment;
import com.hpp.medicationremimber.ui.fragments.SettingsFragment;
import com.hpp.medicationremimber.viewmodels.MainViewModel;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity implements MedicationAdapter.OnMedicationClickListener {
    
    private MainViewModel viewModel;
    private MedicationAdapter medicationAdapter;
    private RecyclerView medicationsRecyclerView;
    private FloatingActionButton fabAdd;
    private BottomNavigationView bottomNavigation;
    private Toolbar toolbar;
    
    private User currentUser;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        setupViews();
        setupViewModel();
        setupToolbar();
        setupBottomNavigation();
        setupFAB();
        
        checkCurrentUser();
        loadMedications();
    }
    
    private void setupViews() {
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        fabAdd = findViewById(R.id.fab_add);
        medicationsRecyclerView = findViewById(R.id.medications_recycler_view);
        
        // Setup RecyclerView
        medicationAdapter = new MedicationAdapter(this);
        medicationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        medicationsRecyclerView.setAdapter(medicationAdapter);
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        
        // Observe medications
        viewModel.getAllMedications().observe(this, this::updateMedicationsList);
        
        // Observe loading state
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading) {
                showProgress();
            } else {
                hideProgress();
            }
        });
        
        // Observe error state
        viewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                showError(error);
            }
        });
        
        // Observe current user
        viewModel.getCurrentUser().observe(this, this::updateUserInfo);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }
    }
    
    private void setupBottomNavigation() {
        bottomNavigation.setOnNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_medications) {
                selectedFragment = new HomeFragment(); // Medications are in HomeFragment
            } else if (itemId == R.id.nav_health) {
                selectedFragment = new HealthMetricsFragment();
            } else if (itemId == R.id.nav_reports) {
                selectedFragment = new ReportsFragment();
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            }
            
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .commit();
                return true;
            }
            return false;
        });
        
        // Set default selection
        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }
    
    private void setupFAB() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddMedicationActivity.class);
            startActivity(intent);
        });
    }
    
    private void checkCurrentUser() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) {
            // User is not logged in, redirect to login
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        
        // Load user data
        viewModel.loadCurrentUser(firebaseUser.getUid());
    }
    
    private void loadMedications() {
        viewModel.loadMedications();
    }
    
    private void updateMedicationsList(List<Medication> medications) {
        medicationAdapter.updateMedications(medications);
        
        // Show/hide empty state
        if (medications.isEmpty()) {
            medicationsRecyclerView.setVisibility(View.GONE);
            findViewById(R.id.empty_state).setVisibility(View.VISIBLE);
        } else {
            medicationsRecyclerView.setVisibility(View.VISIBLE);
            findViewById(R.id.empty_state).setVisibility(View.GONE);
        }
    }
    
    private void updateUserInfo(User user) {
        currentUser = user;
        if (user != null) {
            // Update UI based on user type
            if (user.isPremium()) {
                // Hide ads for premium users
                findViewById(R.id.ad_container).setVisibility(View.GONE);
            }
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        
        if (itemId == R.id.menu_add_medication) {
            Intent intent = new Intent(MainActivity.this, AddMedicationActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.menu_health_metrics) {
            Intent intent = new Intent(MainActivity.this, HealthMetricsActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.menu_reports) {
            Intent intent = new Intent(MainActivity.this, ReportsActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.menu_settings) {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.menu_purchase) {
            Intent intent = new Intent(MainActivity.this, PurchaseActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.menu_logout) {
            logout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    public void onMedicationClick(Medication medication) {
        // Navigate to medication details or edit
        Intent intent = new Intent(MainActivity.this, EditMedicationActivity.class);
        intent.putExtra("medication", medication);
        startActivity(intent);
    }
    
    @Override
    public void onMedicationDelete(Medication medication) {
        // Show confirmation dialog
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(R.string.action_delete)
                .setMessage(R.string.msg_confirm_delete)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteMedication(medication);
                    Toast.makeText(this, R.string.msg_medication_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
    
    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Toast.makeText(this, "تم تسجيل الخروج بنجاح", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
    
    private void showProgress() {
        findViewById(R.id.progress_bar).setVisibility(View.VISIBLE);
    }
    
    private void hideProgress() {
        findViewById(R.id.progress_bar).setVisibility(View.GONE);
    }
    
    private void showError(String error) {
        Snackbar.make(findViewById(R.id.main_container), error, Snackbar.LENGTH_LONG).show();
    }
}