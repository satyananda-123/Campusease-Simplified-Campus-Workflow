package com.campusease.model;

public enum FacilityCategory {
    CLASSROOM("Classroom"),
    LAB("Computer / Science Lab"),
    SEMINAR_HALL("Seminar Hall"),
    AUDITORIUM("Auditorium"),
    CONFERENCE_ROOM("Conference Room");

    private final String displayName;

    FacilityCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
