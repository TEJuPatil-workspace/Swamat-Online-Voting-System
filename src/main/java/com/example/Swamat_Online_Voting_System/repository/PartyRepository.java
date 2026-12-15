
package com.example.Swamat_Online_Voting_System.repository;

import com.example.Swamat_Online_Voting_System.entity.Party;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartyRepository extends JpaRepository<Party, Long> {

    Optional<Party> findByPartyNameIgnoreCase(String partyName);

    boolean existsByPartyNameIgnoreCase(String partyName);

    List<Party> findByStatusOrderByPartyNameAsc(String status);

    List<Party> findAllByOrderByCreatedAtDesc();
}
