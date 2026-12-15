
package com.example.Swamat_Online_Voting_System.controller;

import com.example.Swamat_Online_Voting_System.entity.User;
import com.example.Swamat_Online_Voting_System.entity.Vote;
import com.example.Swamat_Online_Voting_System.repository.UserRepository;
import com.example.Swamat_Online_Voting_System.service.VoteService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class VoteController {

    private final VoteService voteService;
    private final UserRepository userRepository;

    public VoteController(
            VoteService voteService,
            UserRepository userRepository) {

        this.voteService = voteService;
        this.userRepository = userRepository;
    }

    // Submit Vote
    @PostMapping("/voter/cast-vote")
    public String castVote(
            @RequestParam Long electionId,
            @RequestParam Long candidateId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (authentication == null) {
            return "redirect:/login";
        }

        Optional<User> voterOptional =
                userRepository.findByEmail(authentication.getName());

        if (voterOptional.isEmpty()) {
            return "redirect:/login";
        }

        try {

            User voter = voterOptional.get();

            Vote savedVote = voteService.castVote(
                    voter.getId(),
                    candidateId,
                    electionId
            );

            redirectAttributes.addAttribute("voteId", savedVote.getId());

            return "redirect:/voter/voting-success";

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addAttribute("electionId", electionId);
            redirectAttributes.addFlashAttribute("voteError", e.getMessage());

            return "redirect:/voter/voting";

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addAttribute("electionId", electionId);
            redirectAttributes.addFlashAttribute(
                    "voteError",
                    "You have already voted in this election."
            );

            return "redirect:/voter/voting";
        }
    }

    // Display Voting Success Receipt
    @GetMapping("/voter/voting-success")
    @Transactional(readOnly = true)
    public String votingSuccess(
            @RequestParam Long voteId,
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

        Optional<Vote> voteOptional = voteService.getVoteById(voteId);

        if (voteOptional.isEmpty()) {
            return "redirect:/voter/myvotes";
        }

        Vote vote = voteOptional.get();

        if (!vote.getVoter().getId().equals(voter.getId())) {
            return "redirect:/voter/myvotes";
        }

        String voterSwamatId =
                "SWV" + String.format("%04d", voter.getId());

        model.addAttribute("voter", voter);
        model.addAttribute("voterSwamatId", voterSwamatId);
        model.addAttribute("vote", vote);

        return "voter/voting-success";
    }
}
