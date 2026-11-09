package com.campusease.controller;

import com.campusease.dto.RequestSubmissionDto;
import com.campusease.model.Priority;
import com.campusease.model.RequestType;
import com.campusease.model.User;
import com.campusease.repository.AssetMaintenanceHistoryRepository;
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
@RequestMapping("/maintenance")
public class MaintenanceController {

    private final RequestWorkflowService requestWorkflowService;
    private final UserService userService;
    private final AssetMaintenanceHistoryRepository historyRepository;
    private final NotificationService notificationService;

    public MaintenanceController(RequestWorkflowService requestWorkflowService,
                                 UserService userService,
                                 AssetMaintenanceHistoryRepository historyRepository,
                                 NotificationService notificationService) {
        this.requestWorkflowService = requestWorkflowService;
        this.userService = userService;
        this.historyRepository = historyRepository;
        this.notificationService = notificationService;
    }

    @GetMapping("/report")
    public String showReportForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        List<String> assetCategories = Arrays.asList(
                "Fan", "Light", "AC", "Projector", "Computer", "Wi-Fi", "Furniture", "Electrical Equipment", "Washroom", "Classroom"
        );

        RequestSubmissionDto dto = new RequestSubmissionDto();
        dto.setRequestType(RequestType.MAINTENANCE);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("requestDto", dto);
        model.addAttribute("assetCategories", assetCategories);
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "maintenance/report";
    }

    @PostMapping("/report")
    public String submitReport(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute("requestDto") RequestSubmissionDto dto,
                               RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        dto.setRequestType(RequestType.MAINTENANCE);
        var created = requestWorkflowService.createRequest(dto, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Maintenance Request created: " + created.getRequestNumber());
        return "redirect:/requests/" + created.getId();
    }

    @GetMapping("/history")
    public String showRepairHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername()).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("historyList", historyRepository.findAllByOrderByRepairDateDesc());
        model.addAttribute("totalCost", historyRepository.sumTotalMaintenanceCost());
        model.addAttribute("unreadNotificationCount", notificationService.getUnreadCount(currentUser));
        return "maintenance/history";
    }
}
