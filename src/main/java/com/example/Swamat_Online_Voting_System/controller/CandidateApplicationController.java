
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.CandidateApplication;
import com.example.Swamat_Online_Voting_System.entity.Election;
import com.example.Swamat_Online_Voting_System.entity.Party;
import com.example.Swamat_Online_Voting_System.entity.User;

import com.example.Swamat_Online_Voting_System.repository.UserRepository;

import com.example.Swamat_Online_Voting_System.service.CandidateApplicationService;
import com.example.Swamat_Online_Voting_System.service.ElectionService;
import com.example.Swamat_Online_Voting_System.service.PartyService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CandidateApplicationController {

    private final CandidateApplicationService applicationService;
    private final ElectionService electionService;
    private final PartyService partyService;
    private final UserRepository userRepository;

    public CandidateApplicationController(
            CandidateApplicationService applicationService,
            ElectionService electionService,
            PartyService partyService,
            UserRepository userRepository) {

        this.applicationService = applicationService;
        this.electionService = electionService;
        this.partyService = partyService;
        this.userRepository = userRepository;
    }

    // Open Candidate Application Page
    @GetMapping("/candidate/apply")
    public String showApplicationPage(
            Model model,
            Authentication authentication) {

        User candidate = userRepository.findByEmail(
                authentication.getName()).orElse(null);

        if (candidate == null || !"CANDIDATE".equals(candidate.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("candidate", candidate);

        model.addAttribute("elections",
                electionService.getAllElections());

        // Load registered active political parties
        model.addAttribute("parties",
                partyService.getActiveParties());

        return "candidate/apply-election";
    }

    // Submit Candidate Application
    @PostMapping("/candidate/apply")
    public String submitApplication(
            @RequestParam Long electionId,
            @RequestParam Long partyId,
            @RequestParam String department,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User candidate = userRepository.findByEmail(
                authentication.getName()).orElse(null);

        if (candidate == null || !"CANDIDATE".equals(candidate.getRole())) {
            return "redirect:/login";
        }

        Election election = electionService
                .getElectionById(electionId).orElse(null);

        if (election == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Selected election was not found.");

            return "redirect:/candidate/apply";
        }

        if ("Completed".equals(election.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Applications for this election are closed.");

            return "redirect:/candidate/apply";
        }

        // Validate selected political party
        Party party = partyService.getPartyById(partyId).orElse(null);

        if (party == null || !"ACTIVE".equals(party.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please select a valid active political party.");

            return "redirect:/candidate/apply";
        }

        department = department == null ? "" : department.trim();

        if (department.isEmpty() || department.length() > 100) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please enter a valid department.");

            return "redirect:/candidate/apply";
        }

        if (applicationService.applicationExists(
                candidate.getId(), election.getId())) {

            redirectAttributes.addFlashAttribute(
                    "error", "You have already applied for this election.");

            return "redirect:/candidate/apply";
        }

        CandidateApplication application = new CandidateApplication();

        application.setUser(candidate);
        application.setElection(election);
        application.setParty(party);
        application.setDepartment(department);
        application.setStatus("PENDING");

        applicationService.saveApplication(application);

        redirectAttributes.addFlashAttribute(
                "success",
                "Your election application has been submitted successfully.");

        return "redirect:/candidate/apply";
    }
}
