package com.campusease.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "asset_maintenance_history")
public class AssetMaintenanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String assetName;

    @Column(nullable = false)
    private String location;

    private String issueType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "repaired_by_id")
    private User repairedBy;

    private Double repairCost;

    private LocalDateTime repairDate;

    @Column(length = 1500)
    private String resolutionSummary;

    public AssetMaintenanceHistory() {
        this.repairDate = LocalDateTime.now();
    }

    public AssetMaintenanceHistory(String assetName, String location, String issueType, User repairedBy, Double repairCost, String resolutionSummary) {
        this.assetName = assetName;
        this.location = location;
        this.issueType = issueType;
        this.repairedBy = repairedBy;
        this.repairCost = repairCost;
        this.resolutionSummary = resolutionSummary;
        this.repairDate = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getIssueType() {
        return issueType;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }

    public User getRepairedBy() {
        return repairedBy;
    }

    public void setRepairedBy(User repairedBy) {
        this.repairedBy = repairedBy;
    }

    public Double getRepairCost() {
        return repairCost;
    }

    public void setRepairCost(Double repairCost) {
        this.repairCost = repairCost;
    }

    public LocalDateTime getRepairDate() {
        return repairDate;
    }

    public void setRepairDate(LocalDateTime repairDate) {
        this.repairDate = repairDate;
    }

    public String getResolutionSummary() {
        return resolutionSummary;
    }

    public void setResolutionSummary(String resolutionSummary) {
        this.resolutionSummary = resolutionSummary;
    }
}
