package com.campusease.model;

public enum Priority {
    LOW("Low", "bg-info"),
    MEDIUM("Medium", "bg-primary"),
    HIGH("High", "bg-warning text-dark"),
    URGENT("Urgent", "bg-danger");

    private final String displayName;
    private final String badgeClass;

    Priority(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
