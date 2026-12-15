
package com.example.Swamat_Online_Voting_System.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.LinkedHashSet;

@Entity
@Table(name = "elections")
public class Election {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String electionName;

    @Column(nullable = false)
    private String electionType;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private String eligibleGroup;

    @Column(nullable = false)
    private Integer positions;

    private LocalDateTime createdAt;

    // Parties allowed to participate in this election
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "election_parties",
        joinColumns = @JoinColumn(name = "election_id"),
        inverseJoinColumns = @JoinColumn(name = "party_id")
    )
    private Set<Party> parties = new LinkedHashSet<>();

    public Election() {
    }

    public Election(String electionName, String electionType,
                    String description, LocalDate startDate,
                    LocalDate endDate, String eligibleGroup,
                    Integer positions) {

        this.electionName = electionName;
        this.electionType = electionType;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.eligibleGroup = eligibleGroup;
        this.positions = positions;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getElectionName() {
        return electionName;
    }

    public void setElectionName(String electionName) {
        this.electionName = electionName;
    }

    public String getElectionType() {
        return electionType;
    }

    public void setElectionType(String electionType) {
        this.electionType = electionType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getEligibleGroup() {
        return eligibleGroup;
    }

    public void setEligibleGroup(String eligibleGroup) {
        this.eligibleGroup = eligibleGroup;
    }

    public Integer getPositions() {
        return positions;
    }

    public void setPositions(Integer positions) {
        this.positions = positions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Set<Party> getParties() {
        return parties;
    }

    public void setParties(Set<Party> parties) {
        this.parties = parties;
    }

    @Transient
    public String getStatus() {
        LocalDate today = LocalDate.now();

        if (today.isBefore(startDate)) {
            return "Upcoming";
        } else if (today.isAfter(endDate)) {
            return "Completed";
        } else {
            return "Ongoing";
        }
    }
}
