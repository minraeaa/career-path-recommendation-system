package com.careerpath.model;

import java.sql.Date;

public class User {

    private int userId;
    private String fullName;
    private String email;
    private String password;
    private String programme;
    private Double cgpa;
    private String matricNo;
    private Date createdAt;

    private Integer targetCareerId;
    private Date targetCareerSelectedDate;


    // =========================
    // CONSTRUCTOR
    // =========================

    public User() {
    }


    // =========================
    // GETTERS AND SETTERS
    // =========================

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }


    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) {
        this.programme = programme;
    }


    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }


    public String getMatricNo() {
        return matricNo;
    }

    public void setMatricNo(String matricNo) {
        this.matricNo = matricNo;
    }


    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }


    public Integer getTargetCareerId() {
        return targetCareerId;
    }

    public void setTargetCareerId(Integer targetCareerId) {
        this.targetCareerId = targetCareerId;
    }


    public Date getTargetCareerSelectedDate() {
        return targetCareerSelectedDate;
    }

    public void setTargetCareerSelectedDate(
            Date targetCareerSelectedDate) {

        this.targetCareerSelectedDate =
                targetCareerSelectedDate;
    }
}