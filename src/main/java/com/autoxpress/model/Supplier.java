
package com.autoxpress.model;

public class Supplier {

    private int supplierId;
    private String supplierName;
    private String country;
    private String phone;
    private String email;
    private String address;

    public Supplier() {
    }

    public Supplier(int supplierId, String supplierName, String country,
                    String phone, String email, String address) {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.country = country;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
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
}
