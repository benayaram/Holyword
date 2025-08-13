package com.holywordapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.holywordapp.auth.LoginActivity;
import com.holywordapp.dashboard.AdminDashboardActivity;
import com.holywordapp.dashboard.UserDashboardActivity;

public class SplashActivity extends AppCompatActivity {
    
    private static final int SPLASH_DELAY = 2000; // 2 seconds
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        
        // Start splash timer
        new Handler(Looper.getMainLooper()).postDelayed(this::checkAuthAndNavigate, SPLASH_DELAY);
    }
    
    private void checkAuthAndNavigate() {
        if (auth.getCurrentUser() != null) {
            // User is logged in, check role and navigate to appropriate dashboard
            checkUserRoleAndNavigate();
        } else {
            // User is not logged in, go to login screen
            navigateToLogin();
        }
    }
    
    private void checkUserRoleAndNavigate() {
        String uid = auth.getCurrentUser().getUid();
        
        firestore.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Integer role = documentSnapshot.getLong("role").intValue();
                        
                        Intent intent;
                        if (role == 0) {
                            // Admin
                            intent = new Intent(SplashActivity.this, AdminDashboardActivity.class);
                        } else {
                            // User
                            intent = new Intent(SplashActivity.this, UserDashboardActivity.class);
                        }
                        
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        // User document doesn't exist, create default user
                        createDefaultUser(uid);
                    }
                })
                .addOnFailureListener(e -> {
                    // If there's an error, go to login screen
                    navigateToLogin();
                });
    }
    
    private void createDefaultUser(String uid) {
        String email = auth.getCurrentUser().getEmail();
        String name = auth.getCurrentUser().getDisplayName();
        if (name == null || name.isEmpty()) {
            name = email != null ? email.split("@")[0] : "User";
        }
        
        // Create user data map with only the fields we want to save to Firestore
        java.util.Map<String, Object> userData = com.holywordapp.utils.UserRoleUtils.createUserDataMap(uid, email, name);
        
        firestore.collection("users").document(uid)
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    Intent intent = new Intent(SplashActivity.this, UserDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    // If there's an error, go to login screen
                    navigateToLogin();
                });
    }
    
    private void navigateToLogin() {
        Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}