package pjto.SystemMI.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.JobRepository;
import pjto.SystemMI.repository.SkillRepository;
import pjto.SystemMI.service.JobService;
import pjto.SystemMI.service.SkillService;
import pjto.SystemMI.util.JobExcelUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/job")
public class JobController {
    @Autowired
    private JobService jobService;

    @GetMapping("/home")
    public String jobPage(Model model) {
        model.addAttribute("message", "Welcome!");
        return "job";
    }

    @GetMapping("/view-jobs")
    public String findAll(Model model, HttpSession session) {
        if (session.getAttribute("username") == null) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            String roles = authentication.getAuthorities().toString(); // Convert roles to string
            session.setAttribute("username", username);
            session.setAttribute("roles", roles);
        }
        model.addAttribute("jobs", jobService.listAllJobsWithSkills());
        return "job";
    }

    @GetMapping("/job-detail/{id}")
    public String viewJobDetail(@PathVariable("id") Long id, Model model) {
        Job job = jobService.viewJob(id).orElseThrow(() -> new RuntimeException("Job not found"));
        model.addAttribute("job", job);
        return "job_detail";
    }

    @Autowired
    private SkillService skillService;

    @GetMapping("/add-job")
    public String showAddJobForm(Model model) {
        model.addAttribute("listSkills", skillService.findAll());
        model.addAttribute("job", new Job());
        return "job_add";
    }

    @Autowired
    private SkillRepository skillRepository;
    @PostMapping("/add-job")
    public String addJob(@ModelAttribute("job") Job job, @RequestParam("skillIds") List<Long> skillIds) {
        List<Skill> selectedSkills = skillRepository.findAllById(skillIds);
        job.setSkills(selectedSkills);
        job.setPostedBy(1);
        jobService.addJob(job);
        return "redirect:/job/view-jobs";
    }


    @GetMapping("/job-edit/{id}")
    public String showEditJobForm(@PathVariable("id") Long id, Model model) {
        Job job = jobService.viewJob(id).orElseThrow(() -> new RuntimeException("Job not found"));
        model.addAttribute("job", job);
        return "job_edit"; // Renders job_edit.html
    }

    @PostMapping("/update")
    public String updateJob(@ModelAttribute("job") Job job) {
        if (job.getId() == null) {
            throw new RuntimeException("Job ID is required for updating!");
        }
        job.setPostedBy(1);
        jobService.editJob(job.getId(), job);
        return "redirect:/job/view-jobs";
    }
    @GetMapping("/delete/{id}")
    public String deleteJob(@PathVariable("id") Long id) {
        jobService.deleteJob(id);
        return "redirect:/job/view-jobs";
    }
    @Autowired
    private JobRepository jobRepository;
    @GetMapping("/search")
    public String searchJobs(@RequestParam("search") String search,
                             @RequestParam("status") String status, Model model) {
        List<Job> jobs = jobRepository.findByTitleContainingIgnoreCase(search);
        List<Job> filteredJobs = filterJobsByStatus(jobs, status);
        model.addAttribute("jobs", filteredJobs);
        return "job";
    }

    private List<Job> filterJobsByStatus(List<Job> allJobs, String status) {
        List<Job> filteredJobs = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Job job : allJobs) {
            boolean isDraft = job.getStartDate().isAfter(today);
            boolean isClosed = job.getEndDate().isBefore(today);
            boolean isOpen = !isDraft && !isClosed;
            switch (status) {
                case "Draft":
                    if (isDraft) filteredJobs.add(job);
                    break;
                case "Open":
                    if (isOpen) filteredJobs.add(job);
                    break;
                case "Closed":
                    if (isClosed) filteredJobs.add(job);
                    break;
                default:
                    return allJobs;
            }
        }
        return filteredJobs;
    }
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportJobsToExcel() {
        try {
            List<Job> jobList = jobService.listAllJobs(); // Fetch all jobs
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
