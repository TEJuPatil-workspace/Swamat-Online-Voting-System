
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.service.ElectionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminDeleteElectionController {

    private final ElectionService electionService;

    public AdminDeleteElectionController(ElectionService electionService) {
        this.electionService = electionService;
    }

    @PostMapping("/admin/delete-election/{id}")
    public String deleteElection(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (electionService.getElectionById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Election not found."
            );
            return "redirect:/admin/elections";
        }

        electionService.deleteElection(id);

        redirectAttributes.addFlashAttribute(
                "success", "Election deleted successfully!"
        );

        return "redirect:/admin/elections";
    }
}
