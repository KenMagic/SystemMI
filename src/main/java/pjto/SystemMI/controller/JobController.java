package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Job;
import pjto.SystemMI.service.JobService;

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
    public String findAll(Model model) {
        model.addAttribute("jobs", jobService.listAllJobs());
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
        model.addAttribute("job", new Job());
        return "job_add";
    }

    @PostMapping("/add-job")
    public String addJob(@ModelAttribute("job") Job job) {
        job.setPostedBy(1);
        jobService.addJob(job);
        return "redirect:/job/view-jobs";
    }

    /** ✅ Edit Job **/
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
}
