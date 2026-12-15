
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.User;
import com.example.Swamat_Online_Voting_System.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminPasswordController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminPasswordController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Open Change Password Page
    @GetMapping("/admin/change-password")
    public String changePasswordPage() {
        return "admin/change-password";
    }

    // Update Admin Password
    @PostMapping("/admin/change-password")
    public String updatePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication authentication,
            HttpServletRequest request,
            Model model) {

        String email = authentication.getName();

        User admin = userRepository.findByEmail(email)
                .orElse(null);

        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            model.addAttribute("error", "Admin account not found.");
            return "admin/change-password";
        }

        // Verify Current Password
        if (!passwordEncoder.matches(
                currentPassword, admin.getPassword())) {

            model.addAttribute("error",
                    "Current password is incorrect.");

            return "admin/change-password";
        }

        // Check New Password
        if (newPassword.length() < 8
                || !newPassword.matches(
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)"
                + "(?=.*[@#$%^&+=!]).{8,}$")) {

            model.addAttribute("error",
                    "Password must contain uppercase, lowercase, "
                    + "number and special character, with at least 8 characters.");

            return "admin/change-password";
        }

        // Check Confirmation
        if (!newPassword.equals(confirmPassword)) {

            model.addAttribute("error",
                    "New password and confirm password do not match.");

            return "admin/change-password";
        }

        // Prevent Same Password
        if (passwordEncoder.matches(
                newPassword, admin.getPassword())) {

            model.addAttribute("error",
                    "New password must be different from current password.");

            return "admin/change-password";
        }

        // Encode and Save New Password
        admin.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(admin);

        // Invalidate Current Session
        SecurityContextHolder.clearContext();

        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }

        // Redirect to Login
        return "redirect:/login?passwordChanged=true";
    }
}
