package com.example.model;

import java.io.Serializable;

public class Student implements Serializable {
    private long id;
    private String userEmail;
    private String messId;
    private String name;
    private int age;
    private String mobile;
    private String address;
    private String college;
    private double monthlyAmount;
    private double amountPaid;
    private double remainingAmount;
    private String photoPath;
    private String status; // "Active" or "Inactive"
    private int months = 1;
    private String messTag = "KUMKUM";
    private String googleFormSubmissionId = "";
    private long enrollmentDate;
    private long endDate;
    private long createdAt;

    public Student() {
        this.status = "Active";
        this.createdAt = System.currentTimeMillis();
        this.enrollmentDate = System.currentTimeMillis();
        this.monthlyAmount = 150.0;
        this.amountPaid = 0.0;
        this.remainingAmount = 150.0;
    }

    public Student(long id, String userEmail, String name, int age, String mobile, String address, String college, double monthlyAmount, double amountPaid, double remainingAmount, String photoPath, String status, long enrollmentDate, long createdAt) {
        this.id = id;
        this.userEmail = userEmail;
        this.name = name;
        this.age = age;
        this.mobile = mobile;
        this.address = address;
        this.college = college;
        this.monthlyAmount = monthlyAmount;
        this.amountPaid = amountPaid;
        this.remainingAmount = remainingAmount;
        this.photoPath = photoPath;
        this.status = status;
        this.enrollmentDate = enrollmentDate;
        this.createdAt = createdAt;
    }

    public Student(String name, int age, String mobile, String address, String college, double monthlyAmount, double amountPaid, String photoPath, String status) {
        this.name = name;
        this.age = age;
        this.mobile = mobile;
        this.address = address;
        this.college = college;
        this.monthlyAmount = monthlyAmount;
        this.amountPaid = amountPaid;
        this.remainingAmount = Math.max(0, monthlyAmount - amountPaid);
        this.photoPath = photoPath;
        this.status = status;
        this.enrollmentDate = System.currentTimeMillis();
        this.createdAt = System.currentTimeMillis();
    }

    public Student(String userEmail, String name, int age, String mobile, String address, double monthlyAmount, String college, boolean isActive, String photoPath, double amountPaid) {
        this.userEmail = userEmail;
        this.name = name;
        this.age = age;
        this.mobile = mobile;
        this.address = address;
        this.monthlyAmount = monthlyAmount;
        this.college = college;
        this.status = isActive ? "Active" : "Inactive";
        this.photoPath = photoPath;
        this.amountPaid = amountPaid;
        this.remainingAmount = Math.max(0, monthlyAmount - amountPaid);
        this.enrollmentDate = System.currentTimeMillis();
        this.createdAt = System.currentTimeMillis();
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

    public String getMessId() {
        return messId != null ? messId : "";
    }

    public void setMessId(String messId) {
        this.messId = messId;
    }

    public String getName() {
        return name != null ? name : "";
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getMobile() {
        return mobile != null ? mobile : "";
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAddress() {
        return address != null ? address : "";
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCollege() {
        return college != null ? college : "";
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public double getMonthlyAmount() {
        return monthlyAmount;
    }

    public void setMonthlyAmount(double monthlyAmount) {
        this.monthlyAmount = monthlyAmount;
        recalculateRemaining();
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
        recalculateRemaining();
    }

    public double getRemainingAmount() {
        return remainingAmount;
    }

    public void setRemainingAmount(double remainingAmount) {
        this.remainingAmount = remainingAmount;
    }

    public void recalculateRemaining() {
        this.remainingAmount = Math.max(0, this.monthlyAmount - this.amountPaid);
    }

    public String getPhotoPath() {
        return photoPath != null ? photoPath : "";
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getStatus() {
        return status != null ? status : "Active";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setActive(boolean active) {
        this.status = active ? "Active" : "Inactive";
    }

    public long getEnrollmentDate() {
        return enrollmentDate > 0 ? enrollmentDate : createdAt;
    }

    public void setEnrollmentDate(long enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public long getEndDate() {
        if (endDate > 0) {
            return endDate;
        }
        return getEnrollmentDate() + (30L * 24 * 60 * 60 * 1000);
    }

    public void setEndDate(long endDate) {
        this.endDate = endDate;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return "Active".equalsIgnoreCase(status);
    }

    public boolean isFullyPaid() {
        return this.remainingAmount <= 0.001 && this.amountPaid >= this.monthlyAmount;
    }

    public int getMonths() {
        return months > 0 ? months : 1;
    }

    public void setMonths(int months) {
        this.months = months;
    }

    public String getMessTag() {
        return messTag != null && !messTag.isEmpty() ? messTag : "KUMKUM";
    }

    public void setMessTag(String messTag) {
        this.messTag = messTag;
    }

    public String getGoogleFormSubmissionId() {
        return googleFormSubmissionId != null ? googleFormSubmissionId : "";
    }

    public void setGoogleFormSubmissionId(String googleFormSubmissionId) {
        this.googleFormSubmissionId = googleFormSubmissionId;
    }
}
