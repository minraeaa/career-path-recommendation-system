package com.careerpath.model;

import java.sql.Date;

public class Student {
    private int accountId;
    private String fullName;
    private String email;
    private String password;
    private String programme;
    private Double cgpa;
    private Date createdAt;
    private String matricNo;
    private Integer targetCareerId;
    private Date targetCareerSelectedDate;

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getProgramme() { return programme; }
    public void setProgramme(String programme) { this.programme = programme; }
    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public String getMatricNo() { return matricNo; }
    public void setMatricNo(String matricNo) { this.matricNo = matricNo; }
    public Integer getTargetCareerId() { return targetCareerId; }
    public void setTargetCareerId(Integer targetCareerId) { this.targetCareerId = targetCareerId; }
    public Date getTargetCareerSelectedDate() { return targetCareerSelectedDate; }
    public void setTargetCareerSelectedDate(Date targetCareerSelectedDate) {
        this.targetCareerSelectedDate = targetCareerSelectedDate;
    }
}
