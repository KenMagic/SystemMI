package pjto.SystemMI.service;

import org.springframework.security.core.userdetails.UserDetails;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.User;

import java.util.List;

public interface CandidateService {
    List<Candidate> getCandidates();
    Candidate getCandidate(long id);
    List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter, UserDetails user);
    int countCandidate(String search, String status, UserDetails user);
    void updateCandidate(Candidate candidate);
    void saveCandidate(Candidate candidate);
    void deleteCandidate(long id);
    boolean existEmail(String email);
    Candidate getCandidateByPhoneNumber(String phoneNumber);
    Candidate findByEmail(String email);
}
