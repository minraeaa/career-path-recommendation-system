
package com.careerpath.model;

import java.sql.Timestamp;

public class CareerReport {

    private long reportId;
    private long userId;
    private long runId;
    private String reportType;
    private Long careerId;
    private String filePath;
    private Timestamp generatedAt;
    private String originalFileName;
    private String ownerName;
    private String matricNo;
    private String accountType;
    private Integer graduateYear;
    private String careerName;

public String getCareerName() {
    return careerName;
}

public void setCareerName(String careerName) {
    this.careerName = careerName;
}

    public CareerReport() {
    }

    public long getReportId() {
        return reportId;
    }

    public void setReportId(long reportId) {
        this.reportId = reportId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getRunId() {
        return runId;
    }

    public void setRunId(long runId) {
        this.runId = runId;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public Long getCareerId() {
        return careerId;
    }

    public void setCareerId(Long careerId) {
        this.careerId = careerId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Timestamp getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Timestamp generatedAt) {
        this.generatedAt = generatedAt;
    }

    public String getOriginalFileName() {
    return originalFileName;
}

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getMatricNo() { return matricNo; }
    public void setMatricNo(String matricNo) { this.matricNo = matricNo; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public Integer getGraduateYear() { return graduateYear; }
    public void setGraduateYear(Integer graduateYear) { this.graduateYear = graduateYear; }

}
