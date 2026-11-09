package com.campusease.controller;

import com.campusease.dto.RequestSubmissionDto;
import com.campusease.dto.WorkflowActionDto;
import com.campusease.model.*;
import com.campusease.service.FacilityService;
import com.campusease.service.NotificationService;
import com.campusease.service.RequestWorkflowService;
import com.campusease.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/requests")
public class RequestController {

    private final RequestWorkflowService requestWorkflowService;
    private final UserService userService;
    private final FacilityService facilityService;
    private final NotificationService notificationService;

    public RequestController(RequestWorkflowService requestWorkflowService,
                             UserService userService,
                             FacilityService facilityService,
                             NotificationService notificationService) {
        this.requestWorkflowService = requestWorkflowService;
        this.userService = userService;
        this.facilityService = facilityService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public String listRequests(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("requests", requestWorkflowService.getRequestsForUser(currentUser));
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "requests/list";
    }

    @GetMapping("/create")
    public String showCreateForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("requestDto", new RequestSubmissionDto());
        model.addAttribute("requestTypes", RequestType.values());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("facilities", facilityService.getAllFacilities());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "requests/create";
    }

    @PostMapping("/create")
    public String createRequest(@AuthenticationPrincipal UserDetails userDetails,
                                @Valid @ModelAttribute("requestDto") RequestSubmissionDto dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();

        if (dto.getRequestType() == RequestType.ROOM_BOOKING && dto.getFacilityId() != null) {
            if (dto.getStartTime() == null || dto.getEndTime() == null || dto.getStartTime().isAfter(dto.getEndTime())) {
                result.rejectValue("startTime", "invalid.dates", "Please specify valid start and end times for the room booking.");
            } else if (!facilityService.isFacilityAvailable(dto.getFacilityId(), dto.getStartTime(), dto.getEndTime())) {
                result.rejectValue("facilityId", "facility.unavailable", "The selected facility is already booked for this time window.");
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("requestTypes", RequestType.values());
            model.addAttribute("priorities", Priority.values());
            model.addAttribute("facilities", facilityService.getAllFacilities());
            return "requests/create";
        }

        CampusRequest created = requestWorkflowService.createRequest(dto, currentUser);

        if (dto.getRequestType() == RequestType.ROOM_BOOKING && dto.getFacilityId() != null && dto.getStartTime() != null && dto.getEndTime() != null) {
            facilityService.createBooking(
                    dto.getFacilityId(),
                    created,
                    currentUser,
                    dto.getStartTime(),
                    dto.getEndTime(),
                    dto.getTitle(),
                    created.getStatus()
            );
        }

        redirectAttributes.addFlashAttribute("successMessage", "Request submitted successfully with ID: " + created.getRequestNumber());
        return "redirect:/requests/" + created.getId();
    }

    @GetMapping("/{id}")
    public String viewRequestDetail(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        CampusRequest request = requestWorkflowService.getRequestById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Request ID"));

        List<ApprovalWorkflowLog> logs = requestWorkflowService.getWorkflowLogs(id);
        List<User> maintenanceStaff = userService.getUsersByRole(Role.ROLE_MAINTENANCE_STAFF);
        List<User> itStaff = userService.getUsersByRole(Role.ROLE_IT_STAFF);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("request", request);
        model.addAttribute("workflowLogs", logs);
        model.addAttribute("maintenanceStaff", maintenanceStaff);
        model.addAttribute("itStaff", itStaff);
        model.addAttribute("actionDto", new WorkflowActionDto());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "requests/detail";
    }

    @PostMapping("/action")
    public String processAction(@ModelAttribute("actionDto") WorkflowActionDto actionDto,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();

        try {
            CampusRequest updated = requestWorkflowService.processWorkflowAction(actionDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Action '" + actionDto.getAction() + "' executed successfully for request " + updated.getRequestNumber());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Workflow Action failed: " + e.getMessage());
        }

        return "redirect:/requests/" + actionDto.getRequestId();
    }
}
