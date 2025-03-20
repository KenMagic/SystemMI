package pjto.SystemMI.repository;

import pjto.SystemMI.model.Job;
import java.util.Optional;
import java.util.List;

public interface JobRepository {
    List<Job> findJobForDisplay(String search, String status, int page, int size);

    Optional<Job> findById(Long id);

    Job save(Job job);

    List<Job> saveAll(List<Job> jobs);

    void deleteById(Long id);

    List<Job> findAll();
}