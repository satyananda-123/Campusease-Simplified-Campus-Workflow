package com.campusease.controller;

import com.campusease.dto.RequestSubmissionDto;
import com.campusease.model.CampusRequest;
import com.campusease.model.Priority;
import com.campusease.model.RequestType;
import com.campusease.model.User;
import com.campusease.service.NotificationService;
import com.campusease.service.RequestWorkflowService;
import com.campusease.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/ithelpdesk")
public class ITHelpdeskController {

    private final RequestWorkflowService requestWorkflowService;
    private final UserService userService;
    private final NotificationService notificationService;

    public ITHelpdeskController(RequestWorkflowService requestWorkflowService,
                                UserService userService,
                                NotificationService notificationService) {
        this.requestWorkflowService = requestWorkflowService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public String showTicketBoard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        List<CampusRequest> itTickets = requestWorkflowService.getRequestsForUser(currentUser).stream()
                .filter(r -> r.getRequestType() == RequestType.IT_SUPPORT)
                .toList();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("tickets", itTickets);
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "itdesk/tickets";
    }

    @GetMapping("/create")
    public String showCreateTicketForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        List<String> itCategories = Arrays.asList(
                "Wi-Fi Issues", "Computer Hardware Issues", "Network Connectivity", "Software Installation / License", "Smart Classroom Audio/Visual"
        );

        RequestSubmissionDto dto = new RequestSubmissionDto();
        dto.setRequestType(RequestType.IT_SUPPORT);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("requestDto", dto);
        model.addAttribute("itCategories", itCategories);
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "itdesk/create";
    }

    @PostMapping("/create")
    public String submitTicket(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute("requestDto") RequestSubmissionDto dto,
                               RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        dto.setRequestType(RequestType.IT_SUPPORT);
        CampusRequest created = requestWorkflowService.createRequest(dto, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "IT Ticket created successfully with ID: " + created.getRequestNumber());
        return "redirect:/requests/" + created.getId();
    }
}
