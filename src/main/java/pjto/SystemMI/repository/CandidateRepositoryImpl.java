package pjto.SystemMI.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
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
    public Candidate getCandidate(long id) {
        return em.find(Candidate.class, id);
    }

    @Override
    public List<Candidate> getCandidates(int pageNumber, int pageSize, String search, String statusFilter) {
        // Base Query
        StringBuilder queryString = new StringBuilder("SELECT c FROM Candidate c WHERE 1=1");

        // Add search filter
        if (search != null && !search.isEmpty()) {
            queryString.append(" AND LOWER(c.fullName) LIKE LOWER(:search)");
        }

        // Add status filter
        if (statusFilter != null && !statusFilter.isEmpty()) {
            queryString.append(" AND c.status = :status");
        }
        queryString.append(" ORDER BY c.timeCreated DESC");
        // Create Query
        TypedQuery<Candidate> query = em.createQuery(queryString.toString(), Candidate.class);

        // Set Parameters
        if (search != null && !search.isEmpty()) {
            query.setParameter("search", "%" + search + "%");
        }
        if (statusFilter != null && !statusFilter.isEmpty()) {
            query.setParameter("status", statusFilter);
        }

        // Apply Pagination
        query.setFirstResult((pageNumber - 1) * pageSize);
        query.setMaxResults(pageSize);

        return query.getResultList();
    }

    @Override
    public int countCandidate(String search, String status) {
        String query = "SELECT COUNT(c) FROM Candidate c WHERE 1=1";

        if (search != null && !search.isEmpty()) {
            query += " AND LOWER(c.fullName) LIKE LOWER(:search)";
        }
        if (status != null && !status.isEmpty()) {
            query += " AND c.status = :status";
        }

        TypedQuery<Long> typedQuery = em.createQuery(query, Long.class);

        if (search != null && !search.isEmpty()) {
            typedQuery.setParameter("search", "%" + search + "%");
        }
        if (status != null && !status.isEmpty()) {
            typedQuery.setParameter("status", status);
        }

        return typedQuery.getSingleResult().intValue();
    }

    @Transactional
    @Override
    public void updateCandidate(Candidate candidate) {
        em.merge(candidate); // Merge the updated candidate directly
    }
    @Transactional
    @Override
    public void saveCandidate(Candidate c) {
        em.persist(c);
    }

    @Transactional
    @Override
    public void deleteCandidate(long candidateId) {
        Candidate c = em.find(Candidate.class, candidateId);
        if (c != null) {
            em.remove(c);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try {
            String sql = "SELECT COUNT(c) FROM Candidate c WHERE c.email = :email";
            TypedQuery<Long> query = em.createQuery(sql, Long.class);
            query.setParameter("email", email);

            Long count = query.getSingleResult();
            return count != null && count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false; // If any error occurs, assume the email doesn't exist
        }
    }



}
