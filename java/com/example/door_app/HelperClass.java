package com.example.door_app;

public class HelperClass {

     String name;
     String email;
     String username;
     String password;
     String number;
     String w_number;
    String userID;

    // Default no-argument constructor required for Firebase
    public HelperClass() {
        // Required for Firebase deserialization
    }

    // Constructor with arguments
    public HelperClass(String name, String email, String username, String password, String number,String w_number, String userID) {
        this.name = name;
        this.email = email;
        this.username = username;
        this.password = password;
        this.number = number;
        this.w_number = w_number;
        this.userID = userID;
    }

    // Getter and setter methods
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getW_number() {
        return w_number;
    }

    public void setW_number(String w_number) {
        this.w_number = w_number;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }
}
