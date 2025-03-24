package pjto.SystemMI.repository;

import org.springframework.security.core.userdetails.UserDetails;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.User;

import java.util.List;

public interface CandidateRepository {
    List<Candidate> getCandidates();
    Candidate getCandidate(long id);
    List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter, UserDetails user);
    int countCandidate(String search, String status, UserDetails user);
    void updateCandidate(Candidate c);
    void saveCandidate(Candidate c);
    void deleteCandidate(long id);
    Candidate findByEmail(String email);
    Candidate findByPhone(String phone);
}
