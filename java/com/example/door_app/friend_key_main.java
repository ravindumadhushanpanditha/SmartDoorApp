package com.example.door_app;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class friend_key_main extends AppCompatActivity {

    private static final String TAG = "friend_key_main";
    private EditText editTextKey;
    private Button btnOpen, btnClose;
    private ImageView doorStatusImage, bluetooth_image;
    private DatabaseReference usersRef;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friend_key_main);

        editTextKey = findViewById(R.id.edit_text);
        btnOpen = findViewById(R.id.button_open);
        btnClose = findViewById(R.id.button_close);
        doorStatusImage = findViewById(R.id.door_status_image);
        bluetooth_image = findViewById(R.id.bluetooth_icon);


        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        btnOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndOperateDoor('1'); // Open door
            }
        });

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndOperateDoor('0'); // Close door
            }
        });
        bluetooth_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(friend_key_main.this, BluetoothSettingsActivity.class);
                startActivity(intent);
            }
        });
    }

    private void validateAndOperateDoor(char action) {
        String enteredKey = editTextKey.getText().toString();

        if (enteredKey.isEmpty()) {
            Toast.makeText(this, "Please enter a key.", Toast.LENGTH_SHORT).show();
            return;
        }

        usersRef.orderByChild("tempKey").equalTo(enteredKey).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        Long tempKeyTimestamp = userSnapshot.child("tempKeyTimestamp").getValue(Long.class);
                        String startTime = userSnapshot.child("startTime").getValue(String.class);
                        String endTime = userSnapshot.child("endTime").getValue(String.class);

                        if (tempKeyTimestamp != null && isKeyValid(tempKeyTimestamp)) {
                            if (isCurrentTimeWithinRange(startTime, endTime)) {
                                operateDoor(action); // Valid key and time, operate the door
                            } else {
                                Toast.makeText(friend_key_main.this, "Operation not allowed at this time.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(friend_key_main.this, "Key expired or invalid.", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    Toast.makeText(friend_key_main.this, "Invalid key.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Failed to validate key", databaseError.toException());
            }
        });
    }

    private boolean isKeyValid(long tempKeyTimestamp) {
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - tempKeyTimestamp;

        // Key is valid for 2 hours
        return elapsedTime <= 2 * 60 * 60 * 1000;
    }

    private boolean isCurrentTimeWithinRange(String startTime, String endTime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            long current = sdf.parse(sdf.format(Calendar.getInstance().getTime())).getTime();
            long start = sdf.parse(startTime).getTime();
            long end = sdf.parse(endTime).getTime();

            return (current >= start && current <= end);
        } catch (Exception e) {
            Log.e(TAG, "Error parsing time", e);
            return false;
        }
    }

    private void operateDoor(char action) {
        if (action == '1') {
            sendDataToBluetooth('1');
        } else if (action == '0') {
            sendDataToBluetooth('0');
        }

        // You can add Bluetooth communication here to send the command
    }
    private void sendDataToBluetooth(char data) {
        BluetoothSocket bluetoothSocket = BluetoothConnectionManager.getInstance().getBluetoothSocket();
        OutputStream outputStream = BluetoothConnectionManager.getInstance().getOutputStream();

        if (bluetoothSocket != null && outputStream != null) {
            if(data == '1'){
                Toast.makeText(this, "Door opened", Toast.LENGTH_SHORT).show();
                doorStatusImage.setImageDrawable(getResources().getDrawable(
                        R.drawable.image_open
                ));
            }
            if(data == '0'){
                Toast.makeText(this, "Door closed", Toast.LENGTH_SHORT).show();
                doorStatusImage.setImageDrawable(getResources().getDrawable(
                        R.drawable.image_close
                ));
            }
            try {
                outputStream.write(data);

            } catch (IOException e) {
                Log.e(TAG, "Error sending data: " + e.getMessage());
                Toast.makeText(getApplicationContext(), "Failed to send data", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getApplicationContext(), "Bluetooth not connected", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        return true;
    }
}
