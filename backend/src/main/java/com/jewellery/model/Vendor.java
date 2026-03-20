package com.jewellery.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "vendors")
public class Vendor {

    @Id
    private String id;

    private String vendorName;
    private String contactPerson;
    private String phone;
    private String address;
    private String email;

    // Compliance
    private String gstNumber;

    // Business preferences
    private String pricingType; // DAILY_RATE / TOUCH / FIXED
    private double defaultWastagePercentage;
    private double defaultMakingCharge;

    private boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGstNumber() {
        return gstNumber;
    }

    public void setGstNumber(String gstNumber) {
        this.gstNumber = gstNumber;
    }

    public String getPricingType() {
        return pricingType;
    }

    public void setPricingType(String pricingType) {
        this.pricingType = pricingType;
    }

    public double getDefaultWastagePercentage() {
        return defaultWastagePercentage;
    }

    public void setDefaultWastagePercentage(double defaultWastagePercentage) {
        this.defaultWastagePercentage = defaultWastagePercentage;
    }

    public double getDefaultMakingCharge() {
        return defaultMakingCharge;
    }

    public void setDefaultMakingCharge(double defaultMakingCharge) {
        this.defaultMakingCharge = defaultMakingCharge;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}
