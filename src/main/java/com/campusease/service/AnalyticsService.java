package com.campusease.service;

import com.campusease.dto.DashboardAnalyticsDto;
import com.campusease.model.CampusRequest;
import com.campusease.model.RequestType;
import com.campusease.model.Status;
import com.campusease.repository.AssetMaintenanceHistoryRepository;
import com.campusease.repository.CampusRequestRepository;
import com.campusease.repository.FacilityBookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final CampusRequestRepository requestRepository;
    private final AssetMaintenanceHistoryRepository maintenanceHistoryRepository;
    private final FacilityBookingRepository bookingRepository;

    public AnalyticsService(CampusRequestRepository requestRepository,
                            AssetMaintenanceHistoryRepository maintenanceHistoryRepository,
                            FacilityBookingRepository bookingRepository) {
        this.requestRepository = requestRepository;
        this.maintenanceHistoryRepository = maintenanceHistoryRepository;
        this.bookingRepository = bookingRepository;
    }

    public DashboardAnalyticsDto getExecutiveAnalytics() {
        DashboardAnalyticsDto dto = new DashboardAnalyticsDto();

        List<CampusRequest> allRequests = requestRepository.findAll();
        dto.setTotalRequests(allRequests.size());

        long pendingCount = allRequests.stream()
                .filter(r -> r.getStatus() == Status.PENDING_FACULTY ||
                             r.getStatus() == Status.PENDING_HOD ||
                             r.getStatus() == Status.PENDING_PRINCIPAL ||
                             r.getStatus() == Status.PENDING_ASSIGNMENT ||
                             r.getStatus() == Status.IN_PROGRESS)
                .count();
        dto.setPendingRequests(pendingCount);

        long completedCount = allRequests.stream()
                .filter(r -> r.getStatus() == Status.COMPLETED || r.getStatus() == Status.APPROVED)
                .count();
        dto.setCompletedRequests(completedCount);

        long delayedCount = requestRepository.findOverdueRequests(LocalDateTime.now()).size();
        dto.setDelayedRequests(delayedCount);

        Double totalMaintCost = maintenanceHistoryRepository.sumTotalMaintenanceCost();
        dto.setTotalMaintenanceCost(totalMaintCost != null ? totalMaintCost : 0.0);

        dto.setRoomUsageCount(bookingRepository.countApprovedBookings());

        // Status Breakdown Map
        Map<String, Long> statusMap = new HashMap<>();
        for (Status s : Status.values()) {
            long c = allRequests.stream().filter(r -> r.getStatus() == s).count();
            if (c > 0) {
                statusMap.put(s.getDisplayName(), c);
            }
        }
        dto.setStatusBreakdown(statusMap);

        // Type Breakdown Map
        Map<String, Long> typeMap = new HashMap<>();
        for (RequestType t : RequestType.values()) {
            long c = allRequests.stream().filter(r -> r.getRequestType() == t).count();
            typeMap.put(t.getDisplayName(), c);
        }
        dto.setTypeBreakdown(typeMap);

        // Department Costs Breakdown Map
        Map<String, Double> deptCosts = new HashMap<>();
        for (CampusRequest r : allRequests) {
            if (r.getRequester() != null && r.getRequester().getDepartment() != null && r.getActualCost() != null) {
                String dept = r.getRequester().getDepartment();
                deptCosts.put(dept, deptCosts.getOrDefault(dept, 0.0) + r.getActualCost());
            }
        }
        dto.setDepartmentCosts(deptCosts);

        return dto;
    }
}
