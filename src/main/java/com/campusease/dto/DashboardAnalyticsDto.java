package com.campusease.dto;

import java.util.Map;

public class DashboardAnalyticsDto {

    private long totalRequests;
    private long pendingRequests;
    private long completedRequests;
    private long delayedRequests;
    private double totalMaintenanceCost;
    private long roomUsageCount;

    private Map<String, Long> statusBreakdown;
    private Map<String, Long> typeBreakdown;
    private Map<String, Double> departmentCosts;

    public DashboardAnalyticsDto() {
    }

    public long getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(long totalRequests) {
        this.totalRequests = totalRequests;
    }

    public long getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(long pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public long getCompletedRequests() {
        return completedRequests;
    }

    public void setCompletedRequests(long completedRequests) {
        this.completedRequests = completedRequests;
    }

    public long getDelayedRequests() {
        return delayedRequests;
    }

    public void setDelayedRequests(long delayedRequests) {
        this.delayedRequests = delayedRequests;
    }

    public double getTotalMaintenanceCost() {
        return totalMaintenanceCost;
    }

    public void setTotalMaintenanceCost(double totalMaintenanceCost) {
        this.totalMaintenanceCost = totalMaintenanceCost;
    }

    public long getRoomUsageCount() {
        return roomUsageCount;
    }

    public void setRoomUsageCount(long roomUsageCount) {
        this.roomUsageCount = roomUsageCount;
    }

    public Map<String, Long> getStatusBreakdown() {
        return statusBreakdown;
    }

    public void setStatusBreakdown(Map<String, Long> statusBreakdown) {
        this.statusBreakdown = statusBreakdown;
    }

    public Map<String, Long> getTypeBreakdown() {
        return typeBreakdown;
    }

    public void setTypeBreakdown(Map<String, Long> typeBreakdown) {
        this.typeBreakdown = typeBreakdown;
    }

    public Map<String, Double> getDepartmentCosts() {
        return departmentCosts;
    }

    public void setDepartmentCosts(Map<String, Double> departmentCosts) {
        this.departmentCosts = departmentCosts;
    }
}
