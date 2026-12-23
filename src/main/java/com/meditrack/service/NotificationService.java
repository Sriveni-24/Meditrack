package com.meditrack.service;

import com.meditrack.entity.Medicine;
import com.meditrack.entity.Notification;
import com.meditrack.entity.User;
import com.meditrack.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> getNotificationsForUser(User user) {
        return notificationRepository.findByMedicine_UserOrderByNotificationDateDesc(user);
    }

    public List<Notification> getUnreadNotificationsForUser(User user) {
        return notificationRepository.findByMedicine_UserAndStatusOrderByNotificationDateDesc(user, "UNREAD");
    }

    public void createNotificationIfNotExists(Medicine medicine, String message) {
        if (!notificationRepository.existsByMedicineAndStatus(medicine, "UNREAD")) {
            Notification notification = new Notification(medicine, message, LocalDate.now(), "UNREAD");
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public void markAsRead(Long notificationId, User user) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found."));
        if (!notification.getMedicine().getUser().getUserId().equals(user.getUserId())) {
            throw new SecurityException("You do not have permission to modify this notification.");
        }
        notification.setStatus("READ");
        notificationRepository.save(notification);
    }
}