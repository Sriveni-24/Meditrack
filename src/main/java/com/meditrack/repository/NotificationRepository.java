package com.meditrack.repository;

import com.meditrack.entity.Medicine;
import com.meditrack.entity.Notification;
import com.meditrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByMedicine_UserOrderByNotificationDateDesc(User user);

    List<Notification> findByMedicine_UserAndStatusOrderByNotificationDateDesc(User user, String status);

    boolean existsByMedicineAndStatus(Medicine medicine, String status);
}