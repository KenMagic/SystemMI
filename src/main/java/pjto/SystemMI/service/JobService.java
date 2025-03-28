package pjto.SystemMI.service;

import pjto.SystemMI.model.Job;
import java.util.List;
import java.util.Optional;

public interface JobService {
    Optional<Job> viewJob(Long id);
    Job addJob(Job job);
    Job editJob(Long id, Job jobDetails);
    void deleteJob(Long id);
    List<Job> listAllJobsWithSkills(String search,String status, int page, int size);
    void updateStatus();
    void updateJobSkills(Long jobId, List<Long> selectedSkillIds);
    Job findJobById(Long id);
    int countTotalJobs();
    void updateJobTime();
    void updateJobBenefits(Long jobId, List<Long> benefitIds);
}