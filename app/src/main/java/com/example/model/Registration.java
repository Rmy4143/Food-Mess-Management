package com.example.model;

import java.io.Serializable;

public class Registration implements Serializable {
    private long id;
    private String userEmail;
    private String messId;
    private String googleFormSubmissionId;
    private String name;
    private String mobile;
    private String address;
    private String college;
    private int age;
    private int months;
    private double declaredAmount;
    private String messTag;
    private String status; // "PENDING", "APPROVED", "REJECTED"
    private long submissionTimestamp;
    private String verifiedBy;
    private long verificationDate;
    private String notes;

    public Registration() {
        this.status = "PENDING";
        this.submissionTimestamp = System.currentTimeMillis();
        this.months = 1;
        this.age = 19;
        this.messTag = "KUMKUM";
        this.declaredAmount = 2500.0;
    }

    public Registration(long id, String userEmail, String googleFormSubmissionId, String name,
                        String mobile, String address, String college, int age, int months,
                        double declaredAmount, String messTag, String status,
                        long submissionTimestamp, String verifiedBy, long verificationDate, String notes) {
        this.id = id;
        this.userEmail = userEmail;
        this.googleFormSubmissionId = googleFormSubmissionId;
        this.name = name;
        this.mobile = mobile;
        this.address = address;
        this.college = college;
        this.age = age;
        this.months = months;
        this.declaredAmount = declaredAmount;
        this.messTag = messTag;
        this.status = status;
        this.submissionTimestamp = submissionTimestamp;
        this.verifiedBy = verifiedBy;
        this.verificationDate = verificationDate;
        this.notes = notes;
    }

    public Registration(String userEmail, String googleFormSubmissionId, String name,
                        String mobile, String address, String college, int age, int months,
                        double declaredAmount, String messTag) {
        this.userEmail = userEmail;
        this.googleFormSubmissionId = googleFormSubmissionId;
        this.name = name;
        this.mobile = mobile;
        this.address = address;
        this.college = college;
        this.age = age;
        this.months = months;
        this.declaredAmount = declaredAmount;
        this.messTag = messTag != null && !messTag.isEmpty() ? messTag : "KUMKUM";
        this.status = "PENDING";
        this.submissionTimestamp = System.currentTimeMillis();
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

    public String getGoogleFormSubmissionId() {
        return googleFormSubmissionId != null ? googleFormSubmissionId : "";
    }

    public void setGoogleFormSubmissionId(String googleFormSubmissionId) {
        this.googleFormSubmissionId = googleFormSubmissionId;
    }

    public String getName() {
        return name != null ? name : "";
    }

    public void setName(String name) {
        this.name = name;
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getMonths() {
        return months > 0 ? months : 1;
    }

    public void setMonths(int months) {
        this.months = months;
    }

    public double getDeclaredAmount() {
        return declaredAmount;
    }

    public void setDeclaredAmount(double declaredAmount) {
        this.declaredAmount = declaredAmount;
    }

    public String getMessTag() {
        return messTag != null && !messTag.isEmpty() ? messTag : "KUMKUM";
    }

    public void setMessTag(String messTag) {
        this.messTag = messTag;
    }

    public String getStatus() {
        return status != null ? status : "PENDING";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getSubmissionTimestamp() {
        return submissionTimestamp;
    }

    public void setSubmissionTimestamp(long submissionTimestamp) {
        this.submissionTimestamp = submissionTimestamp;
    }

    public String getVerifiedBy() {
        return verifiedBy != null ? verifiedBy : "";
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public long getVerificationDate() {
        return verificationDate;
    }

    public void setVerificationDate(long verificationDate) {
        this.verificationDate = verificationDate;
    }

    public String getMessId() {
        return messId != null ? messId : "";
    }

    public void setMessId(String messId) {
        this.messId = messId;
    }

    public String getNotes() {
        return notes != null ? notes : "";
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
