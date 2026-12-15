
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.CandidateApplication;
import com.example.Swamat_Online_Voting_System.service.CandidateApplicationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminCandidateController {

    private final CandidateApplicationService applicationService;

    public AdminCandidateController(
            CandidateApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Display all candidate applications
    @GetMapping("/admin/candidates")
    public String manageCandidates(Model model) {

        model.addAttribute("applications",
                applicationService.getAllApplications());

        model.addAttribute("totalCandidates",
                applicationService.getTotalApplications());

        model.addAttribute("approvedCount",
                applicationService.getApprovedApplications());

        model.addAttribute("pendingCount",
                applicationService.getPendingApplications());

        model.addAttribute("rejectedCount",
                applicationService.getRejectedApplications());

        return "admin/manage-candidates";
    }

    // Approve candidate application
    @PostMapping("/admin/candidates/approve/{id}")
    public String approveCandidate(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            applicationService.updateApplicationStatus(id, "APPROVED");

            redirectAttributes.addFlashAttribute(
                    "success", "Candidate application approved successfully.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/candidates";
    }

    // Reject candidate application
    @PostMapping("/admin/candidates/reject/{id}")
    public String rejectCandidate(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            applicationService.updateApplicationStatus(id, "REJECTED");

            redirectAttributes.addFlashAttribute(
                    "success", "Candidate application rejected successfully.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/candidates";
    }

    // View candidate application details
    @GetMapping("/admin/candidates/view/{id}")
    public String viewCandidate(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        CandidateApplication application =
                applicationService.getApplicationById(id).orElse(null);

        if (application == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Candidate application not found.");

            return "redirect:/admin/candidates";
        }

        model.addAttribute("candidateApp", application);

        return "admin/view-candidate";
    }
}
