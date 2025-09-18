package com.example.door_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextClock;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar; // Use the correct Toolbar here
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {
    TextView profileName, profileEmail, profileUsername, profilePassword;
    TextView titleName, titleUsername;
    String userID;
    Button edit_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);



        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        profileUsername = findViewById(R.id.profileUsername);
        profilePassword = findViewById(R.id.profilePassword);
        titleName = findViewById(R.id.titleName);
        titleUsername = findViewById(R.id.titleUsername);
        edit_btn = findViewById(R.id.editProfileButton);

        userID = getIntent().getStringExtra("userID");

        loadUserData(userID);

        edit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, profile_edit.class);
                intent.putExtra("userID", userID);
                startActivity(intent);
            }
        });

    }

    private void loadUserData(String userID) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(userID);

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String nameuser = dataSnapshot.child("name").getValue(String.class);
                    String emailuser = dataSnapshot.child("email").getValue(String.class);
                    String usernameuser = dataSnapshot.child("username").getValue(String.class);
                    String passworduser = dataSnapshot.child("password").getValue(String.class);

                    titleName.setText(nameuser != null ? nameuser : "No Name");
                    titleUsername.setText(usernameuser != null ? usernameuser : "No Username");
                    profileName.setText(nameuser != null ? nameuser : "No Name");
                    profileEmail.setText(emailuser != null ? emailuser : "No Email");
                    profileUsername.setText(usernameuser != null ? usernameuser : "No Username");
                    profilePassword.setText(passworduser != null ? "********" : "********");
                } else {
                    Log.d("ProfileActivity", "DataSnapshot does not exist.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ProfileActivity", "Database error: " + error.getMessage());
            }
        });
    }
}
