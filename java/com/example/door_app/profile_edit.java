package com.example.door_app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class profile_edit extends AppCompatActivity {
    private EditText usernameEditText, passwordEditText, numberEditText, whatsappNumberEditText, emailEditText;
    private Button saveButton;
    private String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_edit);

        // Get the userID from the Intent
        userID = getIntent().getStringExtra("userID");

        // Initialize views
        usernameEditText = findViewById(R.id.user_username);
        passwordEditText = findViewById(R.id.user_password);
        numberEditText = findViewById(R.id.user_number);
        whatsappNumberEditText = findViewById(R.id.user_whatsapp_number);
        emailEditText = findViewById(R.id.user_email);
        saveButton = findViewById(R.id.save_button);

        // Load and display user details from Firebase
        loadUserDetails();

        // Set up the save button click listener
        saveButton.setOnClickListener(v -> saveProfile());
    }

    private void loadUserDetails() {
        // Get a reference to the user's data in Firebase
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Users").child(userID);

        // Add a ValueEventListener to retrieve data
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Retrieve user data from the snapshot
                    String username = dataSnapshot.child("username").getValue(String.class);
                    String password = dataSnapshot.child("password").getValue(String.class);
                    String number = dataSnapshot.child("number").getValue(String.class);
                    String whatsappNumber = dataSnapshot.child("w_number").getValue(String.class);
                    String email = dataSnapshot.child("email").getValue(String.class);

                    // Update the UI components with the retrieved data
                    usernameEditText.setText(username);
                    passwordEditText.setText(password);
                    numberEditText.setText(number);
                    whatsappNumberEditText.setText(whatsappNumber);
                    emailEditText.setText(email);
                } else {
                    Toast.makeText(profile_edit.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(profile_edit.this, "Error loading user data: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveProfile() {
        String username = usernameEditText.getText().toString();
        String password = passwordEditText.getText().toString();
        String number = numberEditText.getText().toString();
        String whatsappNumber = whatsappNumberEditText.getText().toString();
        String email = emailEditText.getText().toString();

        // Validate inputs
        if (username.isEmpty() || password.isEmpty() || number.isEmpty() || whatsappNumber.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to Firebase
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(userID);
        databaseReference.child("username").setValue(username);
        databaseReference.child("password").setValue(password);
        databaseReference.child("number").setValue(number);
        databaseReference.child("w_number").setValue(whatsappNumber);
        databaseReference.child("email").setValue(email);

        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        finish(); // Close the activity
    }
}
