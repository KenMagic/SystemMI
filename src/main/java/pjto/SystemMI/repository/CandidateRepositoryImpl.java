package pjto.SystemMI.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.Candidate;

import java.util.List;

@Repository
public class CandidateRepositoryImpl implements CandidateRepository {
    EntityManager em;

    @Autowired
    public CandidateRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public List<Candidate> getCandidates() {
        TypedQuery<Candidate> query = em.createQuery("SELECT c FROM Candidate c", Candidate.class);
        return query.getResultList();
    }

    @Override
    public Candidate getCandidate(int id) {
        return em.find(Candidate.class, id);
    }

    @Override
    public List<Candidate> getCandidates(int pageNumber, int pageSize) {
        TypedQuery<Candidate> query = em.createQuery("SELECT c FROM Candidate c", Candidate.class);

        // Apply pagination
        query.setFirstResult((pageNumber - 1) * pageSize); // Calculate offset
        query.setMaxResults(pageSize); // Limit results

        return query.getResultList();
    }

}
