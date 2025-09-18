package com.example.door_app;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class key_sharing extends AppCompatActivity {

    ListView listView;
    ArrayList<HelperClass> userList;
    UserAdapter adapter;
    DatabaseReference databaseReference;
    RadioGroup radioGroup;
    Handler handler;
    Runnable runnable;
    RadioButton whatsappBtn, smsBtn;
    boolean isWhatsAppSelected = false;
    String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_key_sharing);

        listView = findViewById(R.id.list_View);
        radioGroup = findViewById(R.id.radio_group);
        whatsappBtn = findViewById(R.id.whatsapp_btn);
        smsBtn = findViewById(R.id.SMSbtn);
        userList = new ArrayList<>();
        ImageView shareImage = findViewById(R.id.share_image);

        currentUserId = getIntent().getStringExtra("userID");

        // Firebase reference
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");

        // Fetch data from Firebase
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    try {
                        HelperClass user = dataSnapshot.getValue(HelperClass.class);
                        // Filter out the current user and the admin
                        if (user != null && !"admin".equals(user.getName()) && !user.getUserID().equals(currentUserId)) {
                            userList.add(user);
                        }
                    } catch (Exception e) {
                        Log.e("FirebaseError", "Error deserializing data", e);
                    }
                }
                adapter = new UserAdapter(key_sharing.this, userList, isWhatsAppSelected);
                listView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(key_sharing.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // RadioGroup listener to update the list based on selection
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            isWhatsAppSelected = checkedId == R.id.whatsapp_btn;
            if (adapter != null) {
                adapter.setWhatsAppSelected(isWhatsAppSelected);
                adapter.notifyDataSetChanged();
            }
        });
        int[] images = {R.drawable.sms, R.drawable.whatsapp_icon}; // Image resources
        handler = new Handler();
        runnable = new Runnable() {
            int index = 0;

            @Override
            public void run() {
                // Change the image
                shareImage.setImageResource(images[index]);
                // Update index to point to the next image
                index = (index + 1) % images.length;
                // Schedule the runnable to run again after 1 second
                handler.postDelayed(this, 1000);
            }
        };

// Start the image switching
        handler.post(runnable);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable);
    }

    // Inner class UserAdapter
    class UserAdapter extends ArrayAdapter<HelperClass> {

        private boolean isWhatsAppSelected;

        public UserAdapter(Context context, ArrayList<HelperClass> users, boolean isWhatsAppSelected) {
            super(context, 0, users);
            this.isWhatsAppSelected = isWhatsAppSelected;
        }

        public void setWhatsAppSelected(boolean isWhatsAppSelected) {
            this.isWhatsAppSelected = isWhatsAppSelected;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            // Get the data item for this position
            HelperClass user = getItem(position);

            // Check if an existing view is being reused, otherwise inflate the view
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.share_list, parent, false);
            }

            // Lookup view for data population
            TextView nameTextView = convertView.findViewById(R.id.user_name);
            TextView numberTextView = convertView.findViewById(R.id.user_number);
            Button shareButton = convertView.findViewById(R.id.share_button);

            // Populate the data into the template view using the data object
            nameTextView.setText(user.getName());

            // Display the correct number based on the selected RadioButton
            String selectedNumber = isWhatsAppSelected ? user.getW_number() : user.getNumber();
            numberTextView.setText(selectedNumber);

            // Set click listener for the share button
            shareButton.setOnClickListener(v -> {
                // Generate and save the temporary key, then handle sharing
                generateAndSaveTempKey(user.getUserID(), selectedNumber);
            });

            // Return the completed view to render on screen
            return convertView;
        }

        private void generateAndSaveTempKey(String sharedUserId, String selectedNumber) {
            // Generate a random four-digit number
            int min = 1000;
            int max = 9999;
            int randomKey = new Random().nextInt((max - min) + 1) + min;

            // Convert the randomKey to a String
            String tempKeyString = String.valueOf(randomKey);

            // Reference to Firebase 'Users' node
            DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users");

            // Query to check if the tempKeyString already exists in the database
            usersRef.orderByChild("tempKey").equalTo(tempKeyString).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        // If the key already exists, generate a new one
                        generateAndSaveTempKey(sharedUserId, selectedNumber);
                    } else {
                        // If the key is unique, save it to the current user's database location
                        saveTempKeyToFirebase(currentUserId, selectedNumber, tempKeyString);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Toast.makeText(getContext(), "Error checking key uniqueness.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void saveTempKeyToFirebase(String userId, String selectedNumber, String tempKeyString) {
            // Get current timestamp
            long timestamp = System.currentTimeMillis();

            // Reference to the specific user's node in Firebase
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);

            // Create a map to store the key and timestamp
            Map<String, Object> updates = new HashMap<>();
            updates.put("tempKey", tempKeyString);  // Save tempKey as a String
            updates.put("tempKeyTimestamp", timestamp);

            // Update the Firebase database with the new key
            userRef.updateChildren(updates).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(getContext(), "Temporary key saved successfully!", Toast.LENGTH_SHORT).show();
                    sendKeyMessage(tempKeyString, selectedNumber);
                } else {
                    Toast.makeText(getContext(), "Failed to save key.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void sendKeyMessage(String tempKeyString, String selectedNumber) {
            String message = "The key is " + tempKeyString;

            // Modify selectedNumber: remove leading 0 and add country code
            String modifiedNumber = selectedNumber;
            if (selectedNumber.startsWith("0")) {
                modifiedNumber = selectedNumber.substring(1);  // Remove the leading 0
            }
            String countryCode = "+94";  // Replace with your actual country code
            modifiedNumber = countryCode + modifiedNumber;

            // Handle share button click, e.g., share via WhatsApp or SMS
            if (isWhatsAppSelected) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                String uri = "whatsapp://send?phone=" + modifiedNumber + "&text=" + Uri.encode(message);
                intent.setData(Uri.parse(uri));
                try {
                    getContext().startActivity(intent);
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(getContext(), "WhatsApp not installed.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Send message via SMS
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("sms:" + modifiedNumber)); // No country code needed for SMS
                intent.putExtra("sms_body", message);
                try {
                    getContext().startActivity(intent);
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(getContext(), "SMS app not available.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}
