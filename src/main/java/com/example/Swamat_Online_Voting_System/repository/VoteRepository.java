
package com.example.Swamat_Online_Voting_System.repository;

import com.example.Swamat_Online_Voting_System.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    // Get all votes for a particular election
    List<Vote> findByElectionId(Long electionId);

    // Count total votes in an election
    long countByElectionId(Long electionId);

    // Count votes received by a candidate in an election
    long countByElectionIdAndCandidateId(
            Long electionId, Long candidateId);

    // Check whether a voter has already voted
    boolean existsByVoterIdAndElectionId(
            Long voterId, Long electionId);

    // Get voting history of a voter
    List<Vote> findByVoterIdOrderByVotedAtDesc(Long voterId);
}
