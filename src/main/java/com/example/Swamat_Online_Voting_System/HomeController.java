
package com.example.Swamat_Online_Voting_System;

import com.example.Swamat_Online_Voting_System.entity.Election;
import com.example.Swamat_Online_Voting_System.entity.User;
import com.example.Swamat_Online_Voting_System.entity.Vote;
import com.example.Swamat_Online_Voting_System.entity.CandidateApplication;

import com.example.Swamat_Online_Voting_System.repository.UserRepository;
import com.example.Swamat_Online_Voting_System.repository.VoteRepository;
import com.example.Swamat_Online_Voting_System.repository.CandidateApplicationRepository;

import com.example.Swamat_Online_Voting_System.service.ElectionService;
import com.example.Swamat_Online_Voting_System.service.ElectionResultService;
import com.example.Swamat_Online_Voting_System.service.CandidatePhotoStorageService;
import com.example.Swamat_Online_Voting_System.service.PartyService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@Controller
public class HomeController {

    private final ElectionService electionService;
    private final ElectionResultService electionResultService;
    private final UserRepository userRepository;
    private final VoteRepository voteRepository;
    private final CandidateApplicationRepository candidateApplicationRepository;
    private final CandidatePhotoStorageService candidatePhotoStorageService;
    private final PartyService partyService;

    public HomeController(
            ElectionService electionService,
            ElectionResultService electionResultService,
            UserRepository userRepository,
            VoteRepository voteRepository,
            CandidateApplicationRepository candidateApplicationRepository,
            CandidatePhotoStorageService candidatePhotoStorageService,
            PartyService partyService) {

        this.electionService = electionService;
        this.electionResultService = electionResultService;
        this.userRepository = userRepository;
        this.voteRepository = voteRepository;
        this.candidateApplicationRepository = candidateApplicationRepository;
        this.candidatePhotoStorageService = candidatePhotoStorageService;
        this.partyService = partyService;
    }

    // Home Page
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // Login Page
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Registration Page
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    // Registration Success Page
    @GetMapping("/registration-success")
    public String registrationSuccess() {
        return "registration-success";
    }

    // Voter My Votes Page
    @GetMapping("/voter/myvotes")
    public String myVotes(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> voterOptional =
                userRepository.findByEmail(authentication.getName());

        if (voterOptional.isEmpty()) {
            return "redirect:/login";
        }

        User voter = voterOptional.get();

        List<Vote> votes =
                voteRepository.findByVoterIdOrderByVotedAtDesc(voter.getId());

        model.addAttribute("voter", voter);
        model.addAttribute("votes", votes);
        model.addAttribute("totalVotes", votes.size());

        return "voter/myvotes";
    }

    // Voter Election Page
    @GetMapping("/voter/elections")
    public String elections(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> voterOptional =
                userRepository.findByEmail(authentication.getName());

        if (voterOptional.isEmpty()) {
            return "redirect:/login";
        }

        User voter = voterOptional.get();

        model.addAttribute("voter", voter);
        model.addAttribute("elections", electionService.getAllElections());

        return "voter/election";
    }

    // Voter Voting Page
    @GetMapping("/voter/voting")
    public String voting(
            Authentication authentication,
            @RequestParam Long electionId,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> voterOptional =
                userRepository.findByEmail(authentication.getName());

        if (voterOptional.isEmpty()) {
            return "redirect:/login";
        }

        Optional<Election> electionOptional =
                electionService.getElectionById(electionId);

        if (electionOptional.isEmpty()) {
            return "redirect:/voter/elections";
        }

        Election election = electionOptional.get();

        if (!"Ongoing".equalsIgnoreCase(election.getStatus())) {
            return "redirect:/voter/elections";
        }

        List<CandidateApplication> approvedCandidates =
                candidateApplicationRepository
                        .findByElectionIdAndStatusIgnoreCase(
                                electionId, "APPROVED");

        model.addAttribute("voter", voterOptional.get());
        model.addAttribute("election", election);
        model.addAttribute("approvedCandidates", approvedCandidates);

        return "voter/voting";
    }

