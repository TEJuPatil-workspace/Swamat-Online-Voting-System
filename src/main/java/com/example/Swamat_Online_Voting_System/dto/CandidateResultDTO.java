package com.example.Swamat_Online_Voting_System.dto;

public class CandidateResultDTO {

    private Long candidateId;
    private String candidateName;
    private String department;
    private long voteCount;
    private double percentage;

    public CandidateResultDTO() {
    }

    public CandidateResultDTO(Long candidateId, String candidateName,
                              String department, long voteCount,
                              double percentage) {
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.department = department;
        this.voteCount = voteCount;
        this.percentage = percentage;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public long getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(long voteCount) {
        this.voteCount = voteCount;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
}