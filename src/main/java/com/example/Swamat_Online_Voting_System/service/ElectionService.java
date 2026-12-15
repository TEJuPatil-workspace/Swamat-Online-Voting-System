
package com.example.Swamat_Online_Voting_System.service;

import com.example.Swamat_Online_Voting_System.entity.Election;
import com.example.Swamat_Online_Voting_System.entity.Party;
import com.example.Swamat_Online_Voting_System.repository.ElectionRepository;
import com.example.Swamat_Online_Voting_System.repository.PartyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

@Service
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final PartyRepository partyRepository;

    public ElectionService(
            ElectionRepository electionRepository,
            PartyRepository partyRepository) {

        this.electionRepository = electionRepository;
        this.partyRepository = partyRepository;
    }

    // Create or update election
    @Transactional
    public Election saveElection(Election election) {

        Set<Party> activeParties = new HashSet<>();

        if (election.getParties() != null) {

            for (Party selectedParty : election.getParties()) {

                Party party = partyRepository
                        .findById(selectedParty.getId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Selected party was not found."));

                if (!"ACTIVE".equals(party.getStatus())) {
                    throw new IllegalArgumentException(
                            "Inactive parties cannot be assigned to an election.");
                }

                activeParties.add(party);
            }
        }

        election.setParties(activeParties);

        return electionRepository.save(election);
    }

    // Get all elections
    public List<Election> getAllElections() {
        return electionRepository.findAll();
    }

    // Get election by ID
    public Optional<Election> getElectionById(Long id) {
        return electionRepository.findById(id);
    }

    // Delete election
    public void deleteElection(Long id) {
        electionRepository.deleteById(id);
    }

    // Count total elections
    public long getTotalElections() {
        return electionRepository.count();
    }
}
