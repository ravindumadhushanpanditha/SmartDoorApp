package com.example.door_app;

import android.bluetooth.BluetoothSocket;

import java.io.OutputStream;

public class BluetoothConnectionManager {
    private static BluetoothConnectionManager instance;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;

    private BluetoothConnectionManager() {
        // private constructor to prevent instantiation
    }

    public static synchronized BluetoothConnectionManager getInstance() {
        if (instance == null) {
            instance = new BluetoothConnectionManager();
        }
        return instance;
    }

    public BluetoothSocket getBluetoothSocket() {
        return bluetoothSocket;
    }

    public void setBluetoothSocket(BluetoothSocket bluetoothSocket) {
        this.bluetoothSocket = bluetoothSocket;
    }

    public OutputStream getOutputStream() {
        return outputStream;
    }

    public void setOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
    }
}