package pjto.SystemMI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.repository.CandidateRepository;

import java.util.List;

@Service
public class CandidateServiceImpl implements CandidateService {
    private final CandidateRepository candidateRepository;

    @Autowired
    public CandidateServiceImpl(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Override
    public List<Candidate> getCandidates() {
        return candidateRepository.getCandidates();
    }

    @Override
    public Candidate getCandidate(long id) {
        return candidateRepository.getCandidate(id);
    }

    @Override
    public List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter, UserDetails user) {
        {
            return candidateRepository.getCandidates(pageNumber, pageSize, search, statusFilter, user);
        }
    }

    @Override
    public int countCandidate(String search, String status, UserDetails user) {
        return candidateRepository.countCandidate(search, status, user);
    }

    @Override
    public void updateCandidate(Candidate candidate) {
        candidateRepository.updateCandidate(candidate);
    }

    @Override
    public void saveCandidate(Candidate candidate) {
        candidateRepository.saveCandidate(candidate);
    }


    @Override
    public void deleteCandidate(long id) {
        candidateRepository.deleteCandidate(id);
    }

    @Override
    public boolean existEmail(String email) {
        return candidateRepository.findByEmail(email)!=null;
    }

    public Candidate getCandidateByPhoneNumber(String phoneNumber) {
        return candidateRepository.findByPhone(phoneNumber);
    }
    public Candidate findByEmail(String email) {
        return candidateRepository.findByEmail(email);
    }
}
