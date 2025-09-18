package com.example.door_app;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class loginActivity extends AppCompatActivity {
    EditText loginUsername, loginpassward;
    Button loginButton;
    TextView signupredirectText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);


        loginUsername = findViewById(R.id.login_username);
        loginpassward = findViewById(R.id.loging_passward);
        signupredirectText = findViewById(R.id.signupRedirectText);
        loginButton = findViewById(R.id.login_button);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validateUsername()|!validatepassward()){

                }else {
                    checkUser();
                }
            }
        });

        signupredirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(loginActivity.this, signupActivity.class);
                startActivity(intent);
            }
        });
    }

    private void setTextViewDrawableWithText(TextView textView, int drawableId, String text) {
        Drawable img = getResources().getDrawable(drawableId);
        int iconSize = (int) (textView.getTextSize() * 1.5); // Adjust this multiplier to change icon size
        img.setBounds(0, 0, iconSize, iconSize);

        SpannableStringBuilder builder = new SpannableStringBuilder();
        builder.append(" ").append(text); // Add a space to avoid overlapping text and drawable
        builder.setSpan(new ImageSpan(img, ImageSpan.ALIGN_BOTTOM), 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        textView.setText(builder);
    }

    public Boolean validateUsername(){
        String val = loginUsername.getText().toString();
        if(val.isEmpty()){
            loginUsername.setError("Username cannot be empty");
            return false;
        }else {
            loginUsername.setError(null);
            return true;
        }
    }
    public Boolean validatepassward(){
        String val = loginpassward.getText().toString();
        if(val.isEmpty()){
            loginpassward.setError("passward cannot be empty");
            return false;
        }else {
            loginpassward.setError(null);
            return true;
        }
    }
    public void checkUser(){
        String userUsername = loginUsername.getText().toString().trim();
        String userpassward = loginpassward.getText().toString().trim();

        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Users");
        Query checkUserDatabase = reference.orderByChild("username").equalTo(userUsername);

        checkUserDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()){
                    loginUsername.setError(null);
                    DataSnapshot userSnapshot = snapshot.getChildren().iterator().next(); // Get the first user

                    // Retrieve user data
                    String userID = userSnapshot.child("userID").getValue(String.class); // Retrieve the userID
                    String passwordFromDB = userSnapshot.child("password").getValue(String.class);
                    if (Objects.equals("adminadmin", userUsername)) {
                        if (Objects.equals(passwordFromDB, userpassward)){
                            loginUsername.setError(null);
                            Intent intent = new Intent(loginActivity.this, adminMainActivity.class);
                            startActivity(intent);
                        }else {
                            loginpassward.setError("Invalid passward");
                            loginpassward.requestFocus();
                        }
                    }else {
                        if (Objects.equals(passwordFromDB, userpassward)){
                            loginUsername.setError(null);
                            Intent intent = new Intent(loginActivity.this, MainActivity.class);
                            intent.putExtra("userID", userID);
                            startActivity(intent);
                        }else {
                            loginpassward.setError("Invalid passward");
                            loginpassward.requestFocus();
                        }
                    }

                }else {
                    loginUsername.setError("User does not exist");
                    loginUsername.requestFocus();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}