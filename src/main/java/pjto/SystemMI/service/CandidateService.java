package pjto.SystemMI.service;

import pjto.SystemMI.model.Candidate;

import java.util.List;

public interface CandidateService {
    List<Candidate> getCandidates();
    Candidate getCandidate(long id);
    List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter);
    int countCandidate(String search, String status);
    void updateCandidate(Candidate candidate);
    void saveCandidate(Candidate candidate);
    void deleteCandidate(long id);
    boolean existEmail(String email);
}
