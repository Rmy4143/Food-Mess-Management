package com.example.model;

import java.io.Serializable;

public class User implements Serializable {
    private long id;
    private String messId;
    private String ownerName;
    private String email;
    private String mobile;
    private String messName;
    private String messAddress;
    private double defaultFee;
    private String mpinHash;
    private String mpinSalt;
    private String googleFormUrl;
    private String googleSpreadsheetId;
    private long createdAt;
    private long lastLogin;

    public User() {
        this.createdAt = System.currentTimeMillis();
        this.lastLogin = System.currentTimeMillis();
        this.defaultFee = 4500.0;
        this.googleFormUrl = "https://forms.gle/KumKumMessStudentReg2026";
    }

    public User(long id, String ownerName, String email, String mobile, String messName, String messAddress, double defaultFee, String mpinHash, String mpinSalt, long createdAt, long lastLogin) {
        this.id = id;
        this.ownerName = ownerName;
        this.email = email;
        this.mobile = mobile;
        this.messName = messName;
        this.messAddress = messAddress;
        this.defaultFee = defaultFee;
        this.mpinHash = mpinHash;
        this.mpinSalt = mpinSalt;
        this.createdAt = createdAt;
        this.lastLogin = lastLogin;
    }

    public User(String ownerName, String email, String mobile, String messName, String messAddress, double defaultFee, String mpinHash, String mpinSalt) {
        this.ownerName = ownerName;
        this.email = email;
        this.mobile = mobile;
        this.messName = messName;
        this.messAddress = messAddress;
        this.defaultFee = defaultFee;
        this.mpinHash = mpinHash;
        this.mpinSalt = mpinSalt;
        this.createdAt = System.currentTimeMillis();
        this.lastLogin = System.currentTimeMillis();
    }

    public User(String email, String ownerName, String mobile, String messName, String messAddress, String mpinHash, String mpinSalt, double defaultFee) {
        this.email = email;
        this.ownerName = ownerName;
        this.mobile = mobile;
        this.messName = messName;
        this.messAddress = messAddress;
        this.mpinHash = mpinHash;
        this.mpinSalt = mpinSalt;
        this.defaultFee = defaultFee;
        this.createdAt = System.currentTimeMillis();
        this.lastLogin = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getOwnerName() {
        return ownerName != null ? ownerName : "";
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getEmail() {
        return email != null ? email : "";
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile != null ? mobile : "";
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMessName() {
        return messName != null ? messName : "Food Mess";
    }

    public void setMessName(String messName) {
        this.messName = messName;
    }

    public String getMessAddress() {
        return messAddress != null ? messAddress : "";
    }

    public void setMessAddress(String messAddress) {
        this.messAddress = messAddress;
    }

    public double getDefaultFee() {
        return defaultFee;
    }

    public void setDefaultFee(double defaultFee) {
        this.defaultFee = defaultFee;
    }

    public String getMpinHash() {
        return mpinHash;
    }

    public void setMpinHash(String mpinHash) {
        this.mpinHash = mpinHash;
    }

    public String getMpinSalt() {
        return mpinSalt;
    }

    public void setMpinSalt(String mpinSalt) {
        this.mpinSalt = mpinSalt;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getMessId() {
        return messId != null && !messId.isEmpty() ? messId : "MESS_" + Math.abs((email != null ? email.hashCode() : 1001));
    }

    public void setMessId(String messId) {
        this.messId = messId;
    }

    public String getGoogleFormUrl() {
        return googleFormUrl != null && !googleFormUrl.isEmpty() ? googleFormUrl : "https://forms.gle/KumKumMessStudentReg2026";
    }

    public void setGoogleFormUrl(String googleFormUrl) {
        this.googleFormUrl = googleFormUrl;
    }

    public String getGoogleSpreadsheetId() {
        return googleSpreadsheetId != null ? googleSpreadsheetId : "";
    }

    public void setGoogleSpreadsheetId(String googleSpreadsheetId) {
        this.googleSpreadsheetId = googleSpreadsheetId;
    }

    public long getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(long lastLogin) {
        this.lastLogin = lastLogin;
    }
}
