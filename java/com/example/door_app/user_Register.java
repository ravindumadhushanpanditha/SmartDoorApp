package com.example.door_app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Random;

public class user_Register extends AppCompatActivity {
    EditText u_name,u_email,u_number,whatsapp_num;
    String randomNumberStr;
    Button s_button,OTP_btn;
    private static final int SMS_PERMISSION_CODE = 123;
    TimePicker start_time_picker, end_time_picker;
    DatabaseReference reference;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_register);

        u_name = findViewById(R.id.user_name);
        u_email = findViewById(R.id.user_email);
        u_number = findViewById(R.id.M_number);
        OTP_btn = findViewById(R.id.otp_btn);
        whatsapp_num = findViewById(R.id.whatsapp_num);
        start_time_picker = findViewById(R.id.start_time_picker);
        end_time_picker = findViewById(R.id.end_time_picker);
        s_button = findViewById(R.id.save);

        // Initialize Firebase reference
        reference = FirebaseDatabase.getInstance().getReference("Users");

        // Check if permission is granted
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        }

        OTP_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendSmsMessage();
            }
        });

        s_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (validateInputs()) {
                    checkAndSaveUser();
                    Intent intent = new Intent(user_Register.this, adminMainActivity.class);
                    startActivity(intent);
                }
            }
        });
    }

    private boolean validateInputs() {
        String name = u_name.getText().toString().trim();
        String email = u_email.getText().toString().trim();
        String number = u_number.getText().toString().trim();
        String w_number = whatsapp_num.getText().toString().trim();


        if (name.isEmpty()) {
            u_name.setError("Name is required");
            u_name.requestFocus();
            return false;
        }

        if (email.isEmpty()) {
            u_email.setError("Email is required");
            u_email.requestFocus();
            return false;
        }

        if (number.isEmpty()) {
            u_number.setError("Mobile number is required");
            u_number.requestFocus();
            return false;
        }

        if (w_number.isEmpty()) {
            whatsapp_num.setError("WhatsApp number is required");
            whatsapp_num.requestFocus();
            return false;
        }

        return true;
    }
    private String getTimeString(TimePicker timePicker) {
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        return String.format("%02d:%02d", hour, minute);
    }
    private void sendSmsMessage() {

        String phoneNumber = u_number.getText().toString(); // Replace with your phone number

        // Generate a random number between 100 and 1000
        int randomNumber = new Random().nextInt(9000) + 1000;
        randomNumberStr = String.valueOf(randomNumber);


        // Create the message including the random number
        String message = "Your OTP Number is: " + randomNumber;

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Toast.makeText(getApplicationContext(), "SMS sent successfully!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), "SMS failed, please try again later!", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void checkAndSaveUser() {
        // Check if the random number already exists
        reference.child(randomNumberStr).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // If user ID already exists, prompt to resend OTP
                    Toast.makeText(user_Register.this, "User ID already exists, please send OTP again.", Toast.LENGTH_LONG).show();
                } else {
                    // Save the new user data
                    saveUserData();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(user_Register.this, "Error checking user ID: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveUserData() {
        String name = u_name.getText().toString();
        String email = u_email.getText().toString();
        String number = u_number.getText().toString();
        String whatsapp_number = whatsapp_num.getText().toString();
        String startTime = getTimeString(start_time_picker);
        String endTime = getTimeString(end_time_picker);

        Register_Helper registerHelper = new Register_Helper(name, email, number, randomNumberStr,whatsapp_number, startTime, endTime);
        reference.child(randomNumberStr).setValue(registerHelper);

        Toast.makeText(user_Register.this, "User registered successfully!", Toast.LENGTH_SHORT).show();
    }
}