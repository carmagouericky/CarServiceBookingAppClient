package com.example.carservicebookingappclient;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ServiceHistoryActivity extends AppCompatActivity {

    private ListView serviceHistoryListView;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_history);

        serviceHistoryListView = findViewById(R.id.service_history_list_view);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadServiceHistory();
    }

    private void loadServiceHistory() {
        String userId = auth.getCurrentUser().getUid();

        db.collection("bookings")
                .whereEqualTo("customerId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<String> historyList = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        String serviceType = doc.getString("serviceType");

                        // Handle both naming patterns
                        String branch = doc.contains("garageBranch")
                                ? doc.getString("garageBranch")
                                : doc.getString("serviceCenter");

                        String date = doc.contains("preferredDate")
                                ? doc.getString("preferredDate")
                                : doc.getString("date");

                        String info = "Service: " + serviceType +
                                "\nBranch: " + (branch != null ? branch : "N/A") +
                                "\nDate: " + (date != null ? date : "N/A") +
                                "\nStatus: " + doc.getString("status");

                        historyList.add(info);
                    }

                    if (historyList.isEmpty()) {
                        historyList.add("No service history found.");
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            ServiceHistoryActivity.this,
                            android.R.layout.simple_list_item_1,
                            historyList
                    );
                    serviceHistoryListView.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load history: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}


