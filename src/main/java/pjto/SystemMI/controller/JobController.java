package pjto.SystemMI.controller;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.model.JobSkill;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.model.User;
import pjto.SystemMI.repository.JobRepository;
import pjto.SystemMI.repository.JobSkillRepository;
import pjto.SystemMI.repository.SkillRepository;
import pjto.SystemMI.repository.UserRepository;
import pjto.SystemMI.service.JobService;
import pjto.SystemMI.service.SkillService;
import pjto.SystemMI.util.JobExcelUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.security.Principal;
import java.util.Optional;

@Controller
@RequestMapping("/job")
public class JobController {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    List<String> status;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void initData()
    {
        //add status
        status = new ArrayList<>();
        status.add("Open");
        status.add("Draft");
        status.add("Closed");

    }
    @GetMapping("/home")
    public String jobPage(Model model) {
        model.addAttribute("message", "Welcome!");
        return "job";
    }

    @GetMapping("/view-jobs")
    public String jobList(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String statusFilter,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {
        jobService.updateStatus();
        jobService.updateJobTime();
        // Fetch filtered and paginated jobs
        List<Job> jobs = jobService.listAllJobsWithSkills(search, statusFilter, page, size);
        // Get total jobs count
        int totalJobs = jobService.countTotalJobs();
        int totalPages = (int) Math.ceil((double) totalJobs / size);
        System.out.println(totalJobs+" "+totalPages);
        // Add attributes for Thymeleaf
        model.addAttribute("jobs", jobs);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", statusFilter);
        model.addAttribute("tittle", "Job List");
        model.addAttribute("statuses", status);
        model.addAttribute("content", "job");
        return "home-layout";
    }

    @GetMapping("/job-detail/{id}")
    public String viewJobDetail(@PathVariable("id") Long id, Model model) {
        Job job = jobService.viewJob(id).orElseThrow(() -> new RuntimeException("Job not found"));
        model.addAttribute("job", job);
        User postedByUser = userRepository.findById(job.getPostedBy()).orElse(null);
        String postedBy = postedByUser.getUsername();

        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String todayStr = today.format(formatter);
        String createdDateStr = job.getCreatedDate().format(formatter);
        String lastUpdatedDateStr = job.getLastUpdatedDate().format(formatter);

        model.addAttribute("isCreatedToday", createdDateStr.equals(todayStr));
        model.addAttribute("isUpdatedToday", lastUpdatedDateStr.equals(todayStr));
        model.addAttribute("postedBy", postedByUser);
        model.addAttribute("skills", jobSkillRepository.findByJobId(id));
        model.addAttribute("tittle", "Job Detail");
        model.addAttribute("content", "job_detail");
        return "home-layout";
    }

    @Autowired
    private SkillService skillService;

    @GetMapping("/add-job")
    public String showAddJobForm(Model model) {
        model.addAttribute("listSkills", skillService.findAll());
        model.addAttribute("job", new Job());
        model.addAttribute("tittle", "Add Job");
        model.addAttribute("content", "job_add");
        return "home-layout";
    }
    @Autowired
    private SkillRepository skillRepository;
    @PostMapping("/add-job")
    public String addJob(@ModelAttribute("job") Job job,
                         @RequestParam("skillIds") List<Long> skillIds,
                         @RequestParam("salaryRangeFrom") Long salaryRangeFrom,
                         @RequestParam(name = "salaryRangeTo" , required=false) Long salaryRangeTo ) {
        List<Skill> selectedSkills = skillRepository.findAllById(skillIds);
        job.setSkills(selectedSkills);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Optional<User> userOptional = userRepository.findByUsername(username);
        User user = userOptional.get();
        job.setPostedBy(user.getId());
        String salaryRange = salaryRangeTo != null
                ? salaryRangeFrom + " VND - " + salaryRangeTo + " VND"
                : salaryRangeFrom + " VND";
        job.setSalaryRange(salaryRange);
        job.setCreatedDate(LocalDate.now());
        job.setLastUpdatedDate(LocalDate.now());
        jobService.addJob(job);
        return "redirect:/job/view-jobs";
    }
    @Autowired
    private JobSkillRepository jobSkillRepository;
    @GetMapping("/job-edit/{id}")
    public String showEditJobForm(@PathVariable("id") Long id, Model model) {
        Job job = jobService.viewJob(id).orElseThrow(() -> new RuntimeException("Job not found"));

        //Load Skills
        List<JobSkill> jobSkills = jobSkillRepository.findByJobId(job.getId());
        List<Long> skillIdsOfJob = jobSkills.stream()
                .map(jobSkill -> jobSkill.getSkill().getId())
                .toList();
        System.out.println("Job ID: " + job.getId());
        System.out.println("Skills of Job: " + skillIdsOfJob);

        //Load Salary
        String salary = job.getSalaryRange();
        salary = salary.substring(0, salary.lastIndexOf("VND")-1);
        String[] salaryParts = salary.split(" VND - ");

        //Load Attribute
        model.addAttribute("job", job);
        model.addAttribute("tittle", "Edit Job");
        User postedByUser = userRepository.findById(job.getPostedBy()).orElse(null);
        String postedBy = postedByUser.getUsername();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String todayStr = today.format(formatter);
        String createdDateStr = job.getCreatedDate().format(formatter);
        String lastUpdatedDateStr = job.getLastUpdatedDate().format(formatter);

        model.addAttribute("isCreatedToday", createdDateStr.equals(todayStr));
        model.addAttribute("isUpdatedToday", lastUpdatedDateStr.equals(todayStr));
        model.addAttribute("postedBy", postedByUser);
        model.addAttribute("content", "job_edit");
        model.addAttribute("salaryFrom", salaryParts[0]);
        model.addAttribute("salaryTo", salaryParts[1]);
        model.addAttribute("skillIdsOfJob", skillIdsOfJob); // List of skill IDs
        model.addAttribute("skills", skillRepository.findAll()); // All skills

        return "home-layout";
    }

    @PostMapping("/update")
    public String updateJob(
            @ModelAttribute("job") Job job,
            @RequestParam(value = "selectedSkills", required = false) List<Long> selectedSkillIds,
            @RequestParam("salaryFrom") Long salaryRangeFrom,
            @RequestParam(name = "salaryTo" , required=false) Long salaryRangeTo) {

        if (job.getId() == null) {
            throw new RuntimeException("Job ID is required for updating!");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Optional<User> userOptional = userRepository.findByUsername(username);
        User user = userOptional.get();
        job.setPostedBy(user.getId());

        String salaryRange = salaryRangeTo != null
                ? salaryRangeFrom + " VND - " + salaryRangeTo + " VND"
                : salaryRangeFrom + " VND";
        job.setSalaryRange(salaryRange);
        job.setLastUpdatedDate(LocalDate.now());
        jobService.editJob(job.getId(), job);
        // Update job skills
        jobService.updateJobSkills(job.getId(), selectedSkillIds);
        return "redirect:/job/view-jobs";
    }

    @GetMapping("/delete/{id}")
    public String deleteJob(@PathVariable("id") Long id) {
        jobService.deleteJob(id);
        return "redirect:/job/view-jobs";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportJobsToExcel() {
        try {
            List<Job> jobList = jobRepository.findAll(); // Fetch all jobs
            ByteArrayInputStream inStream = JobExcelUtil.exportJobList(jobList);

            byte[] excelData = inStream.readAllBytes();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=job_list.xlsx");
            headers.add("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
