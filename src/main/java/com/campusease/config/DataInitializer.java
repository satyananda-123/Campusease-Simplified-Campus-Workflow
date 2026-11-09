package com.campusease.config;

import com.campusease.dto.RequestSubmissionDto;
import com.campusease.dto.WorkflowActionDto;
import com.campusease.model.*;
import com.campusease.repository.FacilityRepository;
import com.campusease.repository.UserRepository;
import com.campusease.service.FacilityService;
import com.campusease.service.RequestWorkflowService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FacilityRepository facilityRepository;
    private final PasswordEncoder passwordEncoder;
    private final RequestWorkflowService requestWorkflowService;
    private final FacilityService facilityService;

    public DataInitializer(UserRepository userRepository,
                           FacilityRepository facilityRepository,
                           PasswordEncoder passwordEncoder,
                           RequestWorkflowService requestWorkflowService,
                           FacilityService facilityService) {
        this.userRepository = userRepository;
        this.facilityRepository = facilityRepository;
        this.passwordEncoder = passwordEncoder;
        this.requestWorkflowService = requestWorkflowService;
        this.facilityService = facilityService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return; // Data already initialized
        }

        String defaultPass = passwordEncoder.encode("password123");

        // Seed Users
        User admin = userRepository.save(new User("System Admin", "admin@campusease.edu", defaultPass, Role.ROLE_ADMIN, "IT Infrastructure", "+1-555-0100"));
        User principal = userRepository.save(new User("Dr. Robert Vance (Principal)", "principal@campusease.edu", defaultPass, Role.ROLE_PRINCIPAL, "Executive Management", "+1-555-0101"));
        User hod = userRepository.save(new User("Prof. Alan Turing (HOD)", "hod.cs@campusease.edu", defaultPass, Role.ROLE_HOD, "Computer Science", "+1-555-0102"));
        User faculty = userRepository.save(new User("Dr. Grace Hopper", "faculty.john@campusease.edu", defaultPass, Role.ROLE_FACULTY, "Computer Science", "+1-555-0103"));
        User student = userRepository.save(new User("Alex Mercer", "student.alex@campusease.edu", defaultPass, Role.ROLE_STUDENT, "Computer Science", "+1-555-0104"));
        User supervisor = userRepository.save(new User("David Miller (Supervisor)", "supervisor.david@campusease.edu", defaultPass, Role.ROLE_SUPERVISOR, "Estate & Facilities", "+1-555-0105"));
        User maintStaff = userRepository.save(new User("Bob Taylor (Maintenance)", "maint.bob@campusease.edu", defaultPass, Role.ROLE_MAINTENANCE_STAFF, "Maintenance Department", "+1-555-0106"));
        User itStaff = userRepository.save(new User("Sarah Jenkins (IT)", "it.sarah@campusease.edu", defaultPass, Role.ROLE_IT_STAFF, "IT Helpdesk", "+1-555-0107"));

        // Seed Facilities
        Facility aud = facilityRepository.save(new Facility("Grand Central Auditorium", FacilityCategory.AUDITORIUM, 500, "Block A, Ground Floor", "Surround Sound, Dual 4K Projectors, Stage Lighting, AC", "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=600"));
        Facility semA = facilityRepository.save(new Facility("Seminar Hall Alpha", FacilityCategory.SEMINAR_HALL, 150, "Block B, 2nd Floor", "HD Projector, Wireless Mics, Tiered Seating, Air Conditioned", "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?w=600"));
        Facility lab302 = facilityRepository.save(new Facility("Advanced Computing Lab 302", FacilityCategory.LAB, 60, "Block C, 3rd Floor", "60 High-spec Workstations, Gigabit Ethernet, Smart Board", "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=600"));
        Facility room101 = facilityRepository.save(new Facility("Interactive Classroom 101", FacilityCategory.CLASSROOM, 80, "Block A, 1st Floor", "Smart TV, Ergonomic Furniture, High Speed Wi-Fi", "https://images.unsplash.com/photo-1580582932707-520aed937b7b?w=600"));
        Facility confRoom = facilityRepository.save(new Facility("Executive Boardroom", FacilityCategory.CONFERENCE_ROOM, 30, "Admin Block, 4th Floor", "Video Conferencing System, Glassboard, Leather Chairs", "https://images.unsplash.com/photo-1431540015161-0bf868a2d407?w=600"));

        // 1. Event Request Workflow (Student -> Faculty -> HOD -> Principal)
        RequestSubmissionDto eventDto = new RequestSubmissionDto();
        eventDto.setTitle("Annual International AI & Tech Symposium 2026");
        eventDto.setDescription("A 2-day flagship tech conference featuring guest speakers from industry leaders, workshops, and hackathons.");
        eventDto.setRequestType(RequestType.EVENT);
        eventDto.setPriority(Priority.HIGH);
        eventDto.setLocation("Grand Central Auditorium");
        eventDto.setEstimatedCost(1200.00);

        CampusRequest eventReq = requestWorkflowService.createRequest(eventDto, student);

        // Step 1: Faculty Approval
        WorkflowActionDto action1 = new WorkflowActionDto();
        action1.setRequestId(eventReq.getId());
        action1.setAction("APPROVE");
        action1.setComments("Excellent proposal. Event aligns with departmental goals.");
        requestWorkflowService.processWorkflowAction(action1, faculty);

        // Step 2: HOD Approval
        WorkflowActionDto action2 = new WorkflowActionDto();
        action2.setRequestId(eventReq.getId());
        action2.setAction("APPROVE");
        action2.setComments("Budget allocated from department fund. Approved.");
        requestWorkflowService.processWorkflowAction(action2, hod);

        // 2. Maintenance Request (Student -> Maintenance Staff -> Completed with cost)
        RequestSubmissionDto maintDto = new RequestSubmissionDto();
        maintDto.setTitle("Broken Air Conditioner & Cooling Leak in Lab 302");
        maintDto.setDescription("AC unit is making loud noise and leaking water near workstation #14.");
        maintDto.setRequestType(RequestType.MAINTENANCE);
        maintDto.setPriority(Priority.URGENT);
        maintDto.setLocation("Block C, Room 302");
        maintDto.setAssetCategory("AC");

        CampusRequest maintReq = requestWorkflowService.createRequest(maintDto, student);

        // Assign Staff
        WorkflowActionDto assignMaint = new WorkflowActionDto();
        assignMaint.setRequestId(maintReq.getId());
        assignMaint.setAction("ASSIGN");
        assignMaint.setAssignedStaffId(maintStaff.getId());
        assignMaint.setComments("Assigned to Bob Taylor for immediate inspection.");
        requestWorkflowService.processWorkflowAction(assignMaint, supervisor);

        // Complete Maintenance
        WorkflowActionDto completeMaint = new WorkflowActionDto();
        completeMaint.setRequestId(maintReq.getId());
        completeMaint.setAction("COMPLETE");
        completeMaint.setResolutionNotes("Replaced damaged compressor coil and refilled refrigerant.");
        completeMaint.setActualCost(245.50);
        requestWorkflowService.processWorkflowAction(completeMaint, maintStaff);

        // 3. IT Helpdesk Request
        RequestSubmissionDto itDto = new RequestSubmissionDto();
        itDto.setTitle("Wi-Fi Access Point Offline in Seminar Hall Alpha");
        itDto.setDescription("Students unable to connect to Campus-Secure SSID during guest lecture.");
        itDto.setRequestType(RequestType.IT_SUPPORT);
        itDto.setPriority(Priority.HIGH);
        itDto.setLocation("Block B, Seminar Hall Alpha");
        itDto.setAssetCategory("Wi-Fi");

        CampusRequest itReq = requestWorkflowService.createRequest(itDto, faculty);

        // Assign IT Staff
        WorkflowActionDto assignIt = new WorkflowActionDto();
        assignIt.setRequestId(itReq.getId());
        assignIt.setAction("ASSIGN");
        assignIt.setAssignedStaffId(itStaff.getId());
        assignIt.setComments("Assigned to Sarah Jenkins.");
        requestWorkflowService.processWorkflowAction(assignIt, itStaff);

        // 4. Room Booking Request
        facilityService.createBooking(
                semA.getId(),
                faculty,
                LocalDateTime.now().plusDays(1).withHour(10).withMinute(0),
                LocalDateTime.now().plusDays(1).withHour(13).withMinute(0),
                "Department Research Seminar"
        );
    }
}
