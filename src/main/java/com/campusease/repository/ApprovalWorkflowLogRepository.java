package com.campusease.repository;

import com.campusease.model.ApprovalWorkflowLog;
import com.campusease.model.CampusRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalWorkflowLogRepository extends JpaRepository<ApprovalWorkflowLog, Long> {
    List<ApprovalWorkflowLog> findByRequestOrderByTimestampAsc(CampusRequest request);
    List<ApprovalWorkflowLog> findByRequestIdOrderByTimestampAsc(Long requestId);
}
