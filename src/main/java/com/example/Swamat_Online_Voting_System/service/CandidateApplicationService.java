
package com.example.Swamat_Online_Voting_System.service;

import com.example.Swamat_Online_Voting_System.entity.CandidateApplication;
import com.example.Swamat_Online_Voting_System.repository.CandidateApplicationRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CandidateApplicationService {

    private final CandidateApplicationRepository applicationRepository;

    public CandidateApplicationService(
            CandidateApplicationRepository applicationRepository) {

        this.applicationRepository = applicationRepository;
    }

    // Save candidate application
    public CandidateApplication saveApplication(
            CandidateApplication application) {

        return applicationRepository.save(application);
    }

    // Get all candidate applications
    public List<CandidateApplication> getAllApplications() {

        return applicationRepository.findAllByOrderByAppliedAtDesc();
    }

    // Get application by ID
    public Optional<CandidateApplication> getApplicationById(Long id) {

        return applicationRepository.findById(id);
    }

    // Get applications by candidate
    public List<CandidateApplication> getApplicationsByUserId(Long userId) {

        return applicationRepository.findByUserId(userId);
    }

    // Count total applications
    public long getTotalApplications() {

        return applicationRepository.count();
    }

    // Count approved applications
    public long getApprovedApplications() {

        return applicationRepository.countByStatus("APPROVED");
    }

    // Count pending applications
    public long getPendingApplications() {

        return applicationRepository.countByStatus("PENDING");
    }

    // Count rejected applications
    public long getRejectedApplications() {

        return applicationRepository.countByStatus("REJECTED");
    }

    // Count candidate applications for a particular election
    public long getCandidateCountByElectionId(Long electionId) {

        return applicationRepository.countByElection_Id(electionId);
    }

    // Check duplicate application
    public boolean applicationExists(Long userId, Long electionId) {

        return applicationRepository.existsByUserIdAndElectionId(
                userId, electionId);
    }

    // Update application status
    public void updateApplicationStatus(Long id, String status) {

        CandidateApplication application =
                applicationRepository.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Candidate application not found."));

        application.setStatus(status);

        applicationRepository.save(application);
    }
}
