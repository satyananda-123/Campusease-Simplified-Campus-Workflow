package com.campusease.controller;

import com.campusease.dto.RequestSubmissionDto;
import com.campusease.model.*;
import com.campusease.service.FacilityService;
import com.campusease.service.NotificationService;
import com.campusease.service.RequestWorkflowService;
import com.campusease.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

@Controller
@RequestMapping("/facilities")
public class FacilityController {

    private final FacilityService facilityService;
    private final RequestWorkflowService requestWorkflowService;
    private final UserService userService;
    private final NotificationService notificationService;

    public FacilityController(FacilityService facilityService,
                              RequestWorkflowService requestWorkflowService,
                              UserService userService,
                              NotificationService notificationService) {
        this.facilityService = facilityService;
        this.requestWorkflowService = requestWorkflowService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public String showFacilitiesCatalog(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("facilities", facilityService.getAllFacilities());
        model.addAttribute("bookings", facilityService.getAllBookings());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "facilities/catalog";
    }

    @GetMapping("/book/{id}")
    public String showBookingForm(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        Facility facility = facilityService.getFacilityById(id)
                .orElseThrow(() -> new IllegalArgumentException("Facility not found"));

        RequestSubmissionDto dto = new RequestSubmissionDto();
        dto.setFacilityId(facility.getId());
        dto.setLocation(facility.getLocation() + " - " + facility.getName());
        dto.setRequestType(RequestType.ROOM_BOOKING);
        dto.setPriority(Priority.MEDIUM);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("facility", facility);
        model.addAttribute("requestDto", dto);
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "facilities/book";
    }

    @PostMapping("/book")
    public String submitBookingRequest(@AuthenticationPrincipal UserDetails userDetails,
                                       @Valid @ModelAttribute("requestDto") RequestSubmissionDto dto,
                                       BindingResult bindingResult,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        if (dto.getRequestType() == null) {
            dto.setRequestType(RequestType.ROOM_BOOKING);
        }
        if (dto.getPriority() == null) {
            dto.setPriority(Priority.MEDIUM);
        }

        if (bindingResult.hasErrors()) {
            Long facId = dto.getFacilityId() != null ? dto.getFacilityId() : 1L;
            Facility facility = facilityService.getFacilityById(facId).orElse(null);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("facility", facility);
            model.addAttribute("requestDto", dto);
            model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
            return "facilities/book";
        }

        if (dto.getStartTime() == null || dto.getEndTime() == null || !dto.getEndTime().isAfter(dto.getStartTime())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid start or end date/time selection. End time must be after start time.");
            return "redirect:/facilities/book/" + dto.getFacilityId();
        }

        boolean available = facilityService.isFacilityAvailable(dto.getFacilityId(), dto.getStartTime(), dto.getEndTime());
        if (!available) {
            redirectAttributes.addFlashAttribute("errorMessage", "Facility is already booked for the selected time window.");
            return "redirect:/facilities/book/" + dto.getFacilityId();
        }

        CampusRequest request = requestWorkflowService.createRequest(dto, currentUser);
        if (dto.getFacilityId() != null) {
            facilityService.createBooking(
                    dto.getFacilityId(),
                    request,
                    currentUser,
                    dto.getStartTime(),
                    dto.getEndTime(),
                    dto.getTitle(),
                    request.getStatus()
            );
        }

        redirectAttributes.addFlashAttribute("successMessage", "Facility booking request created: " + request.getRequestNumber());
        return "redirect:/requests/" + request.getId();
    }
}
