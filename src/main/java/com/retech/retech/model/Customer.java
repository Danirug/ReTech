package com.retech.retech.model;

/**
 * A registered customer who brings devices in for repair.
 */
public class Customer {

    private final String customerId;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String address;

    public Customer(String customerId, String fullName, String email, String phone, String address) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    /** Shown when a customer is listed in a ComboBox, e.g. "C0001 - Nimal Perera". */
    @Override
    public String toString() {
        return customerId + " - " + fullName;
    }
}
