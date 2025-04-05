package pjto.SystemMI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.*;
import pjto.SystemMI.repository.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {
    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final JobBenefitRepository jobBenefitRepository;
    @Autowired
    private BenefitRepository benefitRepository;

    @Autowired
    public JobServiceImpl(JobRepository jobRepository, JobSkillRepository jobSkillRepository, JobBenefitRepository jobBenefitRepository) {
        this.jobRepository = jobRepository;
        this.jobSkillRepository = jobSkillRepository;
        this.jobBenefitRepository = jobBenefitRepository;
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
    public Job editJob(Long id, Job jobDetails) {
        return jobRepository.findById(id).map(job -> {
            job.setDescription(jobDetails.getDescription());
            job.setStartDate(jobDetails.getStartDate());
            job.setEndDate(jobDetails.getEndDate());
            job.setPostedBy(jobDetails.getPostedBy());
            job.setTitle(jobDetails.getTitle());
            job.setSalaryRange(jobDetails.getSalaryRange());
            job.setLevel(jobDetails.getLevel());
            job.setWorkingAddress(jobDetails.getWorkingAddress());
            job.setBenefits(jobDetails.getBenefits());
            job.setLastUpdatedDate(jobDetails.getLastUpdatedDate());
            return jobRepository.save(job);
        }).orElseThrow(() -> new RuntimeException("Job not found"));
    }

    @Override
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }

    @Override
    public List<Job> listAllJobsWithSkills(String search,String status, int page, int size) {
        List<Job> jobs = jobRepository.findJobForDisplay(search, status, page, size);
        for (Job job : jobs) {
            List<Skill> skills = jobSkillRepository.findByJobId(job.getId())
                    .stream()
                    .map(JobSkill::getSkill)
                    .collect(Collectors.toList());
            job.setSkills(skills);
        }

        return jobs;
    }

    @Override
    public void updateStatus() {
        LocalDate now = LocalDate.now();
        List<Job> jobs = jobRepository.findAll();
        for (Job job : jobs) {
            if (job.getStartDate().isAfter(now)) job.setStatus("Draft");
            else if (job.getEndDate().isBefore(now)) job.setStatus("Closed");
            else job.setStatus("Open");
        }
        jobRepository.saveAll(jobs);
    }

    /**
     * @param jobId
     * @param selectedSkillIds
     */
    @Autowired
    private SkillRepository skillRepository;

    @Override
    public void updateJobSkills(Long jobId, List<Long> selectedSkillIds) {
        // Remove all existing skills for the job
        jobSkillRepository.deleteByJobId(jobId);

        // Add the new selected skills
        if (selectedSkillIds != null) {  // Prevent NullPointerException
            for (Long skillId : selectedSkillIds) {
                Skill skill = skillRepository.findById(skillId)
                        .orElseThrow(() -> new RuntimeException("Skill not found"));

                JobSkill jobSkill = new JobSkill();
                jobSkill.setJob(this.findJobById(jobId));  // Associate with the job
                jobSkill.setSkill(skill);

                jobSkillRepository.save(jobSkill);
            }
        }
    }

    @Override
    public Job findJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with ID: " + id));
    }


    @Override
    public int countTotalJobs() {
        return jobRepository.findAll().size();
    }

    /**
     *
     */
    @Override
    public void updateJobTime() {
        LocalDate now = LocalDate.now();
        List<Job> jobs = jobRepository.findAll();
        for (Job job : jobs) {
            if(job.getCreatedDate()==null) job.setCreatedDate(now);
            if(job.getLastUpdatedDate()==null) job.setLastUpdatedDate(now);
        }
        jobRepository.saveAll(jobs);
    }


    @Override
    public void updateJobBenefits(Long jobId, List<Long> benefitIds) {
        jobBenefitRepository.deleteByJobId(jobId);

        if (benefitIds != null) {  // Prevent NullPointerException
            for (Long benefitId : benefitIds) {
                Benefit benefit = benefitRepository.findById(benefitId)
                        .orElseThrow(() -> new RuntimeException("Benefit not found"));

                JobBenefit jobBenefit = new JobBenefit();
                jobBenefit.setJob(this.findJobById(jobId));  // Associate with the job
                jobBenefit.setBenefit(benefit);
                jobBenefitRepository.save(jobBenefit);
            }
        }
    }
}