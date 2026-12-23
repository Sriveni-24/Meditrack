package com.meditrack.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "NOTIFICATIONS")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "NOTIFICATION_ID")
    private Long notificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MEDICINE_ID", nullable = false)
    private Medicine medicine;

    @Column(name = "MESSAGE", nullable = false, length = 255)
    private String message;

    @Column(name = "NOTIFICATION_DATE", nullable = false)
    private LocalDate notificationDate;

    @Column(name = "STATUS", nullable = false, length = 20)
    private String status = "UNREAD";

    public Notification() {}

    public Notification(Medicine medicine, String message, LocalDate notificationDate, String status) {
        this.medicine = medicine;
        this.message = message;
        this.notificationDate = notificationDate;
        this.status = status;
    }

    // Getters and Setters
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }

    public Medicine getMedicine() { return medicine; }
    public void setMedicine(Medicine medicine) { this.medicine = medicine; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDate getNotificationDate() { return notificationDate; }
    public void setNotificationDate(LocalDate notificationDate) { this.notificationDate = notificationDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}