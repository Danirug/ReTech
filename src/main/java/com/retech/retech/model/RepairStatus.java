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

    /**
     * The next status in the normal sequence:
     * Received -> Diagnosing -> In Progress -> Ready for Collection -> Collected.
     * Returns null for Collected and Cancelled, which are final.
     */
    public RepairStatus next() {
        return switch (this) {
            case RECEIVED -> DIAGNOSING;
            case DIAGNOSING -> IN_PROGRESS;
            case IN_PROGRESS -> READY_FOR_COLLECTION;
            case READY_FOR_COLLECTION -> COLLECTED;
            case COLLECTED, CANCELLED -> null;
        };
    }

    /** Collected and Cancelled repairs are finished and can no longer be changed. */
    public boolean isClosed() {
        return this == COLLECTED || this == CANCELLED;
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
