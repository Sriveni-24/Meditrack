package com.meditrack.controller;

import com.meditrack.entity.Medicine;
import com.meditrack.entity.User;
import com.meditrack.scheduler.ExpiryScheduler;
import com.meditrack.service.MedicineService;
import com.meditrack.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/medicines")
public class MedicineController {

    private final MedicineService medicineService;
    private final UserService userService;
    private final ExpiryScheduler expiryScheduler; // Add this

    public MedicineController(MedicineService medicineService,
                              UserService userService,
                              ExpiryScheduler expiryScheduler) { // Add this
        this.medicineService = medicineService;
        this.userService = userService;
        this.expiryScheduler = expiryScheduler;
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Medicine medicine = new Medicine();
        medicine.setReminderDays(30);
        model.addAttribute("medicine", medicine);
        return "add-medicine";
    }

    @PostMapping("/add")
    public String addMedicine(@ModelAttribute Medicine medicine, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        medicineService.saveMedicine(medicine, user);
        expiryScheduler.checkSingleMedicine(medicine); // Generates alert immediately
        return "redirect:/dashboard";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName());
        Medicine medicine = medicineService.getMedicineById(id, user);
        model.addAttribute("medicine", medicine);
        return "edit-medicine";
    }

    @PostMapping("/edit/{id}")
    public String updateMedicine(@PathVariable Long id,
                                 @ModelAttribute Medicine updatedMedicine,
                                 Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        Medicine existing = medicineService.getMedicineById(id, user);
        existing.setMedicineName(updatedMedicine.getMedicineName());
        existing.setQuantity(updatedMedicine.getQuantity());
        existing.setManufacturingDate(updatedMedicine.getManufacturingDate());
        existing.setExpiryDate(updatedMedicine.getExpiryDate());
        existing.setReminderDays(updatedMedicine.getReminderDays());
        medicineService.saveMedicine(existing, user);
        expiryScheduler.checkSingleMedicine(existing); // Generates alert immediately
        return "redirect:/dashboard";
    }

    @PostMapping("/delete/{id}")
    public String deleteMedicine(@PathVariable Long id, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        medicineService.deleteMedicine(id, user);
        return "redirect:/dashboard";
    }
}