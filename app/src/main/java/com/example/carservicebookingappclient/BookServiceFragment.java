package com.example.carservicebookingappclient;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class BookServiceFragment extends Fragment {

    private Spinner spinnerBranch;
    private EditText inputServiceType, inputDate;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_book_service, container, false);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        spinnerBranch = view.findViewById(R.id.spinnerBranch);
        inputServiceType = view.findViewById(R.id.service_type);
        inputDate = view.findViewById(R.id.service_date);

        // Setup spinner with branches
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.branches_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBranch.setAdapter(adapter);

        // Open date picker on click
        inputDate.setFocusable(false);
        inputDate.setOnClickListener(v -> showDatePicker());

        // Handle booking
        view.findViewById(R.id.btn_book).setOnClickListener(v -> bookAppointment());

        return view;
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = selectedDay + "-" + (selectedMonth + 1) + "-" + selectedYear;
                    inputDate.setText(selectedDate);
                },
                year, month, day);
        dialog.show();
    }

    private void bookAppointment() {
        String branch = spinnerBranch.getSelectedItem().toString();
        String serviceType = inputServiceType.getText().toString().trim();
        String date = inputDate.getText().toString().trim();

        if (TextUtils.isEmpty(serviceType) || TextUtils.isEmpty(date)) {
            Toast.makeText(getContext(), "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "You must be logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        String customerName = user.getDisplayName() != null ? user.getDisplayName() : "Client";

        Map<String, Object> booking = new HashMap<>();
        booking.put("serviceCenter", branch);
        booking.put("serviceType", serviceType);
        booking.put("date", date);
        booking.put("customerId", user.getUid());
        booking.put("customerName", customerName);
        booking.put("status", "pending");

        db.collection("bookings").add(booking)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(getContext(), "Appointment booked successfully!", Toast.LENGTH_SHORT).show();
                        spinnerBranch.setSelection(0);
                        inputServiceType.setText("");
                        inputDate.setText("");
                    } else {
                        Toast.makeText(getContext(), "Booking failed: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
