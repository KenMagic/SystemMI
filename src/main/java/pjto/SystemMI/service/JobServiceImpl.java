package pjto.SystemMI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.repository.JobRepository;
import pjto.SystemMI.service.JobService;

import java.util.List;
import java.util.Optional;

@Service
public class JobServiceImpl implements JobService {
    private final JobRepository jobRepository;

    @Autowired
    public JobServiceImpl(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    public List<Job> listAllJobs() {
        return jobRepository.findAll();
    }

    @Override
    public Optional<Job> searchJobByName(String jobName) {
        return jobRepository.findByJobName(jobName);
    }

    @Override
    public List<Job> searchJobByLevel(String level) {
        return jobRepository.findByLevel(level);
    }

    @Override
    public List<Job> searchJobBySalary(String salaryRange) {
        return jobRepository.findBySalaryRange(salaryRange);
    }

    @Override
    public Optional<Job> viewJob(Long id) {
        return jobRepository.findById(id);
    }

    @Override
    public Job addJob(Job job) {
        return jobRepository.save(job);
    }

    @Override
    public List<Job> importJobs(List<Job> jobs) {
        return jobRepository.saveAll(jobs);
    }

    @Override
    public Job editJob(Long id, Job jobDetails) {
        return jobRepository.findById(id).map(job -> {
            job.setJobName(jobDetails.getJobName());
            job.setDescription(jobDetails.getDescription());
            job.setStartDate(jobDetails.getStartDate());
            job.setEndDate(jobDetails.getEndDate());
            job.setPostedBy(jobDetails.getPostedBy());
            job.setTitle(jobDetails.getTitle());
            job.setSalaryRange(jobDetails.getSalaryRange());
            job.setLevel(jobDetails.getLevel());
            job.setWorkingAddress(jobDetails.getWorkingAddress());
            job.setBenefits(jobDetails.getBenefits());
            return jobRepository.save(job);
        }).orElseThrow(() -> new RuntimeException("Job not found"));
    }

    @Override
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }
}
