

package com.autoxpress.model;

public class Customer {

    private int customerId;
    private String customerName;
    private String customerType;
    private String phone;
    private String email;
    private String address;
    private String recordedBy;

    public Customer() {
    }

    public Customer(int customerId, String customerName,
                    String customerType, String phone,
                    String email, String address) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerType = customerType;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public Customer(int customerId, String customerName,
                    String customerType, String phone,
                    String email, String address, String recordedBy) {
        this(customerId, customerName, customerType, phone, email, address);
        this.recordedBy = recordedBy;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }
}
