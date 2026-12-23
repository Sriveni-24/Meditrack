package com.meditrack.repository;

import com.meditrack.entity.Medicine;
import com.meditrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByUserOrderByExpiryDateAsc(User user);

    List<Medicine> findByUserAndMedicineNameContainingIgnoreCase(User user, String medicineName);

    List<Medicine> findByUserAndExpiryDateBefore(User user, LocalDate date);

    List<Medicine> findByUserAndExpiryDateBetween(User user, LocalDate startDate, LocalDate endDate);
}