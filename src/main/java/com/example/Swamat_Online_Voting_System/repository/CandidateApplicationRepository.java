
package com.example.Swamat_Online_Voting_System.repository;

import com.example.Swamat_Online_Voting_System.entity.CandidateApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateApplicationRepository
        extends JpaRepository<CandidateApplication, Long> {

    // Get all candidate applications
    List<CandidateApplication> findAllByOrderByAppliedAtDesc();

    // Count applications by status
    long countByStatus(String status);

    // Get applications of a particular candidate
    List<CandidateApplication> findByUserId(Long userId);

    // Check duplicate application
    boolean existsByUserIdAndElectionId(Long userId, Long electionId);

    // Get approved candidates for a particular election
    List<CandidateApplication> findByElectionIdAndStatusIgnoreCase(
            Long electionId, String status);

    // Check whether a party is already selected by a candidate
    boolean existsByParty_Id(Long partyId);

    // Count candidate applications for a particular election
    long countByElection_Id(Long electionId);
}