    // Candidate Dashboard
    @GetMapping("/candidate/dashboard")
    public String candidateDashboard(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> candidateOptional =
                userRepository.findByEmail(authentication.getName());

        if (candidateOptional.isEmpty()) {
            return "redirect:/login";
        }

        User candidate = candidateOptional.get();

        List<CandidateApplication> candidateApplications =
                candidateApplicationRepository.findByUserId(candidate.getId());

        List<CandidateApplication> approvedApplications =
                candidateApplications.stream()
                        .filter(candidateApp ->
                                "APPROVED".equalsIgnoreCase(candidateApp.getStatus()))
                        .toList();

        long participatingElections = approvedApplications.size();

        long ongoingElections = approvedApplications.stream()
                .filter(candidateApp ->
                        "Ongoing".equalsIgnoreCase(
                                candidateApp.getElection().getStatus()))
                .count();

        long completedElections = approvedApplications.stream()
                .filter(candidateApp ->
                        "Completed".equalsIgnoreCase(
                                candidateApp.getElection().getStatus()))
                .count();

        String candidateSwamatId =
                "SWC" + String.format("%04d", candidate.getId());

        model.addAttribute("candidate", candidate);
        model.addAttribute("candidateSwamatId", candidateSwamatId);
        model.addAttribute("candidateApplications", candidateApplications);
        model.addAttribute("participatingElections", participatingElections);
        model.addAttribute("ongoingElections", ongoingElections);
        model.addAttribute("completedElections", completedElections);

        return "candidate/candidate-dashboard";
    }

    // Candidate Profile
    @GetMapping("/candidate/profile")
    public String candidateProfile(
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> candidateOptional =
                userRepository.findByEmail(authentication.getName());

        if (candidateOptional.isEmpty()) {
            return "redirect:/login";
        }

        User candidate = candidateOptional.get();

        if (!"CANDIDATE".equalsIgnoreCase(candidate.getRole())) {
            return "redirect:/login";
        }

        List<CandidateApplication> applications =
                candidateApplicationRepository.findByUserId(candidate.getId());

        long participatingElections = applications.stream()
                .filter(candidateApp ->
                        "APPROVED".equalsIgnoreCase(candidateApp.getStatus()))
                .count();

        String candidateSwamatId =
                "SWC" + String.format("%04d", candidate.getId());

        model.addAttribute("candidate", candidate);
        model.addAttribute("candidateSwamatId", candidateSwamatId);
        model.addAttribute("participatingElections", participatingElections);

        return "candidate/candidate-profile";
    }

    // Update Candidate Profile Photo
    @PostMapping("/candidate/profile/photo")
    public String updateCandidatePhoto(
            Authentication authentication,
            @RequestParam("profilePhoto") MultipartFile profilePhoto,
            RedirectAttributes redirectAttributes) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> candidateOptional =
                userRepository.findByEmail(authentication.getName());

        if (candidateOptional.isEmpty()) {
            return "redirect:/login";
        }

        User candidate = candidateOptional.get();

        if (!"CANDIDATE".equalsIgnoreCase(candidate.getRole())) {
            return "redirect:/login";
        }

        String oldPhoto = candidate.getProfilePhoto();
        String newPhoto = null;

        try {

            newPhoto = candidatePhotoStorageService.savePhoto(profilePhoto);

            candidate.setProfilePhoto(newPhoto);
            userRepository.save(candidate);

        } catch (Exception exception) {

            if (newPhoto != null) {
                candidatePhotoStorageService.deletePhoto(newPhoto);
            }

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception instanceof IllegalArgumentException
                            ? exception.getMessage()
                            : "Unable to update your profile photo. Please try again."
            );

