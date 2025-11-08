package com.hpp.medicationremimber.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.hpp.medicationremimber.R;
import com.hpp.medicationremimber.models.User;
import com.hpp.medicationremimber.utils.DeviceInfoUtils;
import com.hpp.medicationremimber.utils.FirebaseUtils;

import java.util.Date;

public class LoginActivity extends AppCompatActivity {
    
    private static final int RC_SIGN_IN = 9001;
    
    private FirebaseAuth firebaseAuth;
    private GoogleSignInClient googleSignInClient;
    private MaterialButton btnGoogleLogin;
    private MaterialButton btnContinueAsGuest;
    private MaterialTextView tvTitle;
    private MaterialTextView tvSubtitle;
    private View progressBar;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        initializeFirebase();
        setupGoogleSignIn();
        setupViews();
        setupClickListeners();
    }
    
    private void initializeFirebase() {
        firebaseAuth = FirebaseAuth.getInstance();
    }
    
    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .requestProfile()
                .build();
        
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }
    
    private void setupViews() {
        btnGoogleLogin = findViewById(R.id.btn_google_login);
        btnContinueAsGuest = findViewById(R.id.btn_continue_as_guest);
        tvTitle = findViewById(R.id.tv_title);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        progressBar = findViewById(R.id.progress_bar);
        
        tvTitle.setText(R.string.login_title);
        tvSubtitle.setText(R.string.login_subtitle);
    }
    
    private void setupClickListeners() {
        btnGoogleLogin.setOnClickListener(v -> signInWithGoogle());
        btnContinueAsGuest.setOnClickListener(v -> continueAsGuest());
    }
    
    private void signInWithGoogle() {
        showProgress();
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }
    
    private void continueAsGuest() {
        showProgress();
        
        // Create guest user
        User guestUser = new User();
        guestUser.setUserId("guest_" + System.currentTimeMillis());
        guestUser.setDisplayName("ضيف");
        guestUser.setUserType(User.UserType.GUEST);
        guestUser.setDeviceId(DeviceInfoUtils.getDeviceId(this));
        guestUser.setDeviceModel(DeviceInfoUtils.getDeviceModel());
        guestUser.setLanguage("ar");
        guestUser.setTimezone("Asia/Riyadh");
        guestUser.setCreatedAt(new Date());
        guestUser.setNotificationsEnabled(true);
        guestUser.setSoundEnabled(true);
        guestUser.setVibrationEnabled(true);
        
        // Save guest user to Firebase
        FirebaseUtils.saveUserData(guestUser, new FirebaseUtils.OnUserDataSavedListener() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    hideProgress();
                    Toast.makeText(LoginActivity.this, "مرحباً بك كضيف", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                });
            }
            
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    hideProgress();
                    Toast.makeText(LoginActivity.this, "خطأ: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    firebaseAuthWithGoogle(account);
                }
            } catch (ApiException e) {
                Log.w("LoginActivity", "Google sign in failed", e);
                hideProgress();
                Toast.makeText(this, "فشل تسجيل الدخول: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void firebaseAuthWithGoogle(GoogleSignInAccount account) {
        AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                            if (firebaseUser != null) {
                                createOrUpdateUser(firebaseUser);
                            }
                        } else {
                            hideProgress();
                            Toast.makeText(LoginActivity.this, "فشل في تسجيل الدخول", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
    
    private void createOrUpdateUser(FirebaseUser firebaseUser) {
        User user = new User();
        user.setUserId(firebaseUser.getUid());
        user.setDisplayName(firebaseUser.getDisplayName());
        user.setEmail(firebaseUser.getEmail());
        user.setPhotoUrl(firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : null);
        user.setUserType(User.UserType.REGISTERED);
        user.setEmailVerified(firebaseUser.isEmailVerified());
        user.setDeviceId(DeviceInfoUtils.getDeviceId(this));
        user.setDeviceModel(DeviceInfoUtils.getDeviceModel());
        user.setLanguage("ar");
        user.setTimezone("Asia/Riyadh");
        user.setCreatedAt(new Date());
        user.setLastLoginAt(new Date());
        user.setNotificationsEnabled(true);
        user.setSoundEnabled(true);
        user.setVibrationEnabled(true);
        
        // Check if user data exists, if so delete guest data and create user data
        FirebaseUtils.saveUserData(user, new FirebaseUtils.OnUserDataSavedListener() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    hideProgress();
                    Toast.makeText(LoginActivity.this, "مرحباً " + user.getDisplayName(), Toast.LENGTH_SHORT).show();
                    navigateToMain();
                });
            }
            
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    hideProgress();
                    Toast.makeText(LoginActivity.this, "خطأ: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    
    private void showProgress() {
        progressBar.setVisibility(View.VISIBLE);
        btnGoogleLogin.setEnabled(false);
        btnContinueAsGuest.setEnabled(false);
    }
    
    private void hideProgress() {
        progressBar.setVisibility(View.GONE);
        btnGoogleLogin.setEnabled(true);
        btnContinueAsGuest.setEnabled(true);
    }
    
    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            // User is already signed in, navigate to main activity
            navigateToMain();
        }
    }
}