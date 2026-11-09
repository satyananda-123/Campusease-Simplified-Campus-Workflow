package com.campusease.service;

import com.campusease.dto.RequestSubmissionDto;
import com.campusease.dto.WorkflowActionDto;
import com.campusease.model.*;
import com.campusease.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class RequestWorkflowService {

    private final CampusRequestRepository requestRepository;
    private final ApprovalWorkflowLogRepository workflowLogRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AssetMaintenanceHistoryRepository maintenanceHistoryRepository;
    private final FacilityBookingRepository bookingRepository;
    private final FacilityRepository facilityRepository;

    public RequestWorkflowService(CampusRequestRepository requestRepository,
                                  ApprovalWorkflowLogRepository workflowLogRepository,
                                  UserRepository userRepository,
                                  NotificationService notificationService,
                                  AssetMaintenanceHistoryRepository maintenanceHistoryRepository,
                                  FacilityBookingRepository bookingRepository,
                                  FacilityRepository facilityRepository) {
        this.requestRepository = requestRepository;
        this.workflowLogRepository = workflowLogRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.maintenanceHistoryRepository = maintenanceHistoryRepository;
        this.bookingRepository = bookingRepository;
        this.facilityRepository = facilityRepository;
    }

    @Transactional
    public CampusRequest createRequest(RequestSubmissionDto dto, User requester) {
        CampusRequest request = new CampusRequest();
        request.setTitle(dto.getTitle());
        request.setDescription(dto.getDescription());
        request.setRequestType(dto.getRequestType());
        request.setPriority(dto.getPriority());
        request.setRequester(requester);

        String location = dto.getLocation();
        if ((location == null || location.isBlank()) && dto.getFacilityId() != null) {
            location = facilityRepository.findById(dto.getFacilityId())
                    .map(f -> f.getLocation() + " - " + f.getName())
                    .orElse("Campus Facility");
        }
        request.setLocation(location);
        request.setAssetCategory(dto.getAssetCategory());
        request.setEstimatedCost(dto.getEstimatedCost());

        int days = (dto.getDeadlineDays() != null && dto.getDeadlineDays() > 0) ? dto.getDeadlineDays() : 3;
        request.setDeadline(LocalDateTime.now().plusDays(days));

        // Generate Request Number prefix based on type
        String prefix = switch (dto.getRequestType()) {
            case EVENT -> "EVT-";
            case MAINTENANCE -> "MNT-";
            case IT_SUPPORT -> "IT-";
            case ROOM_BOOKING -> "BKG-";
        };
        String requestNumber = prefix + System.currentTimeMillis() % 1000000;
        request.setRequestNumber(requestNumber);

        // Determine Initial Status
        Status initialStatus;
        if (dto.getRequestType() == RequestType.EVENT) {
            if (requester.getRole() == Role.ROLE_STUDENT) {
                initialStatus = Status.PENDING_FACULTY;
            } else if (requester.getRole() == Role.ROLE_FACULTY) {
                initialStatus = Status.PENDING_HOD;
            } else {
                initialStatus = Status.PENDING_PRINCIPAL;
            }
        } else if (dto.getRequestType() == RequestType.ROOM_BOOKING) {
            initialStatus = Status.PENDING_HOD;
        } else {
            // Maintenance & IT Support
            initialStatus = Status.PENDING_ASSIGNMENT;
        }
        request.setStatus(initialStatus);

        CampusRequest savedRequest = requestRepository.save(request);

        // Initial Workflow Log
        logWorkflowStep(savedRequest, requester, requester.getRole(), null, initialStatus,
                "Request submitted by " + requester.getName());

        // Send Notification to Approvers / Dispatchers
        notifyNextApprovers(savedRequest);

        return savedRequest;
    }

    @Transactional
    public CampusRequest processWorkflowAction(WorkflowActionDto dto, User actor) {
        CampusRequest request = requestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + dto.getRequestId()));

        Status currentStatus = request.getStatus();
        Status nextStatus = currentStatus;
        String action = dto.getAction().toUpperCase();

        if ("REJECT".equals(action)) {
            nextStatus = Status.REJECTED;
            request.setStatus(nextStatus);
            request.setResolutionNotes(dto.getComments());
        } else if ("APPROVE".equals(action)) {
            if (request.getRequestType() == RequestType.EVENT) {
                if (currentStatus == Status.PENDING_FACULTY) nextStatus = Status.PENDING_HOD;
                else if (currentStatus == Status.PENDING_HOD) nextStatus = Status.PENDING_PRINCIPAL;
                else if (currentStatus == Status.PENDING_PRINCIPAL) nextStatus = Status.APPROVED;
            } else if (request.getRequestType() == RequestType.ROOM_BOOKING) {
                if (currentStatus == Status.PENDING_HOD) nextStatus = Status.PENDING_PRINCIPAL;
                else if (currentStatus == Status.PENDING_PRINCIPAL) nextStatus = Status.APPROVED;
            } else {
                nextStatus = Status.APPROVED;
            }
            request.setStatus(nextStatus);
        } else if ("ASSIGN".equals(action)) {
            if (dto.getAssignedStaffId() != null) {
                User staff = userRepository.findById(dto.getAssignedStaffId())
                        .orElseThrow(() -> new IllegalArgumentException("Staff user not found"));
                request.setAssignedStaff(staff);
                nextStatus = Status.IN_PROGRESS;
                request.setStatus(nextStatus);
                notificationService.sendNotification(
                        staff,
                        "New Task Assigned: " + request.getRequestNumber(),
                        "You have been assigned to: " + request.getTitle(),
                        "/requests/" + request.getId()
                );
            }
        } else if ("COMPLETE".equals(action)) {
            nextStatus = Status.COMPLETED;
            request.setStatus(nextStatus);
            if (dto.getResolutionNotes() != null) request.setResolutionNotes(dto.getResolutionNotes());
            if (dto.getActualCost() != null) request.setActualCost(dto.getActualCost());

            // If Maintenance, record in asset maintenance history
            if (request.getRequestType() == RequestType.MAINTENANCE) {
                AssetMaintenanceHistory history = new AssetMaintenanceHistory(
                        request.getAssetCategory() != null ? request.getAssetCategory() : "General Asset",
                        request.getLocation() != null ? request.getLocation() : "Campus",
                        request.getTitle(),
                        actor,
                        dto.getActualCost() != null ? dto.getActualCost() : 0.0,
                        dto.getResolutionNotes()
                );
                maintenanceHistoryRepository.save(history);
            }
        }

        CampusRequest updatedRequest = requestRepository.save(request);

        // Sync associated facility booking status if present
        Optional<FacilityBooking> linkedBooking = bookingRepository.findByRequest(updatedRequest);
        if (linkedBooking.isPresent()) {
            FacilityBooking b = linkedBooking.get();
            b.setStatus(nextStatus);
            bookingRepository.save(b);
        }

        // Generate Digital Signature Hash
        String sigStamp = generateDigitalSignature(updatedRequest, actor, action);
        logWorkflowStep(updatedRequest, actor, actor.getRole(), currentStatus, nextStatus, dto.getComments(), sigStamp);

        // Notify Requester on status change
        notificationService.sendNotification(
                updatedRequest.getRequester(),
                "Request Status Updated: " + updatedRequest.getRequestNumber(),
                "Your request '" + updatedRequest.getTitle() + "' status changed to " + nextStatus.getDisplayName(),
                "/requests/" + updatedRequest.getId()
        );

        notifyNextApprovers(updatedRequest);

        return updatedRequest;
    }

    private void notifyNextApprovers(CampusRequest request) {
        Role targetRole = switch (request.getStatus()) {
            case PENDING_FACULTY -> Role.ROLE_FACULTY;
            case PENDING_HOD -> Role.ROLE_HOD;
            case PENDING_PRINCIPAL -> Role.ROLE_PRINCIPAL;
            case PENDING_ASSIGNMENT -> request.getRequestType() == RequestType.MAINTENANCE ? Role.ROLE_SUPERVISOR : Role.ROLE_IT_STAFF;
            default -> null;
        };

        if (targetRole != null) {
            List<User> approvers = userRepository.findByRole(targetRole);
            for (User app : approvers) {
                notificationService.sendNotification(
                        app,
                        "Pending Approval / Assignment: " + request.getRequestNumber(),
                        "Action required for request: " + request.getTitle(),
                        "/requests/" + request.getId()
                );
            }
        }
    }

    private void logWorkflowStep(CampusRequest request, User actor, Role role, Status prevStatus, Status newStatus, String comments) {
        logWorkflowStep(request, actor, role, prevStatus, newStatus, comments, generateDigitalSignature(request, actor, "ACTION"));
    }

    private void logWorkflowStep(CampusRequest request, User actor, Role role, Status prevStatus, Status newStatus, String comments, String sigStamp) {
        ApprovalWorkflowLog log = new ApprovalWorkflowLog(request, actor, role, prevStatus, newStatus, comments, sigStamp);
        workflowLogRepository.save(log);
    }

    private String generateDigitalSignature(CampusRequest request, User user, String action) {
        try {
            String raw = request.getRequestNumber() + ":" + user.getEmail() + ":" + action + ":" + System.currentTimeMillis();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return "DIG-SIG-" + hexString.toString().substring(0, 16).toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            return "DIG-SIG-" + UUID.randomUUID().toString().substring(0, 16).toUpperCase();
        }
    }

    public List<CampusRequest> getRequestsForUser(User user) {
        Role role = user.getRole();
        List<CampusRequest> list = new ArrayList<>();
        if (role == Role.ROLE_ADMIN || role == Role.ROLE_PRINCIPAL) {
            return requestRepository.findAllByOrderByCreatedDateDesc();
        } else if (role == Role.ROLE_FACULTY) {
            list.addAll(requestRepository.findByRequesterOrderByCreatedDateDesc(user));
            list.addAll(requestRepository.findByStatusOrderByCreatedDateDesc(Status.PENDING_FACULTY));
        } else if (role == Role.ROLE_HOD) {
            list.addAll(requestRepository.findByRequesterOrderByCreatedDateDesc(user));
            list.addAll(requestRepository.findByStatusOrderByCreatedDateDesc(Status.PENDING_HOD));
        } else if (role == Role.ROLE_MAINTENANCE_STAFF || role == Role.ROLE_SUPERVISOR) {
            list.addAll(requestRepository.findByAssignedStaffOrderByCreatedDateDesc(user));
            list.addAll(requestRepository.findByRequestTypeOrderByCreatedDateDesc(RequestType.MAINTENANCE));
        } else if (role == Role.ROLE_IT_STAFF) {
            list.addAll(requestRepository.findByAssignedStaffOrderByCreatedDateDesc(user));
            list.addAll(requestRepository.findByRequestTypeOrderByCreatedDateDesc(RequestType.IT_SUPPORT));
        } else {
            return requestRepository.findByRequesterOrderByCreatedDateDesc(user);
        }

        return list.stream()
                .distinct()
                .sorted(Comparator.comparing(CampusRequest::getCreatedDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public Optional<CampusRequest> getRequestById(Long id) {
        return requestRepository.findById(id);
    }

    public List<ApprovalWorkflowLog> getWorkflowLogs(Long requestId) {
        return workflowLogRepository.findByRequestIdOrderByTimestampAsc(requestId);
    }
}
