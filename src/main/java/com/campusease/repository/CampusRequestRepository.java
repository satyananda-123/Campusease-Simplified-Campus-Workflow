package com.campusease.repository;

import com.campusease.model.CampusRequest;
import com.campusease.model.RequestType;
import com.campusease.model.Status;
import com.campusease.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CampusRequestRepository extends JpaRepository<CampusRequest, Long> {

    Optional<CampusRequest> findByRequestNumber(String requestNumber);

    List<CampusRequest> findByRequesterOrderByCreatedDateDesc(User requester);

    List<CampusRequest> findByAssignedStaffOrderByCreatedDateDesc(User staff);

    List<CampusRequest> findByStatusOrderByCreatedDateDesc(Status status);

    List<CampusRequest> findByRequestTypeOrderByCreatedDateDesc(RequestType requestType);

    List<CampusRequest> findByStatusInOrderByCreatedDateDesc(List<Status> statuses);

    @Query("SELECT r FROM CampusRequest r WHERE r.status IN :statuses ORDER BY r.createdDate DESC")
    List<CampusRequest> findPendingApprovalsForStatuses(@Param("statuses") List<Status> statuses);

    @Query("SELECT r FROM CampusRequest r WHERE r.deadline < :now AND r.status NOT IN ('COMPLETED', 'APPROVED', 'REJECTED', 'CANCELLED')")
    List<CampusRequest> findOverdueRequests(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(r) FROM CampusRequest r WHERE r.status = :status")
    long countByStatus(@Param("status") Status status);

    @Query("SELECT COUNT(r) FROM CampusRequest r WHERE r.requestType = :requestType")
    long countByRequestType(@Param("requestType") RequestType requestType);

    @Query("SELECT COALESCE(SUM(r.actualCost), 0.0) FROM CampusRequest r WHERE r.actualCost IS NOT NULL")
    Double sumTotalActualCost();

    @Query("SELECT r FROM CampusRequest r ORDER BY r.createdDate DESC")
    List<CampusRequest> findAllByOrderByCreatedDateDesc();
}
