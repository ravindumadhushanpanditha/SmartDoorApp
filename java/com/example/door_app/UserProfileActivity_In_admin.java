package com.example.door_app;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UserProfileActivity_In_admin extends AppCompatActivity {
    private EditText editName, editEmail, editMobile, editwhatsapp;
    private TimePicker startTimePicker, endTimePicker;
    private Button saveButton;
    private String userId;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile_in_admin);

        // Initialize UI components
        editName = findViewById(R.id.user_name);
        editEmail = findViewById(R.id.user_email);
        editMobile = findViewById(R.id.M_number);
        startTimePicker = findViewById(R.id.start_time_picker);
        endTimePicker = findViewById(R.id.end_time_picker);
        saveButton = findViewById(R.id.save);
        editwhatsapp = findViewById(R.id.w_number);

        // Retrieve user ID passed from adminMainActivity
        userId = getIntent().getStringExtra("USER_ID");

        // Load and display user details from Firebase (assumed done via a method)
        loadUserDetails(userId);

        // Handle save button click
        saveButton.setOnClickListener(v -> saveUserDetails());
    }

    private void loadUserDetails(String userId) {
        // Get a reference to the user's data in Firebase
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Users").child(userId);

        // Add a ValueEventListener to retrieve data
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Retrieve user data from the snapshot
                    String name = dataSnapshot.child("name").getValue(String.class);
                    String email = dataSnapshot.child("email").getValue(String.class);
                    String mobile = dataSnapshot.child("number").getValue(String.class);
                    String w_number = dataSnapshot.child("number").getValue(String.class);
                    String startTime = dataSnapshot.child("startTime").getValue(String.class);
                    String endTime = dataSnapshot.child("endTime").getValue(String.class);

                    // Update the UI components with the retrieved data
                    editName.setText(name);
                    editEmail.setText(email);
                    editMobile.setText(mobile);
                    editwhatsapp.setText(w_number);

                    // Split startTime and endTime to get hours and minutes
                    if (startTime != null && startTime.contains(":")) {
                        String[] startParts = startTime.split(":");
                        startTimePicker.setHour(Integer.parseInt(startParts[0]));
                        startTimePicker.setMinute(Integer.parseInt(startParts[1]));
                    }

                    if (endTime != null && endTime.contains(":")) {
                        String[] endParts = endTime.split(":");
                        endTimePicker.setHour(Integer.parseInt(endParts[0]));
                        endTimePicker.setMinute(Integer.parseInt(endParts[1]));
                    }
                } else {
                    Toast.makeText(UserProfileActivity_In_admin.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(UserProfileActivity_In_admin.this, "Error loading user data: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    private void saveUserDetails() {
        String name = editName.getText().toString();
        String email = editEmail.getText().toString();
        String mobile = editMobile.getText().toString();
        String w_number = editwhatsapp.getText().toString();
        int startHour = startTimePicker.getHour();
        int startMinute = startTimePicker.getMinute();
        int endHour = endTimePicker.getHour();
        int endMinute = endTimePicker.getMinute();

        // Format start and end times as "HH:mm"
        String startTime = String.format("%02d:%02d", startHour, startMinute);
        String endTime = String.format("%02d:%02d", endHour, endMinute);

        // Save updated details back to Firebase
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Users").child(userId);
        reference.child("name").setValue(name);
        reference.child("email").setValue(email);
        reference.child("number").setValue(mobile);
        reference.child("w_number").setValue(w_number);
        reference.child("startTime").setValue(startTime);
        reference.child("endTime").setValue(endTime);

        Toast.makeText(this, "User details updated", Toast.LENGTH_SHORT).show();
        finish(); // Close the activity
    }
}
