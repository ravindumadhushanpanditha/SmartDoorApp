package com.example.door_app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.door_app.R;
import com.example.door_app.Register_Helper;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class adminMainActivity extends AppCompatActivity {
    ExtendedFloatingActionButton floatbutton;
    ListView listView;
    ArrayList<Register_Helper> userList;
    UserAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        floatbutton = findViewById(R.id.float_button);
        listView = findViewById(R.id.listView);
        userList = new ArrayList<>();

        floatbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(adminMainActivity.this, user_Register.class);
                startActivity(intent);
            }
        });

        adapter = new UserAdapter();
        listView.setAdapter(adapter);
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("Users");

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                userList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Register_Helper user = snapshot.getValue(Register_Helper.class);
                    if (user != null && !"admin".equals(user.getName())) {
                        userList.add(user);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    class UserAdapter extends ArrayAdapter<Register_Helper> {
        public UserAdapter() {
            super(adminMainActivity.this, R.layout.user_list, userList);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.user_list, parent, false);
            }

            Register_Helper user = userList.get(position);

            TextView nameTextView = convertView.findViewById(R.id.user_name);
            TextView emailTextView = convertView.findViewById(R.id.user_email);
            TextView startTimeTextView = convertView.findViewById(R.id.start_time);
            TextView endTimeTextView = convertView.findViewById(R.id.end_time);
            Button editButton = convertView.findViewById(R.id.edit_button);
            Button deleteButton = convertView.findViewById(R.id.delete_button);

            nameTextView.setText(user.getName());
            emailTextView.setText(user.getEmail());
            startTimeTextView.setText(user.getStartTime());
            endTimeTextView.setText(user.getEndTime());

            editButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(adminMainActivity.this, UserProfileActivity_In_admin.class);
                    intent.putExtra("USER_ID", userList.get(position).getUserID());
                    startActivity(intent);// Handle edit action
                }
            });

            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Create an AlertDialog
                    new AlertDialog.Builder(adminMainActivity.this)
                            .setTitle("Delete Confirmation")
                            .setMessage("Are you sure you want to delete this user?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                // User confirmed the deletion
                                DatabaseReference reference = FirebaseDatabase.getInstance().getReference().child("Users").child(user.getUserID());
                                reference.removeValue(); // Delete the user from Firebase
                                userList.remove(position); // Remove the user from the list
                                notifyDataSetChanged(); // Notify the adapter that the data set has changed
                                Toast.makeText(adminMainActivity.this, "User deleted", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("No", (dialog, which) -> {
                                // User canceled the deletion
                                dialog.dismiss();
                            })
                            .show();
                }
            });

            return convertView;
        }
    }
}
