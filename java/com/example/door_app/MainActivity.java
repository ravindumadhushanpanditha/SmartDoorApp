package com.example.door_app;

import static androidx.fragment.app.FragmentManager.TAG;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothSocket;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseApp;

import java.io.IOException;
import java.io.OutputStream;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int SETTINGS_REQUEST = 1;

    // Declare the button variable without initialization
    Button bluetoothButton;
    Button btnOpen;
    Button btnClose;
    String userID;
    ImageView image_view;
    Button sharebtn;
    Button friend_key;

    private static final String TAG = "MainActivity";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);  // Ensure setContentView is called first

        // Set up the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize the button after setContentView has been called
        bluetoothButton = findViewById(R.id.btn_bluetooth_connect);
        sharebtn = findViewById(R.id.share);
        friend_key = findViewById(R.id.friend_key_btn);



        userID = getIntent().getStringExtra("userID");

        bluetoothButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BluetoothSettingsActivity.class);
            startActivity(intent);
        });
        sharebtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, key_sharing.class);
                intent.putExtra("userID", userID);
                startActivity(intent);
            }
        });

        friend_key.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, friend_key_main.class);
                startActivity(intent);
            }
        });

        // Set up the open close Button
        btnOpen = findViewById(R.id.open);
        btnClose = findViewById(R.id.close);
        image_view = findViewById(R.id.image_view);

        btnOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cleanUpExpiredKeys();// Clean up expired keys before performing door actions
                checkTimeAndOpenDoor('1');
            }
        });
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkTimeAndOpenDoor('0');

            }
        });

    }

    private void cleanUpExpiredKeys() {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users");

        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                long currentTime = System.currentTimeMillis();
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    Long tempKeyTimestamp = userSnapshot.child("tempKeyTimestamp").getValue(Long.class);

                    // Check if tempKeyTimestamp exists and is not null
                    if (tempKeyTimestamp != null && tempKeyTimestamp != 0) {
                        long elapsedTime = currentTime - tempKeyTimestamp;
                        if (elapsedTime >= 2*60 * 60 * 1000) { // 5 minutes in milliseconds
                            userSnapshot.getRef().child("tempKey").removeValue();
                            userSnapshot.getRef().child("tempKeyTimestamp").removeValue();
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Error cleaning up expired keys: " + error.getMessage());
            }
        });
    }



    private void checkTimeAndOpenDoor(char data) {
        // Get current time
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String currentTime = sdf.format(Calendar.getInstance().getTime());

        // Reference to the user's data in Firebase
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(userID);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String startTime = dataSnapshot.child("startTime").getValue(String.class);
                    String endTime = dataSnapshot.child("endTime").getValue(String.class);

                    // Check if current time is between startTime and endTime
                    if (isTimeWithinRange(currentTime, startTime, endTime)) {
                        if(data=='1'){
                            sendDataToBluetooth('1'); // Open door
                        }
                        if(data=='0'){
                            sendDataToBluetooth('0'); // Close door
                        }

                    } else {
                        Toast.makeText(getApplicationContext(), "Not allowed to open at this time", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e(TAG, "Failed to read user data", databaseError.toException());
            }
        });
    }
    private boolean isTimeWithinRange(String currentTime, String startTime, String endTime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            long current = sdf.parse(currentTime).getTime();
            long start = sdf.parse(startTime).getTime();
            long end = sdf.parse(endTime).getTime();

            return (current >= start && current <= end);
        } catch (Exception e) {
            Log.e(TAG, "Error parsing time", e);
            return false;
        }
    }

    private void sendDataToBluetooth(char data) {
        BluetoothSocket bluetoothSocket = BluetoothConnectionManager.getInstance().getBluetoothSocket();
        OutputStream outputStream = BluetoothConnectionManager.getInstance().getOutputStream();

        if (bluetoothSocket != null && outputStream != null) {
            if(data == '1'){
                image_view.setImageDrawable(getResources().getDrawable(
                        R.drawable.image_open
                ));
            }
            if(data == '0'){
                image_view.setImageDrawable(getResources().getDrawable(
                        R.drawable.image_close
                ));
            }
            try {
                outputStream.write(data);
                Toast.makeText(getApplicationContext(), "Sent: " + data, Toast.LENGTH_SHORT).show();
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.item1) {
            // Navigate to SettingsActivity
            Intent intent = new Intent(MainActivity.this, loginActivity.class);
            startActivityForResult(intent, SETTINGS_REQUEST);
            return true;
        } else if (id == R.id.item2) {
            // Navigate to AboutActivity
            Intent intent = new Intent(MainActivity.this, about_App.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.item3) {
            // Navigate to ProfileActivity
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            intent.putExtra("userID", userID);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
