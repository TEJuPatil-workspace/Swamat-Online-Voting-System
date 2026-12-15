
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.User;
import com.example.Swamat_Online_Voting_System.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Controller
public class AdminVoterController {

    private final UserRepository userRepository;

    public AdminVoterController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Manage Voters
    @GetMapping("/admin/voters")
    public String manageVoters(Model model) {

        List<User> voters = userRepository.findAll()
                .stream()
                .filter(user -> "VOTER".equalsIgnoreCase(user.getRole()))
                .toList();

        model.addAttribute("voters", voters);
        model.addAttribute("totalVoters", voters.size());

        return "admin/manage-voters";
    }

    // View Voter Details
    @GetMapping("/admin/voter/{id}")
    public String viewVoter(
            @PathVariable Long id,
            Model model) {

        Optional<User> voter = userRepository.findById(id);

        if (voter.isEmpty() ||
                !"VOTER".equalsIgnoreCase(voter.get().getRole())) {
            return "redirect:/admin/voters";
        }

        model.addAttribute("voter", voter.get());

        return "admin/view-voter";
    }
}
