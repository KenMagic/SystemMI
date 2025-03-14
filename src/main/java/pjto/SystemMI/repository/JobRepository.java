package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.Job;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByLevel(String level);
    List<Job> findBySalaryRange(String salaryRange);
    List<Job> findByTitleContainingIgnoreCase(String title);
}