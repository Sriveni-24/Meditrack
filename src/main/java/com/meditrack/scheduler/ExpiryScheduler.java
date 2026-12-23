package com.meditrack.scheduler;

import com.meditrack.entity.Medicine;
import com.meditrack.repository.MedicineRepository;
import com.meditrack.service.NotificationService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ExpiryScheduler {

    private final MedicineRepository medicineRepository;
    private final NotificationService notificationService;

    public ExpiryScheduler(MedicineRepository medicineRepository,
                           NotificationService notificationService) {
        this.medicineRepository = medicineRepository;
        this.notificationService = notificationService;
    }

    // Runs immediately on startup AND daily at 8:00 AM
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 0 8 * * ?")
    public void checkMedicineExpiries() {
        List<Medicine> allMedicines = medicineRepository.findAll();
        for (Medicine medicine : allMedicines) {
            checkSingleMedicine(medicine);
        }
    }

    // Call this anytime a medicine is added or updated
    public void checkSingleMedicine(Medicine medicine) {
        LocalDate today = LocalDate.now();
        LocalDate expiryDate = medicine.getExpiryDate();
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, expiryDate);

        if (daysUntilExpiry < 0) {
            String message = "EXPIRED: " + medicine.getMedicineName()
                    + " expired on " + expiryDate + ". Do not consume.";
            notificationService.createNotificationIfNotExists(medicine, message);
        } else if (daysUntilExpiry <= medicine.getReminderDays()) {
            String message = "EXPIRING SOON: " + medicine.getMedicineName()
                    + " expires in " + daysUntilExpiry + " day(s) (" + expiryDate + ").";
            notificationService.createNotificationIfNotExists(medicine, message);
        }
    }
}