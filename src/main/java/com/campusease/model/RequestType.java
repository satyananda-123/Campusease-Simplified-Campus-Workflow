package com.campusease.model;

public enum RequestType {
    MAINTENANCE("Maintenance"),
    IT_SUPPORT("IT Helpdesk"),
    ROOM_BOOKING("Room & Facility Booking"),
    EVENT("Event Approval");

    private final String displayName;

    RequestType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
