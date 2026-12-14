package com.pharmacy.util;

public enum PrescriptionStatus {
    PENDING("Pending"),
    FILLED("Filled"),
    PARTIALLY_FILLED("Partially Filled"),
    CANCELLED("Cancelled");

    private final String label;

    PrescriptionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
