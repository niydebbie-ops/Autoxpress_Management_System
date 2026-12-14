
package com.autoxpress.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClinicService {

    private int serviceId;
    private int customerId;
    private Integer employeeId;
    private String vehicleRegistration;
    private String tireDescription;
    private String serviceDescription;
    private LocalDateTime serviceDate;
    private BigDecimal serviceCharge;
    private BigDecimal amountPaid;
    private BigDecimal serviceChargeDue;
    private String serviceStatus;

    public ClinicService() {
    }

    public ClinicService(
            int serviceId,
            int customerId,
            Integer employeeId,
            String vehicleRegistration,
            String tireDescription,
            String serviceDescription,
            LocalDateTime serviceDate,
            BigDecimal serviceCharge,
            BigDecimal amountPaid,
            BigDecimal serviceChargeDue,
            String serviceStatus) {

        this.serviceId = serviceId;
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.vehicleRegistration = vehicleRegistration;
        this.tireDescription = tireDescription;
        this.serviceDescription = serviceDescription;
        this.serviceDate = serviceDate;
        this.serviceCharge = serviceCharge;
        this.amountPaid = amountPaid;
        this.serviceChargeDue = serviceChargeDue;
        this.serviceStatus = serviceStatus;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    public String getVehicleRegistration() {
        return vehicleRegistration;
    }

    public void setVehicleRegistration(String vehicleRegistration) {
        this.vehicleRegistration = vehicleRegistration;
    }

    public String getTireDescription() {
        return tireDescription;
    }

    public void setTireDescription(String tireDescription) {
        this.tireDescription = tireDescription;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }

    public void setServiceDescription(String serviceDescription) {
        this.serviceDescription = serviceDescription;
    }

    public LocalDateTime getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDateTime serviceDate) {
        this.serviceDate = serviceDate;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(BigDecimal serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public BigDecimal getServiceChargeDue() {
        return serviceChargeDue;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public void setServiceChargeDue(BigDecimal serviceChargeDue) {
        this.serviceChargeDue = serviceChargeDue;
    }

    public String getServiceStatus() {
        return serviceStatus;
    }

    public void setServiceStatus(String serviceStatus) {
        this.serviceStatus = serviceStatus;
    }
}
