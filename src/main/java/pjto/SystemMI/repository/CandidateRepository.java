package pjto.SystemMI.repository;

import pjto.SystemMI.model.Candidate;

import java.util.List;

public interface CandidateRepository {
    public List<Candidate> getCandidates();
    public Candidate getCandidate(long id);
    public List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter);
    public int countCandidate(String search, String status);
    public void updateCandidate(Candidate c);
    public void saveCandidate(Candidate c);
    public void deleteCandidate(long id);
    boolean existsByEmail(String email);
}
