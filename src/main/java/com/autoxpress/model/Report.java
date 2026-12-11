
package com.autoxpress.model;

import java.math.BigDecimal;

public class Report {

    private String reportName;
    private int totalCount;
    private int completedCount;
    private int pendingCount;
    private BigDecimal totalAmount;

    public Report() {
    }

    public Report(String reportName, int totalCount,
                  int completedCount, int pendingCount,
                  BigDecimal totalAmount) {
        this.reportName = reportName;
        this.totalCount = totalCount;
        this.completedCount = completedCount;
        this.pendingCount = pendingCount;
        this.totalAmount = totalAmount;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
