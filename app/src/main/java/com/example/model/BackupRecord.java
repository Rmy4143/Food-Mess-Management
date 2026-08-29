package com.example.model;

import java.io.Serializable;

public class BackupRecord implements Serializable {
    private long id;
    private String userEmail;
    private String backupName;
    private int backupVersion; // 1, 2, 3
    private long timestamp;
    private int studentCount;
    private int paymentCount;
    private double totalAmount;
    private String backupJsonData;

    public BackupRecord() {
        this.timestamp = System.currentTimeMillis();
    }

    public BackupRecord(long id, String userEmail, String backupName, int backupVersion, long timestamp, int studentCount, int paymentCount, double totalAmount, String backupJsonData) {
        this.id = id;
        this.userEmail = userEmail;
        this.backupName = backupName;
        this.backupVersion = backupVersion;
        this.timestamp = timestamp;
        this.studentCount = studentCount;
        this.paymentCount = paymentCount;
        this.totalAmount = totalAmount;
        this.backupJsonData = backupJsonData;
    }

    public BackupRecord(String userEmail, String backupName, int backupVersion, int studentCount, int paymentCount, double totalAmount, String backupJsonData) {
        this.userEmail = userEmail;
        this.backupName = backupName;
        this.backupVersion = backupVersion;
        this.timestamp = System.currentTimeMillis();
        this.studentCount = studentCount;
        this.paymentCount = paymentCount;
        this.totalAmount = totalAmount;
        this.backupJsonData = backupJsonData;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUserEmail() {
        return userEmail != null ? userEmail : "";
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getBackupName() {
        return backupName != null ? backupName : ("Backup " + backupVersion);
    }

    public void setBackupName(String backupName) {
        this.backupName = backupName;
    }

    public int getBackupVersion() {
        return backupVersion;
    }

    public void setBackupVersion(int backupVersion) {
        this.backupVersion = backupVersion;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public int getPaymentCount() {
        return paymentCount;
    }

    public void setPaymentCount(int paymentCount) {
        this.paymentCount = paymentCount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getBackupJsonData() {
        return backupJsonData != null ? backupJsonData : "";
    }

    public void setBackupJsonData(String backupJsonData) {
        this.backupJsonData = backupJsonData;
    }
}
