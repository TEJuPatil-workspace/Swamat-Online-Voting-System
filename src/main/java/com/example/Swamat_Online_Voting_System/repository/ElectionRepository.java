
package com.example.Swamat_Online_Voting_System.repository;

import com.example.Swamat_Online_Voting_System.entity.Election;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionRepository extends JpaRepository<Election, Long> {

}