            return "redirect:/candidate/profile";
        }

        if (oldPhoto != null && !oldPhoto.isBlank()) {
            try {
                candidatePhotoStorageService.deletePhoto(oldPhoto);
            } catch (RuntimeException exception) {
                // Keep the newly saved photo even if old-file cleanup fails
            }
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your profile photo has been updated successfully."
        );

        return "redirect:/candidate/profile";
    }

    // Candidate Results
    @GetMapping("/candidate/results")
    public String electionResults(
            Authentication authentication,
            @RequestParam(required = false) Long electionId,
            Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> candidateOptional =
                userRepository.findByEmail(authentication.getName());

        if (candidateOptional.isEmpty()) {
            return "redirect:/login";
        }

        User candidate = candidateOptional.get();

        List<CandidateApplication> approvedApplications =
                candidateApplicationRepository.findByUserId(candidate.getId())
                        .stream()
                        .filter(candidateApp ->
                                "APPROVED".equalsIgnoreCase(candidateApp.getStatus()))
                        .toList();

        String candidateSwamatId =
                "SWC" + String.format("%04d", candidate.getId());

        model.addAttribute("candidate", candidate);
        model.addAttribute("candidateSwamatId", candidateSwamatId);
        model.addAttribute("approvedApplications", approvedApplications);

        if (approvedApplications.isEmpty()) {
            model.addAttribute("resultsAvailable", false);
            return "candidate/election-results";
        }

        Long selectedId = electionId;

        if (selectedId == null) {
            selectedId = approvedApplications.get(0).getElection().getId();
        }

        final Long electionToDisplay = selectedId;

        boolean isApprovedForElection = approvedApplications.stream()
                .anyMatch(candidateApp ->
                        candidateApp.getElection().getId().equals(electionToDisplay));

        if (!isApprovedForElection) {
            return "redirect:/candidate/results";
        }

        Optional<Election> selectedElectionOptional =
                electionService.getElectionById(selectedId);

        if (selectedElectionOptional.isEmpty()) {
            return "redirect:/candidate/results";
        }

        Election selectedElection = selectedElectionOptional.get();

        var results = electionResultService.getElectionResults(selectedId);

        model.addAttribute("selectedElectionId", selectedId);
        model.addAttribute("selectedElection", selectedElection);
        model.addAttribute("results", results);
        model.addAttribute("totalVotes",
                electionResultService.getTotalVotes(selectedId));
        model.addAttribute("totalCandidates", results.size());
        model.addAttribute("winner",
                electionResultService.getWinner(selectedId));
        model.addAttribute("resultsAvailable", true);

        return "candidate/election-results";
    }

    // Admin Dashboard - Dynamic Statistics
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {

        List<User> users = userRepository.findAll();

        long totalVoters = users.stream()
                .filter(user -> "VOTER".equalsIgnoreCase(user.getRole()))
                .count();

        long totalCandidates = users.stream()
                .filter(user -> "CANDIDATE".equalsIgnoreCase(user.getRole()))
                .count();

        model.addAttribute("elections", electionService.getAllElections());
        model.addAttribute("totalElections", electionService.getTotalElections());
        model.addAttribute("totalVoters", totalVoters);
        model.addAttribute("totalCandidates", totalCandidates);
        model.addAttribute("totalVotes", voteRepository.count());

        return "admin/admin-dashboard";
    }

    // Manage Elections
    @GetMapping("/admin/elections")
    public String manageElections(Model model) {

        List<Election> elections = electionService.getAllElections();

        model.addAttribute("elections", elections);
        model.addAttribute("totalElections", electionService.getTotalElections());

        // Count candidate applications for each election
        Map<Long, Long> candidateCounts = new HashMap<>();

        for (Election election : elections) {
            long count = candidateApplicationRepository
                    .countByElection_Id(election.getId());

            candidateCounts.put(election.getId(), count);
        }

        model.addAttribute("candidateCounts", candidateCounts);

        return "admin/manage-elections";
    }

    // Add Election Page
    @GetMapping("/admin/add-election")
    public String addElection(Model model) {

        model.addAttribute("parties", partyService.getActiveParties());

        return "admin/add-election";
    }

    // Admin Election Results
    @GetMapping("/admin/results")
    public String adminElectionResults(
            @RequestParam(required = false) Long electionId,
            Model model) {

        List<Election> elections = electionService.getAllElections();

        model.addAttribute("elections", elections);
        model.addAttribute("selectedElectionId", electionId);

        if (electionId != null) {

            Optional<Election> selectedElection =
                    electionService.getElectionById(electionId);

            if (selectedElection.isPresent()) {

                model.addAttribute("selectedElection", selectedElection.get());

                model.addAttribute(
                        "results",
                        electionResultService.getElectionResults(electionId));

                model.addAttribute(
                        "totalVotes",
                        electionResultService.getTotalVotes(electionId));

                model.addAttribute(
                        "winner",
                        electionResultService.getWinner(electionId));
            }
        }

        return "admin/election-results";
    }
}
