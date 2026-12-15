
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.User;
import com.example.Swamat_Online_Voting_System.service.UserService;
import com.example.Swamat_Online_Voting_System.service.CandidatePhotoStorageService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final UserService userService;
    private final CandidatePhotoStorageService photoStorageService;

    public RegistrationController(
            UserService userService,
            CandidatePhotoStorageService photoStorageService) {

        this.userService = userService;
        this.photoStorageService = photoStorageService;
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String mobile,
            @RequestParam String gender,
            @RequestParam String role,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam(value = "profilePhoto", required = false)
            MultipartFile profilePhoto,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Preserve entered information if registration fails
        model.addAttribute("fullName", fullName);
        model.addAttribute("email", email);
        model.addAttribute("mobile", mobile);
        model.addAttribute("gender", gender);
        model.addAttribute("role", role);

        // Check password confirmation
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            return "register";
        }

        // Validate mobile number
        if (!mobile.matches("[0-9]{10}")) {
            model.addAttribute(
                    "error",
                    "Please enter a valid 10-digit mobile number."
            );
            return "register";
        }

        String savedPhotoFileName = null;

        try {

            // Candidate photo is mandatory
            if ("CANDIDATE".equals(role)) {

                if (profilePhoto == null || profilePhoto.isEmpty()) {
                    model.addAttribute(
                            "error",
                            "Please upload your candidate profile photo."
                    );
                    return "register";
                }

                // Save candidate photo
                savedPhotoFileName =
                        photoStorageService.savePhoto(profilePhoto);
            }

            // Create User object
            User user = new User();

            user.setFullName(fullName.trim());
            user.setEmail(email.trim());
            user.setMobile(mobile.trim());
            user.setGender(gender);
            user.setRole(role);
            user.setPassword(password);
            user.setCreatedAt(LocalDateTime.now());

            // Store photo filename in database
            user.setProfilePhoto(savedPhotoFileName);

            // Save user through UserService
            User savedUser;

            try {
                savedUser = userService.registerUser(user);

            } catch (RuntimeException exception) {

                // Remove uploaded photo if registration fails
                if (savedPhotoFileName != null) {
                    photoStorageService.deletePhoto(savedPhotoFileName);
                }

                throw exception;
            }

            // Generate SWAMAT ID using database ID
            String prefix = savedUser.getRole().equals("VOTER")
                    ? "SWV"
                    : "SWC";

            String swamatId = prefix
                    + String.format("%04d", savedUser.getId());

            // Format registration date
            String registrationDate = savedUser.getCreatedAt()
                    .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

            // Pass confirmation details to success page
            redirectAttributes.addFlashAttribute(
                    "fullName", savedUser.getFullName());

            redirectAttributes.addFlashAttribute(
                    "email", savedUser.getEmail());

            redirectAttributes.addFlashAttribute(
                    "mobile", savedUser.getMobile());

            redirectAttributes.addFlashAttribute(
                    "gender", savedUser.getGender());

            redirectAttributes.addFlashAttribute(
                    "role", savedUser.getRole());

            redirectAttributes.addFlashAttribute(
                    "registrationDate", registrationDate);

            redirectAttributes.addFlashAttribute(
                    "swamatId", swamatId);

            return "redirect:/registration-success";

        } catch (RuntimeException exception) {

            model.addAttribute("error", exception.getMessage());

            return "register";
        }
    }
}
