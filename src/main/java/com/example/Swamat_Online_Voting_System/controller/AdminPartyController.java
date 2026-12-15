
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.Party;
import com.example.Swamat_Online_Voting_System.service.PartyService;
import com.example.Swamat_Online_Voting_System.service.PartySymbolStorageService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminPartyController {

    private final PartyService partyService;
    private final PartySymbolStorageService symbolStorageService;

    public AdminPartyController(
            PartyService partyService,
            PartySymbolStorageService symbolStorageService) {

        this.partyService = partyService;
        this.symbolStorageService = symbolStorageService;
    }

    // Open Party Management Page
    @GetMapping("/admin/parties")
    public String showParties(Model model) {

        model.addAttribute("parties", partyService.getAllParties());

        return "admin/manage-parties";
    }

    // Add New Party
    @PostMapping("/admin/add-party")
    public String addParty(
            @RequestParam String partyName,
            @RequestParam(required = false) String description,
            @RequestParam MultipartFile partySymbol,
            RedirectAttributes redirectAttributes) {

        String symbolFileName = null;

        try {

            if (partyName == null || partyName.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter a party name.");
            }

            symbolFileName = symbolStorageService.saveSymbol(partySymbol);

            Party party = new Party();

            party.setPartyName(partyName.trim());

            party.setDescription(
                    description == null ? "" : description.trim());

            party.setPartySymbol(symbolFileName);
            party.setStatus("ACTIVE");

            partyService.saveParty(party);

            redirectAttributes.addFlashAttribute(
                    "success", "Political party added successfully!");

        } catch (IllegalArgumentException exception) {

            if (symbolFileName != null) {
                symbolStorageService.deleteSymbol(symbolFileName);
            }

            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());

        } catch (Exception exception) {

            if (symbolFileName != null) {
                symbolStorageService.deleteSymbol(symbolFileName);
            }

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to add party. Please try again.");
        }

        return "redirect:/admin/parties";
    }

    // Open Edit Party Page
    @GetMapping("/admin/edit-party/{id}")
    public String showEditParty(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Party party = partyService.getPartyById(id).orElse(null);

        if (party == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Party not found.");

            return "redirect:/admin/parties";
        }

        model.addAttribute("party", party);

        return "admin/edit-party";
    }

    // Update Party
    @PostMapping("/admin/edit-party/{id}")
    public String updateParty(
            @PathVariable Long id,
            @RequestParam String partyName,
            @RequestParam(required = false) String description,
            @RequestParam String status,
            @RequestParam(required = false) MultipartFile partySymbol,
            RedirectAttributes redirectAttributes) {

        String newSymbolFileName = null;

        try {

            Party existingParty =
                    partyService.getPartyById(id).orElse(null);

            if (existingParty == null) {

                redirectAttributes.addFlashAttribute(
                        "error", "Party not found.");

                return "redirect:/admin/parties";
            }

            // Validate party name
            if (partyName == null || partyName.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter a party name.");
            }

            // Validate party status
            if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
                throw new IllegalArgumentException(
                        "Please select a valid party status.");
            }

            Party updatedParty = new Party();

            updatedParty.setPartyName(partyName.trim());

            updatedParty.setDescription(
                    description == null ? "" : description.trim());

            // Save selected party status
            updatedParty.setStatus(status);

            // Update symbol only when a new symbol is uploaded
            if (partySymbol != null && !partySymbol.isEmpty()) {

                newSymbolFileName =
                        symbolStorageService.saveSymbol(partySymbol);

                updatedParty.setPartySymbol(newSymbolFileName);

            } else {

                updatedParty.setPartySymbol(
                        existingParty.getPartySymbol());
            }

            // Update party details in database
            partyService.updateParty(id, updatedParty);

            // Delete old symbol after successful update
            if (newSymbolFileName != null
                    && existingParty.getPartySymbol() != null) {

                symbolStorageService.deleteSymbol(
                        existingParty.getPartySymbol());
            }

            redirectAttributes.addFlashAttribute(
                    "success", "Party details updated successfully!");

        } catch (IllegalArgumentException exception) {

            if (newSymbolFileName != null) {
                symbolStorageService.deleteSymbol(newSymbolFileName);
            }

            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());

            return "redirect:/admin/edit-party/" + id;

        } catch (Exception exception) {

            if (newSymbolFileName != null) {
                symbolStorageService.deleteSymbol(newSymbolFileName);
            }

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to update party. Please try again.");

            return "redirect:/admin/edit-party/" + id;
        }

        return "redirect:/admin/parties";
    }

    // Delete Party
    @PostMapping("/admin/delete-party/{id}")
    public String deleteParty(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            Party party = partyService.getPartyById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Party not found.")
                    );

            String symbolFileName = party.getPartySymbol();

            // Service checks candidate applications before deletion.
            partyService.deleteParty(id);

            // Delete symbol file only after successful database deletion.
            if (symbolFileName != null && !symbolFileName.isBlank()) {
                symbolStorageService.deleteSymbol(symbolFileName);
            }

            redirectAttributes.addFlashAttribute(
                    "success", "Political party deleted successfully!");

        } catch (IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "error", exception.getMessage());

        } catch (Exception exception) {

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to delete party. Please try again.");
        }

        return "redirect:/admin/parties";
    }
}
