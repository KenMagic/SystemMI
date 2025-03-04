package pjto.SystemMI.service;

import pjto.SystemMI.model.Job;
import java.util.List;
import java.util.Optional;

public interface JobService {
    List<Job> listAllJobs();
    Optional<Job> searchJobByName(String jobName);
    List<Job> searchJobByLevel(String level);
    List<Job> searchJobBySalary(String salaryRange);
    Optional<Job> viewJob(Long id);
    Job addJob(Job job);
    List<Job> importJobs(List<Job> jobs);
    Job editJob(Long id, Job jobDetails);
    void deleteJob(Long id);
}
