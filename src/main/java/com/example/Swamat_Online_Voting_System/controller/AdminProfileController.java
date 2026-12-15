
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.User;
import com.example.Swamat_Online_Voting_System.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AdminProfileController {

    private final UserRepository userRepository;

    public AdminProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Display Admin Profile
    @GetMapping("/admin/profile")
    public String adminProfile(Authentication authentication, Model model) {

        User admin = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("admin", admin);

        return "admin/admin-profile";
    }

    // Update Admin Profile
    @PostMapping("/admin/profile")
    public String updateAdminProfile(
            @RequestParam String fullName,
            @RequestParam String mobile,
            @RequestParam String gender,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        User admin = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        fullName = fullName.trim();
        mobile = mobile.trim();

        if (fullName.isEmpty()) {
            model.addAttribute("admin", admin);
            model.addAttribute("error", "Full name is required.");
            return "admin/admin-profile";
        }

        if (!mobile.matches("^[0-9]{10}$")) {
            model.addAttribute("admin", admin);
            model.addAttribute("error", "Enter a valid 10-digit mobile number.");
            return "admin/admin-profile";
        }

        Optional<User> existingUser = userRepository.findByMobile(mobile);

        if (existingUser.isPresent()
                && !existingUser.get().getId().equals(admin.getId())) {

            model.addAttribute("admin", admin);
            model.addAttribute("error", "This mobile number is already registered.");
            return "admin/admin-profile";
        }

        if (gender == null ||
                !(gender.equals("Male") || gender.equals("Female")
                        || gender.equals("Other"))) {

            model.addAttribute("admin", admin);
            model.addAttribute("error", "Please select a valid gender.");
            return "admin/admin-profile";
        }

        admin.setFullName(fullName);
        admin.setMobile(mobile);
        admin.setGender(gender);

        userRepository.save(admin);

        redirectAttributes.addFlashAttribute(
                "success", "Your profile has been updated successfully.");

        return "redirect:/admin/profile";
    }
}
