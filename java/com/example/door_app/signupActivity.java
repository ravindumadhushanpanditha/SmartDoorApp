package com.example.door_app;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class signupActivity extends AppCompatActivity {

    EditText UserId,signupusername,signuppassward;
    Button fbutton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        UserId = findViewById(R.id.userid);
        signupusername = findViewById(R.id.username);
        signuppassward = findViewById(R.id.passward);
        fbutton = findViewById(R.id.save_btn);

        fbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                FirebaseDatabase database = FirebaseDatabase.getInstance();
                DatabaseReference reference = database.getReference("Users");

                String userid = UserId.getText().toString();
                String username = signupusername.getText().toString();
                String passward = signuppassward.getText().toString();

                if (!userid.isEmpty()) {
                    // Create a map to update the username and password
                    reference.child(userid).child("username").setValue(username);
                    reference.child(userid).child("password").setValue(passward);

                    Toast.makeText(signupActivity.this, "User information updated", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(signupActivity.this, loginActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(signupActivity.this, "User ID is required", Toast.LENGTH_SHORT).show();
                }

            }
        });

    }
}