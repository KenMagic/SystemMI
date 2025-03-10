package pjto.SystemMI.service;

import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Candidate;

import java.util.List;

public interface CandidateService {
    public List<Candidate> getCandidates();
    public Candidate getCandidate(long id);
    public List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter);
    public int countCandidate(String search, String status);
    public void updateCandidate(Candidate candidate);
    public void saveCandidate(Candidate candidate);
    public void deleteCandidate(long id);
    public boolean existEmail(String email);
}
