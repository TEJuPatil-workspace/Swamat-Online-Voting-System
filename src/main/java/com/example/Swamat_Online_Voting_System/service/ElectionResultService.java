
package com.example.Swamat_Online_Voting_System.service;

import com.example.Swamat_Online_Voting_System.dto.CandidateResultDTO;
import com.example.Swamat_Online_Voting_System.entity.CandidateApplication;
import com.example.Swamat_Online_Voting_System.repository.CandidateApplicationRepository;
import com.example.Swamat_Online_Voting_System.repository.VoteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ElectionResultService {

    private final CandidateApplicationRepository candidateApplicationRepository;
    private final VoteRepository voteRepository;

    public ElectionResultService(
            CandidateApplicationRepository candidateApplicationRepository,
            VoteRepository voteRepository) {

        this.candidateApplicationRepository = candidateApplicationRepository;
        this.voteRepository = voteRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidateResultDTO> getElectionResults(Long electionId) {

        List<CandidateApplication> applications =
                candidateApplicationRepository
                        .findByElectionIdAndStatusIgnoreCase(electionId, "APPROVED");

        long totalVotes = voteRepository.countByElectionId(electionId);

        List<CandidateResultDTO> results = new ArrayList<>();

        for (CandidateApplication application : applications) {

            Long candidateId = application.getUser().getId();
            String candidateName = application.getUser().getFullName();
            String department = application.getDepartment();

            long candidateVotes =
                    voteRepository.countByElectionIdAndCandidateId(
                            electionId, candidateId);

            double percentage = 0.0;

            if (totalVotes > 0) {
                percentage = (candidateVotes * 100.0) / totalVotes;
            }

            CandidateResultDTO result = new CandidateResultDTO(
                    candidateId,
                    candidateName,
                    department,
                    candidateVotes,
                    percentage
            );

            results.add(result);
        }

        return results;
    }

    public long getTotalVotes(Long electionId) {
        return voteRepository.countByElectionId(electionId);
    }

    @Transactional(readOnly = true)
    public CandidateResultDTO getWinner(Long electionId) {

        List<CandidateResultDTO> results = getElectionResults(electionId);

        if (results.isEmpty()) {
            return null;
        }

        long highestVotes = results.stream()
                .mapToLong(CandidateResultDTO::getVoteCount)
                .max()
                .orElse(0);

        long candidatesWithHighestVotes = results.stream()
                .filter(result -> result.getVoteCount() == highestVotes)
                .count();

        // No winner if nobody has received a vote.
        if (highestVotes == 0) {
            return null;
        }

        // No single winner when candidates are tied.
        if (candidatesWithHighestVotes > 1) {
            return null;
        }

        return results.stream()
                .filter(result -> result.getVoteCount() == highestVotes)
                .findFirst()
                .orElse(null);
    }
}
