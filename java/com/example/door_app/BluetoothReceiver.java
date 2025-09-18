package com.example.door_app;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.ArrayAdapter;

import java.util.List;

public class BluetoothReceiver extends BroadcastReceiver {

    private final List<BluetoothDevice> discoveredDevices;
    private final ArrayAdapter<BluetoothDevice> adapter;

    public BluetoothReceiver(List<BluetoothDevice> discoveredDevices, ArrayAdapter<BluetoothDevice> adapter) {
        this.discoveredDevices = discoveredDevices;
        this.adapter = adapter;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (BluetoothDevice.ACTION_FOUND.equals(action)) {
            // Discovery has found a device
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device != null) {
                // Add the device to the list and notify the adapter
                if (!discoveredDevices.contains(device)) {
                    discoveredDevices.add(device);
                    adapter.notifyDataSetChanged();
                }
            }
        }
    }
}