package com.campusease.model;

public enum Role {
    ROLE_STUDENT("Student"),
    ROLE_FACULTY("Faculty"),
    ROLE_HOD("Head of Department (HOD)"),
    ROLE_PRINCIPAL("Principal / Executive"),
    ROLE_SUPERVISOR("Supervisor"),
    ROLE_MAINTENANCE_STAFF("Maintenance Staff"),
    ROLE_IT_STAFF("IT Support Staff"),
    ROLE_ADMIN("System Administrator");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
