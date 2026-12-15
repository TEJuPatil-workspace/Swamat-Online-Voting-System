
package com.example.Swamat_Online_Voting_System.service;

import com.example.Swamat_Online_Voting_System.entity.Party;
import com.example.Swamat_Online_Voting_System.repository.PartyRepository;
import com.example.Swamat_Online_Voting_System.repository.CandidateApplicationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PartyService {

    private final PartyRepository partyRepository;
    private final CandidateApplicationRepository candidateApplicationRepository;

    public PartyService(
            PartyRepository partyRepository,
            CandidateApplicationRepository candidateApplicationRepository) {

        this.partyRepository = partyRepository;
        this.candidateApplicationRepository = candidateApplicationRepository;
    }

    // Get all parties
    public List<Party> getAllParties() {
        return partyRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get only active parties
    public List<Party> getActiveParties() {
        return partyRepository.findByStatusOrderByPartyNameAsc("ACTIVE");
    }

    // Get party by ID
    public Optional<Party> getPartyById(Long id) {
        return partyRepository.findById(id);
    }

    // Add new party
    @Transactional
    public Party saveParty(Party party) {

        String partyName = party.getPartyName() == null
                ? ""
                : party.getPartyName().trim();

        if (partyName.isEmpty() || partyName.length() > 100) {
            throw new IllegalArgumentException(
                    "Please enter a valid party name."
            );
        }

        if (partyRepository.existsByPartyNameIgnoreCase(partyName)) {
            throw new IllegalArgumentException(
                    "This party name is already registered."
            );
        }

        party.setPartyName(partyName);

        return partyRepository.save(party);
    }

    // Update existing party
    @Transactional
    public Party updateParty(Long id, Party updatedParty) {

        Party existingParty = partyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Party not found.")
                );

        String partyName = updatedParty.getPartyName() == null
                ? ""
                : updatedParty.getPartyName().trim();

        if (partyName.isEmpty() || partyName.length() > 100) {
            throw new IllegalArgumentException(
                    "Please enter a valid party name."
            );
        }

        Optional<Party> duplicateParty =
                partyRepository.findByPartyNameIgnoreCase(partyName);

        if (duplicateParty.isPresent()
                && !duplicateParty.get().getId().equals(id)) {

            throw new IllegalArgumentException(
                    "This party name is already registered."
            );
        }

        existingParty.setPartyName(partyName);
        existingParty.setDescription(updatedParty.getDescription());
        existingParty.setPartySymbol(updatedParty.getPartySymbol());

        // Update party status
        if (!"ACTIVE".equals(updatedParty.getStatus())
                && !"INACTIVE".equals(updatedParty.getStatus())) {

            throw new IllegalArgumentException(
                    "Please select a valid party status."
            );
        }

        existingParty.setStatus(updatedParty.getStatus());

        return partyRepository.save(existingParty);
    }

    // Delete party
    @Transactional
    public void deleteParty(Long id) {

        Party party = partyRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Party not found.")
                );

        boolean isPartyUsed =
                candidateApplicationRepository.existsByParty_Id(id);

        if (isPartyUsed) {
            throw new IllegalStateException(
                    "This party cannot be deleted because it is already selected by one or more candidate applications."
            );
        }

        partyRepository.delete(party);
    }
}
