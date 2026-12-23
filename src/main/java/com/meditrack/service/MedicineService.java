package com.meditrack.service;

import com.meditrack.entity.Medicine;
import com.meditrack.entity.User;
import com.meditrack.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public List<Medicine> getMedicinesForUser(User user) {
        return medicineRepository.findByUserOrderByExpiryDateAsc(user);
    }

    public List<Medicine> searchMedicines(User user, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getMedicinesForUser(user);
        }
        return medicineRepository.findByUserAndMedicineNameContainingIgnoreCase(user, keyword.trim());
    }

    public Medicine getMedicineById(Long id, User user) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found."));
        if (!medicine.getUser().getUserId().equals(user.getUserId())) {
            throw new SecurityException("You do not have permission to access this medicine.");
        }
        return medicine;
    }

    public Medicine saveMedicine(Medicine medicine, User user) {
        medicine.setUser(user);
        if (medicine.getReminderDays() == null || medicine.getReminderDays() < 0) {
            medicine.setReminderDays(30);
        }
        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id, User user) {
        Medicine medicine = getMedicineById(id, user);
        medicineRepository.delete(medicine);
    }

    public String getExpiryStatus(Medicine medicine) {
        LocalDate today = LocalDate.now();
        
        if (medicine.getExpiryDate().isBefore(today)) {
            return "EXPIRED";
        }
        LocalDate warningDate = medicine.getExpiryDate().minusDays(medicine.getReminderDays());
        if (!today.isBefore(warningDate)) {
            return "EXPIRING_SOON";
        }
        return "VALID";
    }
}