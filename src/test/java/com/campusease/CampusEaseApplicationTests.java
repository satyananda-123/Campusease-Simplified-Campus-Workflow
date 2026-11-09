package com.campusease;

import com.campusease.dto.RequestSubmissionDto;
import com.campusease.dto.WorkflowActionDto;
import com.campusease.model.*;
import com.campusease.repository.UserRepository;
import com.campusease.service.RequestWorkflowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("h2")
class CampusEaseApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RequestWorkflowService requestWorkflowService;

    @Autowired
    private com.campusease.service.FacilityService facilityService;

    @Autowired
    private com.campusease.repository.FacilityRepository facilityRepository;

    @Autowired
    private com.campusease.repository.FacilityBookingRepository bookingRepository;

    @Test
    void testRoomBookingWorkflowAndOverlapCheck() {
        User faculty = userRepository.findByEmail("faculty.john@campusease.edu").orElseThrow();
        User hod = userRepository.findByEmail("hod.cs@campusease.edu").orElseThrow();
        User principal = userRepository.findByEmail("principal@campusease.edu").orElseThrow();

        Facility facility = facilityRepository.findAll().get(0);
        java.time.LocalDateTime start = java.time.LocalDateTime.now().plusDays(5).withHour(14).withMinute(0).withSecond(0).withNano(0);
        java.time.LocalDateTime end = start.plusHours(2);

        // 1. Check availability
        assertTrue(facilityService.isFacilityAvailable(facility.getId(), start, end));

        // 2. Submit Room Booking Request
        RequestSubmissionDto dto = new RequestSubmissionDto();
        dto.setTitle("Quantum Computing Research Workshop");
        dto.setDescription("Workshop for advanced computing students.");
        dto.setRequestType(RequestType.ROOM_BOOKING);
        dto.setPriority(Priority.HIGH);
        dto.setFacilityId(facility.getId());
        dto.setStartTime(start);
        dto.setEndTime(end);

        CampusRequest req = requestWorkflowService.createRequest(dto, faculty);
        FacilityBooking booking = facilityService.createBooking(facility.getId(), req, faculty, start, end, dto.getTitle(), req.getStatus());

        assertNotNull(booking);
        assertEquals(facility.getId(), booking.getFacility().getId());
        assertEquals(req.getStatus(), booking.getStatus());

        // Pending booking should also block overlapping slot
        assertFalse(facilityService.isFacilityAvailable(facility.getId(), start.plusMinutes(15), end.minusMinutes(15)));

        // 3. HOD Approval -> sync status
        WorkflowActionDto actHOD = new WorkflowActionDto();
        actHOD.setRequestId(req.getId());
        actHOD.setAction("APPROVE");
        actHOD.setComments("HOD approved room booking.");
        req = requestWorkflowService.processWorkflowAction(actHOD, hod);

        FacilityBooking updatedBooking = bookingRepository.findByRequest(req).orElseThrow();
        assertEquals(Status.PENDING_PRINCIPAL, updatedBooking.getStatus());

        // 4. Principal Approval -> sync status to APPROVED
        WorkflowActionDto actPrincipal = new WorkflowActionDto();
        actPrincipal.setRequestId(req.getId());
        actPrincipal.setAction("APPROVE");
        actPrincipal.setComments("Principal approved room booking.");
        req = requestWorkflowService.processWorkflowAction(actPrincipal, principal);

        updatedBooking = bookingRepository.findByRequest(req).orElseThrow();
        assertEquals(Status.APPROVED, updatedBooking.getStatus());

        // 5. Overlapping slot check - should be unavailable for same time
        assertFalse(facilityService.isFacilityAvailable(facility.getId(), start.plusMinutes(30), end.plusMinutes(30)));
    }
}
