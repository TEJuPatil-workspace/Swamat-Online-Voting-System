package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.Election;
import com.example.Swamat_Online_Voting_System.entity.Party;
import com.example.Swamat_Online_Voting_System.service.ElectionService;
import com.example.Swamat_Online_Voting_System.service.PartyService;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminElectionController {

    private final ElectionService electionService;
    private final PartyService partyService;

    public AdminElectionController(
            ElectionService electionService,
            PartyService partyService) {

        this.electionService = electionService;
        this.partyService = partyService;
    }

    // Add New Election
    @PostMapping("/admin/add-election")
    public String addElection(
            @RequestParam String electionName,
            @RequestParam String electionType,
            @RequestParam String description,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam String eligibleGroup,
            @RequestParam Integer positions,
            @RequestParam(name = "partyIds", required = false) Set<Long> partyIds,
            RedirectAttributes redirectAttributes) {

        if (electionName.trim().isEmpty()
                || electionType.trim().isEmpty()
                || description.trim().isEmpty()
                || eligibleGroup.trim().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Please fill in all required election details.");

            return "redirect:/admin/add-election";
        }

        if (electionName.length() > 150
                || electionType.length() > 150
                || eligibleGroup.length() > 150) {

            redirectAttributes.addFlashAttribute(
                    "error", "Election details exceed the allowed length.");

            return "redirect:/admin/add-election";
        }

        if (endDate.isBefore(startDate)) {
            redirectAttributes.addFlashAttribute(
                    "error", "End date cannot be before start date.");

            return "redirect:/admin/add-election";
        }

        if (positions < 1 || positions > 20) {
            redirectAttributes.addFlashAttribute(
                    "error", "Number of positions must be between 1 and 20.");

            return "redirect:/admin/add-election";
        }

        if (partyIds == null || partyIds.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please select at least one political party.");

            return "redirect:/admin/add-election";
        }

        Set<Party> selectedParties = new LinkedHashSet<>();

        for (Long partyId : partyIds) {

            Party party = partyService.getPartyById(partyId).orElse(null);

            if (party == null || !"ACTIVE".equals(party.getStatus())) {
                redirectAttributes.addFlashAttribute(
                        "error", "One or more selected parties are invalid or inactive.");

                return "redirect:/admin/add-election";
            }

            selectedParties.add(party);
        }

        Election election = new Election();

        election.setElectionName(electionName.trim());
        election.setElectionType(electionType.trim());
        election.setDescription(description.trim());
        election.setStartDate(startDate);
        election.setEndDate(endDate);
        election.setEligibleGroup(eligibleGroup.trim());
        election.setPositions(positions);
        election.setParties(selectedParties);

        electionService.saveElection(election);

        redirectAttributes.addFlashAttribute(
                "success", "Election created successfully!");

        return "redirect:/admin/elections";
    }

    // Open Edit Election Page
    @GetMapping("/admin/edit-election/{id}")
    public String showEditElection(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Election election = electionService.getElectionById(id).orElse(null);

        if (election == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Election not found.");

            return "redirect:/admin/elections";
        }

        model.addAttribute("election", election);

        // Load active parties
        model.addAttribute("parties", partyService.getActiveParties());

        // Load IDs of parties already assigned to this election
        Set<Long> selectedPartyIds = new LinkedHashSet<>();

        if (election.getParties() != null) {
            for (Party party : election.getParties()) {
                selectedPartyIds.add(party.getId());
            }
        }

        model.addAttribute("selectedPartyIds", selectedPartyIds);

        return "admin/edit-election";
    }

    // Update Election
    @PostMapping("/admin/edit-election/{id}")
    public String updateElection(
            @PathVariable Long id,
            @RequestParam String electionName,
            @RequestParam String electionType,
            @RequestParam String description,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam String eligibleGroup,
            @RequestParam Integer positions,
            @RequestParam(name = "partyIds", required = false) Set<Long> partyIds,
            RedirectAttributes redirectAttributes) {

        Election election = electionService.getElectionById(id).orElse(null);

        if (election == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Election not found.");

            return "redirect:/admin/elections";
        }

        if (electionName.trim().isEmpty()
                || electionType.trim().isEmpty()
                || description.trim().isEmpty()
                || eligibleGroup.trim().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Please fill in all required election details.");

            return "redirect:/admin/edit-election/" + id;
        }

        if (electionName.length() > 150
                || electionType.length() > 150
                || eligibleGroup.length() > 150) {

            redirectAttributes.addFlashAttribute(
                    "error", "Election details exceed the allowed length.");

            return "redirect:/admin/edit-election/" + id;
        }

        if (endDate.isBefore(startDate)) {
            redirectAttributes.addFlashAttribute(
                    "error", "End date cannot be before start date.");

            return "redirect:/admin/edit-election/" + id;
        }

        if (positions < 1 || positions > 20) {
            redirectAttributes.addFlashAttribute(
                    "error", "Number of positions must be between 1 and 20.");

            return "redirect:/admin/edit-election/" + id;
        }

        if (partyIds == null || partyIds.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please select at least one political party.");

            return "redirect:/admin/edit-election/" + id;
        }

        Set<Party> selectedParties = new LinkedHashSet<>();

        for (Long partyId : partyIds) {

            Party party = partyService.getPartyById(partyId).orElse(null);

            if (party == null || !"ACTIVE".equals(party.getStatus())) {
                redirectAttributes.addFlashAttribute(
                        "error", "One or more selected parties are invalid or inactive.");

                return "redirect:/admin/edit-election/" + id;
            }

            selectedParties.add(party);
        }

        election.setElectionName(electionName.trim());
        election.setElectionType(electionType.trim());
        election.setDescription(description.trim());
        election.setStartDate(startDate);
        election.setEndDate(endDate);
        election.setEligibleGroup(eligibleGroup.trim());
        election.setPositions(positions);
        election.setParties(selectedParties);

        electionService.saveElection(election);

        redirectAttributes.addFlashAttribute(
                "success", "Election updated successfully!");

        return "redirect:/admin/elections";
    }
}