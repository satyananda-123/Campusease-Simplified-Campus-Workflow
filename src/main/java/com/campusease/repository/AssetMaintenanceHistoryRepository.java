package com.campusease.repository;

import com.campusease.model.AssetMaintenanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssetMaintenanceHistoryRepository extends JpaRepository<AssetMaintenanceHistory, Long> {
    List<AssetMaintenanceHistory> findAllByOrderByRepairDateDesc();
    List<AssetMaintenanceHistory> findByAssetNameOrderByRepairDateDesc(String assetName);
    List<AssetMaintenanceHistory> findByLocationOrderByRepairDateDesc(String location);

    @Query("SELECT COALESCE(SUM(h.repairCost), 0.0) FROM AssetMaintenanceHistory h")
    Double sumTotalMaintenanceCost();
}
