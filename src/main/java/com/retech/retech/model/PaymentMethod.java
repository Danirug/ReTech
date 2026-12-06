package com.retech.retech.model;

/**
 * How an invoice was paid. The display name is stored in the database.
 */
public enum PaymentMethod {
    CASH("Cash"),
    CARD("Card");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static PaymentMethod fromDisplayName(String name) {
        for (PaymentMethod method : values()) {
            if (method.displayName.equals(name)) {
                return method;
            }
        }
        throw new IllegalArgumentException("Unknown payment method: " + name);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
