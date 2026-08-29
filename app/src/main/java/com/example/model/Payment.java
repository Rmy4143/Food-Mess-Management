package com.example.model;

import java.io.Serializable;

public class Payment implements Serializable {
    private long id;
    private long studentId;
    private String studentName;
    private String userEmail;
    private String messId;
    private double amount;
    private long paymentDate;
    private String monthYear; // e.g. "August 2026"
    private String paymentMode; // "Cash", "UPI", "Bank Transfer"
    private int months = 1;
    private double expectedAmount = 0.0;
    private String paymentStatus = "VERIFIED"; // "VERIFIED", "PENDING", "REJECTED"
    private String verifiedBy = "Admin";
    private long verificationDate = System.currentTimeMillis();
    private String notes;
    private long createdAt;

    public Payment() {
        this.paymentDate = System.currentTimeMillis();
        this.createdAt = System.currentTimeMillis();
        this.paymentMode = "Cash";
    }

    public Payment(long id, long studentId, String studentName, String userEmail, double amount, long paymentDate, String monthYear, String paymentMode, String notes, long createdAt) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.userEmail = userEmail;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.monthYear = monthYear;
        this.paymentMode = paymentMode;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public Payment(long studentId, String studentName, String userEmail, double amount, String monthYear, String paymentMode, String notes) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.userEmail = userEmail;
        this.amount = amount;
        this.paymentDate = System.currentTimeMillis();
        this.monthYear = monthYear;
        this.paymentMode = paymentMode;
        this.notes = notes;
        this.createdAt = System.currentTimeMillis();
    }

    public Payment(String userEmail, long studentId, String studentName, double amount, long paymentDate, String monthYear, String paymentMode, String notes) {
        this.userEmail = userEmail;
        this.studentId = studentId;
        this.studentName = studentName;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.monthYear = monthYear;
        this.paymentMode = paymentMode;
        this.notes = notes;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName != null ? studentName : "";
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getUserEmail() {
        return userEmail != null ? userEmail : "";
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public long getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(long paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getMonthYear() {
        return monthYear != null ? monthYear : "";
    }

    public String getMonthPeriod() {
        return getMonthYear();
    }

    public void setMonthYear(String monthYear) {
        this.monthYear = monthYear;
    }

    public String getPaymentMode() {
        return paymentMode != null ? paymentMode : "Cash";
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getNotes() {
        return notes != null ? notes : "";
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getMonths() {
        return months > 0 ? months : 1;
    }

    public void setMonths(int months) {
        this.months = months;
    }

    public double getExpectedAmount() {
        return expectedAmount > 0 ? expectedAmount : amount;
    }

    public void setExpectedAmount(double expectedAmount) {
        this.expectedAmount = expectedAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus != null ? paymentStatus : "VERIFIED";
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getVerifiedBy() {
        return verifiedBy != null ? verifiedBy : "Admin";
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public String getMessId() {
        return messId != null ? messId : "";
    }

    public void setMessId(String messId) {
        this.messId = messId;
    }

    public long getVerificationDate() {
        return verificationDate > 0 ? verificationDate : paymentDate;
    }

    public void setVerificationDate(long verificationDate) {
        this.verificationDate = verificationDate;
    }
}
