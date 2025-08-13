package com.holywordapp.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.holywordapp.R;
import com.holywordapp.auth.LoginActivity;
import com.holywordapp.BibleActivity;
import com.holywordapp.AudioBibleActivity;
import com.holywordapp.fragments.PersonalDevotionalFragment;
import com.holywordapp.fragments.BibleStudyToolsFragment;
import com.holywordapp.fragments.WorshipMusicFragment;
import com.holywordapp.fragments.SermonsTeachingsFragment;
import com.holywordapp.fragments.CommunityChurchFragment;

public class UserDashboardActivity extends AppCompatActivity {

    private MaterialButton logoutButton;
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();

        // Initialize views
        initViews();
        setupListeners();
        
        // Set default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new PersonalDevotionalFragment())
                    .commit();
        }
    }

    private void initViews() {
        logoutButton = findViewById(R.id.logout_button);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    private void setupListeners() {
        logoutButton.setOnClickListener(v -> showLogoutConfirmation());
        
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            
            int itemId = item.getItemId();
            if (itemId == R.id.nav_personal_devotional) {
                selectedFragment = new PersonalDevotionalFragment();
            } else if (itemId == R.id.nav_bible_study_tools) {
                selectedFragment = new BibleStudyToolsFragment();
            } else if (itemId == R.id.nav_worship_music) {
                selectedFragment = new WorshipMusicFragment();
            } else if (itemId == R.id.nav_sermons_teachings) {
                selectedFragment = new SermonsTeachingsFragment();
            } else if (itemId == R.id.nav_community_church) {
                selectedFragment = new CommunityChurchFragment();
            }
            
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            
            return false;
        });
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> performLogout())
                .setNegativeButton("No", null)
                .show();
    }

    private void performLogout() {
        // Sign out from Firebase Auth
        auth.signOut();
        
        // Show logout message
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        // Navigate to login screen
        Intent intent = new Intent(UserDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
} 