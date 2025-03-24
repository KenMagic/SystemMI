package pjto.SystemMI.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.Job;
import java.util.List;
import java.util.Optional;

@Repository // This ensures Spring recognizes it as a Bean
@Transactional // Enables transactional behavior
public class JobRepositoryImpl implements JobRepository {
    EntityManager em;

    @Autowired
    public JobRepositoryImpl(EntityManager em) {
        this.em = em;
    }
    @Override
    public List<Job> findJobForDisplay(String search, String status, int page, int size) {
        StringBuilder queryString = new StringBuilder("SELECT j FROM Job j WHERE 1=1");

        if (search != null && !search.isEmpty()) {
            queryString.append(" AND LOWER(j.title) LIKE LOWER(:search)");
        }
        if (status != null && !status.isEmpty()) {
            queryString.append(" AND j.status = :status");
        }

        // Custom sorting: First by status order, then by created date (latest first)
        queryString.append(" ORDER BY CASE WHEN j.status = 'Open' THEN 1 WHEN j.status = 'Draft' THEN 2 WHEN j.status = 'Closed' THEN 3 ELSE 4 END, j.createdDate DESC");

                TypedQuery<Job> query = em.createQuery(queryString.toString(), Job.class);

        if (search != null && !search.isEmpty()) {
            query.setParameter("search", "%" + search + "%");
        }
        if (status != null && !status.isEmpty()) {
            query.setParameter("status", status);
        }

        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);

        return query.getResultList();
    }


    @Override
    public Optional<Job> findById(Long id) {
        Job job = em.find(Job.class, id);
        return Optional.ofNullable(job);
    }

    @Override
    public Job save(Job job) {
        if (job.getId() == null) {
            em.persist(job);
            return job;
        } else {
            return em.merge(job);
        }
    }

    @Override
    public List<Job> saveAll(List<Job> jobs) {
        for (Job job : jobs) {
            save(job);
        }
        return jobs;
    }

    @Override
    public void deleteById(Long id) {
        Job job = em.find(Job.class, id);
        if (job != null) {
            em.remove(job);
        }
    }

    @Override
    public List<Job> findAll() {
        return em.createQuery("SELECT j FROM Job j", Job.class)
                .getResultList();
    }
}
