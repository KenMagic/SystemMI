package pjto.SystemMI.repository;

import pjto.SystemMI.model.Candidate;

import java.util.List;

public interface CandidateRepository {
    List<Candidate> getCandidates();
    Candidate getCandidate(long id);
    List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter);
    int countCandidate(String search, String status);
    void updateCandidate(Candidate c);
    void saveCandidate(Candidate c);
    void deleteCandidate(long id);
    Candidate findByEmail(String email);
    Candidate findByPhone(String phone);
}
