
package com.careerpath.scraper;

import java.time.LocalDateTime;

public class JobPosting {

    private long jobId;
    private long scanId;
    private String sourceName;
    private String jobTitle;
    private String companyName;
    private String jobDescription;
    private String sourceUrl;
    private LocalDateTime collectedDate;

    public JobPosting() {
    }

    public JobPosting(String sourceName, String jobTitle,
                      String companyName, String jobDescription,
                      String sourceUrl) {
        this.sourceName = sourceName;
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.jobDescription = jobDescription;
        this.sourceUrl = sourceUrl;
        this.collectedDate = LocalDateTime.now();
    }

    public long getJobId() {
        return jobId;
    }

    public void setJobId(long jobId) {
        this.jobId = jobId;
    }

    public long getScanId() {
        return scanId;
    }

    public void setScanId(long scanId) {
        this.scanId = scanId;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public LocalDateTime getCollectedDate() {
        return collectedDate;
    }

    public void setCollectedDate(LocalDateTime collectedDate) {
        this.collectedDate = collectedDate;
    }
}
