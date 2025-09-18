package com.example.door_app;

import android.widget.TimePicker;

public class Register_Helper {
    String Name;
    String Email;
    String Number,W_number;
    String UserID;
    String StartTime;
    String EndTime;


    public Register_Helper() {
        // Default constructor required for calls to DataSnapshot.getValue(Register_Helper)
    }

    public Register_Helper(String name, String email, String number, String otp,String w_number, String startTime, String endTime) {
        Name = name;
        Email = email;
        Number = number;
        W_number = w_number;
        UserID = otp;
        StartTime = startTime;
        EndTime = endTime;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public String getNumber() {
        return Number;
    }

    public void setNumber(String number) {
        Number = number;
    }

    public String getStartTime() {
        return StartTime;
    }

    public void setStartTime(String startTime) {
        StartTime = startTime;
    }

    public String getUserID() {
        return UserID;
    }

    public void setUserID(String userID) {
        UserID = userID;
    }

    public String getEndTime() {
        return EndTime;
    }

    public void setEndTime(String endTime) {
        EndTime = endTime;
    }

    public String getW_number() {
        return W_number;
    }

    public void setW_number(String w_number) {
        W_number = w_number;
    }
}
