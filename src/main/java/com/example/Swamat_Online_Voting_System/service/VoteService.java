
package com.example.Swamat_Online_Voting_System.service;

import com.example.Swamat_Online_Voting_System.entity.User;
import com.example.Swamat_Online_Voting_System.entity.Election;
import com.example.Swamat_Online_Voting_System.entity.Vote;
import com.example.Swamat_Online_Voting_System.repository.UserRepository;
import com.example.Swamat_Online_Voting_System.repository.ElectionRepository;
import com.example.Swamat_Online_Voting_System.repository.VoteRepository;
import com.example.Swamat_Online_Voting_System.repository.CandidateApplicationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class VoteService {

    private final VoteRepository voteRepository;
    private final UserRepository userRepository;
    private final ElectionRepository electionRepository;
    private final CandidateApplicationRepository candidateApplicationRepository;

    public VoteService(
            VoteRepository voteRepository,
            UserRepository userRepository,
            ElectionRepository electionRepository,
            CandidateApplicationRepository candidateApplicationRepository) {

        this.voteRepository = voteRepository;
        this.userRepository = userRepository;
        this.electionRepository = electionRepository;
        this.candidateApplicationRepository = candidateApplicationRepository;
    }

    @Transactional
    public Vote castVote(Long voterId, Long candidateId, Long electionId) {

        User voter = userRepository.findById(voterId)
                .orElseThrow(() -> new IllegalArgumentException("Voter not found."));

        User candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found."));

        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new IllegalArgumentException("Election not found."));

        if (!"VOTER".equalsIgnoreCase(voter.getRole())) {
            throw new IllegalStateException("Only voters can cast votes.");
        }

        if (!"CANDIDATE".equalsIgnoreCase(candidate.getRole())) {
            throw new IllegalStateException("Selected user is not a candidate.");
        }

        if (!"Ongoing".equalsIgnoreCase(election.getStatus())) {
            throw new IllegalStateException("Voting is not open for this election.");
        }

        boolean approvedCandidate =
                candidateApplicationRepository.findByUserId(candidateId)
                        .stream()
                        .anyMatch(application ->
                                application.getElection().getId().equals(electionId)
                                && "APPROVED".equalsIgnoreCase(application.getStatus()));

        if (!approvedCandidate) {
            throw new IllegalStateException(
                    "This candidate is not approved for the selected election.");
        }

        if (voteRepository.existsByVoterIdAndElectionId(voterId, electionId)) {
            throw new IllegalStateException(
                    "You have already voted in this election.");
        }

        Vote vote = new Vote();
        vote.setVoter(voter);
        vote.setCandidate(candidate);
        vote.setElection(election);

        return voteRepository.save(vote);
    }

    public Optional<Vote> getVoteById(Long voteId) {
        return voteRepository.findById(voteId);
    }
}
