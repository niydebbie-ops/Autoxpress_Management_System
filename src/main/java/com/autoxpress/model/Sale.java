
package com.autoxpress.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Sale {

    private int saleId;
    private int customerId;
    private LocalDateTime saleDate;
    private String paymentType;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private String saleStatus;
    private String recordedBy;

    public Sale() {
    }

    public Sale(int saleId, int customerId,
                LocalDateTime saleDate, String paymentType,
                BigDecimal totalAmount, String saleStatus) {

        this.saleId = saleId;
        this.customerId = customerId;
        this.saleDate = saleDate;
        this.paymentType = paymentType;
        this.totalAmount = totalAmount;
        this.saleStatus = saleStatus;
    }

    public Sale(int saleId, int customerId,
                LocalDateTime saleDate, String paymentType,
                BigDecimal totalAmount, String saleStatus,
                String recordedBy) {
        this(saleId, customerId, saleDate, paymentType, totalAmount, saleStatus);
        this.recordedBy = recordedBy;
    }

    public Sale(int saleId, int customerId,
                LocalDateTime saleDate, String paymentType,
                BigDecimal totalAmount, BigDecimal amountPaid,
                String saleStatus, String recordedBy) {
        this(saleId, customerId, saleDate, paymentType, totalAmount, saleStatus, recordedBy);
        this.amountPaid = amountPaid;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDateTime saleDate) {
        this.saleDate = saleDate;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getSaleStatus() {
        return saleStatus;
    }

    public void setSaleStatus(String saleStatus) {
        this.saleStatus = saleStatus;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }
}
