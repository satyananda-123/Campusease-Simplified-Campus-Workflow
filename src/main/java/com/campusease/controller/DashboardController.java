package com.campusease.controller;

import com.campusease.dto.DashboardAnalyticsDto;
import com.campusease.model.CampusRequest;
import com.campusease.model.Role;
import com.campusease.model.User;
import com.campusease.service.AnalyticsService;
import com.campusease.service.NotificationService;
import com.campusease.service.RequestWorkflowService;
import com.campusease.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final UserService userService;
    private final RequestWorkflowService requestWorkflowService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;

    public DashboardController(UserService userService,
                               RequestWorkflowService requestWorkflowService,
                               AnalyticsService analyticsService,
                               NotificationService notificationService) {
        this.userService = userService;
        this.requestWorkflowService = requestWorkflowService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";

        User currentUser = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));

        List<CampusRequest> userRequests = requestWorkflowService.getRequestsForUser(currentUser);
        model.addAttribute("userRequests", userRequests);

        if (currentUser.getRole() == Role.ROLE_PRINCIPAL || currentUser.getRole() == Role.ROLE_ADMIN) {
            DashboardAnalyticsDto analytics = analyticsService.getExecutiveAnalytics();
            model.addAttribute("analytics", analytics);
            return "dashboard/principal_dashboard";
        }

        return "dashboard/dashboard";
    }
}
