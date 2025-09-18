package com.example.door_app;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BluetoothSettingsActivity extends AppCompatActivity {
    private BluetoothAdapter bluetoothAdapter;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private ArrayAdapter<String> deviceListAdapter;
    private ArrayList<String> deviceList = new ArrayList<>();
    private HashSet<String> deviceAddresses = new HashSet<>(); // To avoid duplicates
    private BluetoothSocket bluetoothSocket = null;
    private OutputStream outputStream = null;
    private BluetoothDevice selectedDevice = null;
    private static final UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final String TAG = "BluetoothSettingsActivity";
    ImageView image_view;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth_settings);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();


        Button turnOnButton = findViewById(R.id.btn_turn_on);
        Button searchButton = findViewById(R.id.btn_search);
        ListView deviceListView = findViewById(R.id.device_list);
        image_view = findViewById(R.id.bluetooth_image);

        deviceListAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, deviceList);
        deviceListView.setAdapter(deviceListAdapter);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!hasBluetoothPermissions()) {
                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_ADVERTISE
                }, PERMISSION_REQUEST_CODE);
            } else {
                initializeBluetoothFunctions();
            }
        } else {
            initializeBluetoothFunctions();
        }

        if (bluetoothAdapter != null && !bluetoothAdapter.isEnabled()){
            image_view.setImageDrawable(getResources().getDrawable(
                    R.drawable.blu_off
            ));
        }else {
            image_view.setImageDrawable(getResources().getDrawable(
                    R.drawable.blu_on
            ));
        }

        turnOnButton.setOnClickListener(v -> turnOnBluetooth());
        searchButton.setOnClickListener(v -> discoverDevices());

        deviceListView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = deviceList.get(position);
            String deviceAddress = selectedItem.split("\n")[1]; // Extract address from the selected item
            selectedDevice = bluetoothAdapter.getRemoteDevice(deviceAddress);

            // Attempt to connect to the selected device
            connectToDevice(selectedDevice);
        });
    }

    private void initializeBluetoothFunctions() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        // Register for broadcasts when a device is discovered
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        registerReceiver(receiver, filter);

        // Register for broadcasts when discovery has finished
        filter = new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        registerReceiver(receiver, filter);
    }

    private void turnOnBluetooth() {
        if (checkBluetoothPermissions()) {
            try {
                if (bluetoothAdapter != null && !bluetoothAdapter.isEnabled()) {
                    Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                    startActivityForResult(enableBtIntent, 1);
                    image_view.setImageDrawable(getResources().getDrawable(
                            R.drawable.blu_on
                    ));
                } else {
                    Toast.makeText(this, "Bluetooth is already on", Toast.LENGTH_SHORT).show();
                }
            } catch (SecurityException e) {
                handlePermissionDenied();
            }
        }
    }
    private void discoverDevices() {
        if (checkBluetoothPermissions()) {
            try {
                if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
                    Log.d(TAG, "Starting device discovery...");

                    deviceList.clear();  // Clear previous list of devices
                    deviceAddresses.clear(); // Clear previous device addresses

                    // Get paired devices and add them to the list
                    Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
                    if (pairedDevices != null && !pairedDevices.isEmpty()) {
                        for (BluetoothDevice device : pairedDevices) {
                            String deviceName = device.getName();
                            String deviceAddress = device.getAddress();
                            deviceList.add("Paired: " + deviceName + "\n" + deviceAddress);
                            deviceAddresses.add(deviceAddress); // Add to the set to avoid duplicates
                        }
                    }

                    deviceListAdapter.notifyDataSetChanged();

                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN)
                            == PackageManager.PERMISSION_GRANTED) {
                        if (bluetoothAdapter.isDiscovering()) {
                            bluetoothAdapter.cancelDiscovery();
                            Log.d(TAG, "Canceled previous discovery...");
                        }

                        bluetoothAdapter.startDiscovery();  // Start discovery process
                        Log.d(TAG, "Discovery started...");
                        Toast.makeText(this, "Discovering devices...", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.d(TAG, "Requesting BLUETOOTH_SCAN permission...");
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.BLUETOOTH_SCAN},
                                PERMISSION_REQUEST_CODE);
                    }
                } else {
                    Toast.makeText(this, "Please turn on Bluetooth first", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Bluetooth is off.");
                }
            } catch (SecurityException e) {
                Log.e(TAG, "SecurityException: " + e.getMessage());
                handlePermissionDenied();
            }
        }
    }

    private void connectToDevice(BluetoothDevice device) {
        new Thread(() -> {
            try {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                Log.d(TAG, "Attempting to connect to " + device.getName() + " at " + device.getAddress());
                BluetoothSocket socket = device.createRfcommSocketToServiceRecord(MY_UUID);
                socket.connect();
                OutputStream outputStream = socket.getOutputStream();

                // Store the socket and output stream in the singleton
                BluetoothConnectionManager.getInstance().setBluetoothSocket(socket);
                BluetoothConnectionManager.getInstance().setOutputStream(outputStream);

                runOnUiThread(() -> Toast.makeText(this, "Connected to " + device.getName(), Toast.LENGTH_SHORT).show());
            } catch (IOException e) {
                handleBluetoothError(e);
                Log.e(TAG, "Error connecting to device: " + e.getMessage());
            }
        }).start();
    }

    private boolean checkBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return hasBluetoothPermissions();
        }
        return true;
    }

    private boolean hasBluetoothPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED;
    }

    private void handlePermissionDenied() {
        Toast.makeText(this, "Bluetooth permissions are required to perform this action", Toast.LENGTH_SHORT).show();
    }

    private void handleBluetoothError(IOException e) {
        Log.e(TAG, "Bluetooth error: " + e.getMessage(), e);
        Toast.makeText(this, "Bluetooth error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        closeConnection();
    }

    private void closeConnection() {
        try {
            if (outputStream != null) {
                outputStream.close();
                outputStream = null;
            }
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
                bluetoothSocket = null;
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to close connection: " + e.getMessage(), e);
        }
    }

    // Create a BroadcastReceiver for ACTION_FOUND and ACTION_DISCOVERY_FINISHED
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && !deviceAddresses.contains(device.getAddress())) {
                    deviceAddresses.add(device.getAddress());
                    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                        // Handle the missing permission here
                        return;
                    }
                    deviceList.add("Available: " + device.getName() + "\n" + device.getAddress());
                    deviceListAdapter.notifyDataSetChanged();
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                Toast.makeText(context, "Discovery finished", Toast.LENGTH_SHORT).show();
            }
        }
    };


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiver != null) {
            unregisterReceiver(receiver);
        }
        closeConnection();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initializeBluetoothFunctions();
            } else {
                handlePermissionDenied();
            }
        }
    }
}