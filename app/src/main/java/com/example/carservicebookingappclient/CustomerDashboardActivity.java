package com.example.carservicebookingappclient;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.carservicebookingappclient.databinding.ActivityCustomerDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class CustomerDashboardActivity extends AppCompatActivity {

    private ActivityCustomerDashboardBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        // Display user's name or email
        if (user != null) {
            String name = user.getDisplayName() != null ? user.getDisplayName() : user.getEmail();
            binding.welcomeTextView.setText("Welcome, " + name);
        }

        // Navigate to BookServiceFragment inside fragment_container
        binding.btnBookService.setOnClickListener(v -> {
            loadFragment(new BookServiceFragment());
        });

        // Navigate to ServiceHistoryActivity
        binding.btnServiceHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, ServiceHistoryActivity.class));
        });

        // Logout
        binding.btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity2.class));
            finish();
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null); //  allows back navigation
        transaction.commit();
    }
}
