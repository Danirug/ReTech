package com.retech.retech.model;

/**
 * The stages a repair moves through. The display name is what is stored in the database
 * and shown on screen.
 */
public enum RepairStatus {
    RECEIVED("Received"),
    DIAGNOSING("Diagnosing"),
    IN_PROGRESS("In Progress"),
    READY_FOR_COLLECTION("Ready for Collection"),
    COLLECTED("Collected"),
    CANCELLED("Cancelled");

    private final String displayName;

    RepairStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Converts the text stored in the database back into the enum value. */
    public static RepairStatus fromDisplayName(String name) {
        for (RepairStatus status : values()) {
            if (status.displayName.equals(name)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown repair status: " + name);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
