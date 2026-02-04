package com.example.carservicebookingappclient;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ServiceBookingFragment extends Fragment {

    private Spinner serviceTypeSpinner, garageBranchSpinner;
    private EditText carModelEditText, preferredDateEditText;
    private Button btnBookService;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_service_booking, container, false);

        // Initialize views
        serviceTypeSpinner = view.findViewById(R.id.service_type_spinner);
        garageBranchSpinner = view.findViewById(R.id.garage_branch_spinner);
        carModelEditText = view.findViewById(R.id.car_model_edit_text);
        preferredDateEditText = view.findViewById(R.id.preferred_date_edit_text);
        btnBookService = view.findViewById(R.id.btn_book_service);

        // Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Set up spinners
        ArrayAdapter<CharSequence> serviceAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.service_types_array, android.R.layout.simple_spinner_item);
        serviceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        serviceTypeSpinner.setAdapter(serviceAdapter);

        ArrayAdapter<CharSequence> branchAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.garage_branches_array, android.R.layout.simple_spinner_item);
        branchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        garageBranchSpinner.setAdapter(branchAdapter);

        // Booking action
        btnBookService.setOnClickListener(v -> placeBooking());

        return view;
    }

    private void placeBooking() {
        String serviceType = serviceTypeSpinner.getSelectedItem().toString().trim();
        String garageBranch = garageBranchSpinner.getSelectedItem().toString().trim();
        String carModel = carModelEditText.getText().toString().trim();
        String preferredDate = preferredDateEditText.getText().toString().trim();

        if (TextUtils.isEmpty(carModel) || TextUtils.isEmpty(preferredDate)) {
            Toast.makeText(getContext(), "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> booking = new HashMap<>();
        booking.put("serviceType", serviceType);
        booking.put("garageBranch", garageBranch);
        booking.put("carModel", carModel);
        booking.put("preferredDate", preferredDate);
        booking.put("customerId", auth.getCurrentUser().getUid());
        booking.put("status", "Pending");

        db.collection("bookings").add(booking)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(getContext(), "Booking successful!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Booking failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
