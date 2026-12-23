package com.meditrack.controller;

import com.meditrack.entity.Medicine;
import com.meditrack.entity.Notification;
import com.meditrack.entity.User;
import com.meditrack.service.MedicineService;
import com.meditrack.service.NotificationService;
import com.meditrack.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    private final UserService userService;
    private final MedicineService medicineService;
    private final NotificationService notificationService;

    public DashboardController(UserService userService,
                               MedicineService medicineService,
                               NotificationService notificationService) {
        this.userService = userService;
        this.medicineService = medicineService;
        this.notificationService = notificationService;
    }

    @GetMapping({"/", "/dashboard"})
    public String showDashboard(@RequestParam(name = "keyword", required = false) String keyword,
                                Authentication authentication,
                                Model model) {
        User user = userService.findByEmail(authentication.getName());
        List<Medicine> allMedicines = medicineService.getMedicinesForUser(user);
        List<Medicine> displayedMedicines = (keyword != null && !keyword.trim().isEmpty())
                ? medicineService.searchMedicines(user, keyword)
                : allMedicines;

        long validCount = 0;
        long expiringSoonCount = 0;
        long expiredCount = 0;

        for (Medicine m : allMedicines) {
            String status = medicineService.getExpiryStatus(m);
            if ("EXPIRED".equals(status)) {
                expiredCount++;
            } else if ("EXPIRING_SOON".equals(status)) {
                expiringSoonCount++;
            } else {
                validCount++;
            }
        }

        Map<Long, String> statusMap = displayedMedicines.stream()
                .collect(Collectors.toMap(Medicine::getMedicineId, medicineService::getExpiryStatus));

        int unreadCount = notificationService.getUnreadNotificationsForUser(user).size();

        model.addAttribute("userName", user.getUserName());
        model.addAttribute("totalMedicines", allMedicines.size());
        model.addAttribute("validCount", validCount);
        model.addAttribute("expiringSoonCount", expiringSoonCount);
        model.addAttribute("expiredCount", expiredCount);
        model.addAttribute("medicines", displayedMedicines);
        model.addAttribute("statusMap", statusMap);
        model.addAttribute("keyword", keyword);
        model.addAttribute("unreadCount", unreadCount);

        return "dashboard";
    }

    @GetMapping("/notifications")
    public String showNotifications(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName());
        List<Notification> notifications = notificationService.getNotificationsForUser(user);
        model.addAttribute("notifications", notifications);
        return "notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markNotificationRead(@PathVariable("id") Long id, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        notificationService.markAsRead(id, user);
        return "redirect:/notifications";
    }

    @GetMapping("/reports")
    public String showReports(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName());
        List<Medicine> medicines = medicineService.getMedicinesForUser(user);
        Map<Long, String> statusMap = medicines.stream()
                .collect(Collectors.toMap(Medicine::getMedicineId, medicineService::getExpiryStatus));
        model.addAttribute("medicines", medicines);
        model.addAttribute("statusMap", statusMap);
        return "reports";
    }
}