package com.campusease.controller;

import com.campusease.dto.DashboardAnalyticsDto;
import com.campusease.model.User;
import com.campusease.service.AnalyticsService;
import com.campusease.service.NotificationService;
import com.campusease.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;
    private final NotificationService notificationService;

    public AnalyticsController(AnalyticsService analyticsService,
                               UserService userService,
                               NotificationService notificationService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public String showAnalyticsPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        DashboardAnalyticsDto analytics = analyticsService.getExecutiveAnalytics();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("analytics", analytics);
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "analytics/principal_dashboard";
    }

    @GetMapping("/api/data")
    @ResponseBody
    public ResponseEntity<DashboardAnalyticsDto> getAnalyticsApiData() {
        return ResponseEntity.ok(analyticsService.getExecutiveAnalytics());
    }
}
