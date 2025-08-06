package com.Alinani.myapplication.model;

public class UserProfile {
    public String username;
    public String email;
    public String profilePictureUrl;
    public String nrc;
    public String address;
    public String userType;
    public String licensePlate; // Only for drivers, can be null for passengers
    public Long joinDate;

    public UserProfile() {
        // Default constructor required for calls to DataSnapshot.getValue(UserProfile.class)
    }

    public UserProfile(String username, String email, String profilePictureUrl, String nrc, String address, String userType, String licensePlate, Long joinDate) {
        this.username = username;
        this.email = email;
        this.profilePictureUrl = profilePictureUrl;
        this.nrc = nrc;
        this.address = address;
        this.userType = userType;
        this.licensePlate = licensePlate;
        this.joinDate = joinDate;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public String getNrc() { return nrc; }
    public String getAddress() { return address; }
    public String getUserType() { return userType; }
    public String getLicensePlate() { return licensePlate; }
    public Long getJoinDate() { return joinDate; }
}
