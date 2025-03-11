package pjto.SystemMI.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.SkillRepository;
import pjto.SystemMI.service.JobService;
import pjto.SystemMI.service.SkillService;

import java.util.List;

@Controller
@RequestMapping("/job")
public class JobController {
    private final JobService jobService;
    private final SkillService skillService;
    private final SkillRepository skillRepository;

    public JobController(JobService jobService, SkillService skillService, SkillRepository skillRepository) {
        this.jobService = jobService;
        this.skillService = skillService;
        this.skillRepository = skillRepository;
    }

    @GetMapping("/home")
    public String jobPage(Model model) {
        model.addAttribute("message", "Welcome!");
        return "job";
    }

    @GetMapping("/view-jobs")
    public String findAll(Model model) {
        model.addAttribute("jobs", jobService.listAllJobsWithSkills()); // Fetch jobs with skills
        model.addAttribute("message", "List jobs!");
        return "job";
    }

    @GetMapping("/job-detail/{id}")
    public String viewJobDetail(@PathVariable("id") Long id, Model model) {
        Job job = jobService.viewJob(id).orElseThrow(() -> new RuntimeException("Job not found"));
        model.addAttribute("job", job);
        return "job_detail";
    }

    @GetMapping("/add-job")
    public String showAddJobForm(Model model) {
        model.addAttribute("listSkills", skillService.findAll());
        model.addAttribute("job", new Job());
        return "job_add";
    }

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
}