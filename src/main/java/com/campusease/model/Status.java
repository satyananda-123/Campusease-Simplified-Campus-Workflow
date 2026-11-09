package com.campusease.model;

public enum Status {
    PENDING_FACULTY("Pending Faculty Approval", "warning"),
    PENDING_HOD("Pending HOD Approval", "warning"),
    PENDING_PRINCIPAL("Pending Principal Approval", "warning"),
    PENDING_ASSIGNMENT("Pending Staff Assignment", "info"),
    IN_PROGRESS("In Progress", "primary"),
    APPROVED("Approved", "success"),
    REJECTED("Rejected", "danger"),
    COMPLETED("Completed", "success"),
    CANCELLED("Cancelled", "secondary");

    private final String displayName;
    private final String badgeColor;

    Status(String displayName, String badgeColor) {
        this.displayName = displayName;
        this.badgeColor = badgeColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeColor() {
        return badgeColor;
    }
}
