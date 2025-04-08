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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pjto.SystemMI.model.*;
import pjto.SystemMI.repository.*;
import pjto.SystemMI.service.JobService;
import pjto.SystemMI.service.SkillService;
import pjto.SystemMI.util.JobExcelImportUtil;
import pjto.SystemMI.util.JobExcelUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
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
    //List Status
    List<String> status;

    //Service and repository
    @Autowired
    private JobService jobService;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BenefitRepository benefitRepository;
    @Autowired
    private SkillRepository skillRepository;
    @Autowired
    private JobSkillRepository jobSkillRepository;
    @Autowired
    private JobBenefitRepository jobBenefitRepository;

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
        //Check
        Job job = jobService.viewJob(id).orElseThrow(() -> new RuntimeException("Job not found"));
        model.addAttribute("job", job);

        //Take postedby name
        User postedByUser = userRepository.findById(job.getPostedBy()).orElse(null);
        String postedBy = postedByUser.getUsername();

        //Take Date
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String todayStr = today.format(formatter);
        String createdDateStr = job.getCreatedDate().format(formatter);
        String lastUpdatedDateStr = job.getLastUpdatedDate().format(formatter);

        //Load attribute
        model.addAttribute("isCreatedToday", createdDateStr.equals(todayStr));
        model.addAttribute("isUpdatedToday", lastUpdatedDateStr.equals(todayStr));
        model.addAttribute("postedBy", postedByUser);
        model.addAttribute("skills", jobSkillRepository.findByJobId(id));
        model.addAttribute("benefits", jobBenefitRepository.findByJobId(id));
        model.addAttribute("tittle", "Job Detail");
        model.addAttribute("content", "job_detail");
        return "home-layout";
    }

    @Autowired
    private SkillService skillService;

    @GetMapping("/add-job")
    public String showAddJobForm(Model model) {
        //List Skills
        List<Skill> skills = skillService.findAll();
        skills.sort(Comparator.comparing(Skill::getName));

        //List Benefits
        List<Benefit> benefits = benefitRepository.findAll();
        benefits.sort(Comparator.comparing(Benefit::getName));

        //Load Attribute
        model.addAttribute("listSkills", skills);
        model.addAttribute("listBenefits", benefits);
        model.addAttribute("job", new Job());
        model.addAttribute("tittle", "Add Job");
        model.addAttribute("content", "job_add");
        return "home-layout";
    }

    @PostMapping("/add-job")
    public String addJob(@ModelAttribute("job") Job job,
                         @RequestParam("skillIds") List<Long> skillIds,
                         @RequestParam("benefitIds") List<Long> benefitIds,
                         @RequestParam("salaryRangeFrom") Long salaryRangeFrom,
                         @RequestParam(name = "salaryRangeTo", required = false) Long salaryRangeTo,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        // Skills
        List<Skill> selectedSkills = skillRepository.findAllById(skillIds);
        job.setSkills(selectedSkills);

        // Benefits
        List<Benefit> selectedBenefits = benefitRepository.findAllById(benefitIds);
        job.setBenefits(selectedBenefits);

        // Posted by
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            job.setPostedBy(user.getId());
        }

        // Salary Range
        String salaryRange = salaryRangeTo != null
                ? salaryRangeFrom + " VND - " + salaryRangeTo + " VND"
                : salaryRangeFrom + " VND";
        job.setSalaryRange(salaryRange);

        // Dates
        job.setCreatedDate(LocalDate.now());
        job.setLastUpdatedDate(LocalDate.now());

        // Validation
        String errorMsg = job.checkJob();
        if (!errorMsg.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", errorMsg);
            return "redirect:/job/view-jobs";
        }

        // Save job
        jobService.addJob(job);
        redirectAttributes.addFlashAttribute("message", "Job added successfully.");
        return "redirect:/job/view-jobs";
    }


    @GetMapping("/job-edit/{id}")
    public String showEditJobForm(@PathVariable("id") Long id, Model model) {
        Job job = jobService.viewJob(id).orElseThrow(() -> new RuntimeException("Job not found"));

        //Load Skills
        List<JobSkill> jobSkills = jobSkillRepository.findByJobId(job.getId());
        List<Long> skillIdsOfJob = jobSkills.stream()
                .map(jobSkill -> jobSkill.getSkill().getId())
                .toList();

        //Load Benefit
        List<JobBenefit> jobBenefits = jobBenefitRepository.findByJobId(job.getId());
        List<Long> benefitIdsOfJob = jobBenefits.stream()
                .map(jobBenefit -> jobBenefit.getBenefit().getId())
                .toList();

        //Load Salary
        String salary = job.getSalaryRange();
        salary = salary.replaceAll(",","");
        salary = salary.substring(0, salary.lastIndexOf("VND")-1);
        String[] salaryParts = salary.split(" VND - ");

        //Posted By
        User postedByUser = userRepository.findById(job.getPostedBy()).orElse(null);
        String postedBy = postedByUser.getUsername();

        //Check Time
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String todayStr = today.format(formatter);
        String createdDateStr = job.getCreatedDate().format(formatter);
        String lastUpdatedDateStr = job.getLastUpdatedDate().format(formatter);


        //Load Attribute
        model.addAttribute("job", job);
        model.addAttribute("tittle", "Edit Job");
        model.addAttribute("isCreatedToday", createdDateStr.equals(todayStr));
        model.addAttribute("isUpdatedToday", lastUpdatedDateStr.equals(todayStr));
        model.addAttribute("postedBy", postedByUser);
        model.addAttribute("content", "job_edit");
        model.addAttribute("salaryFrom", salaryParts[0]);
        model.addAttribute("salaryTo", salaryParts[1]);

        //List Skills
        List<Skill> sortedSkills = skillRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Skill::getName))
                .toList();

        model.addAttribute("skills", sortedSkills);
        model.addAttribute("skillIdsOfJob", skillIdsOfJob);

        //List Benefits
        List<Benefit> sortedBenefits = benefitRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Benefit::getName))
                .toList();
        model.addAttribute("benefits", sortedBenefits);
        model.addAttribute("benefitIdsOfJob", benefitIdsOfJob);
        return "home-layout";
    }

    @PostMapping("/update")
    public String updateJob(
            @ModelAttribute("job") Job job,
            @RequestParam(value = "selectedSkills", required = false) List<Long> selectedSkillIds,
            @RequestParam(value = "selectedBenefits", required = false) List<Long> selectedBenefitIds,
            @RequestParam("salaryFrom") Long salaryRangeFrom,
            @RequestParam(name = "salaryTo" , required=false) Long salaryRangeTo,
            RedirectAttributes redirectAttributes) {

        if (job.getId() == null) {
            throw new RuntimeException("Job ID is required for updating!");
        }
        // Editedby
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Optional<User> userOptional = userRepository.findByUsername(username);
        User user = userOptional.get();
        job.setPostedBy(user.getId());

        //salary
        String salaryRange = salaryRangeTo != null
                ? salaryRangeFrom + " VND - " + salaryRangeTo + " VND"
                : salaryRangeFrom + " VND";
        job.setSalaryRange(salaryRange);
        job.setLastUpdatedDate(LocalDate.now());
        String errorMsg = job.checkJob();
        if (!errorMsg.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", errorMsg);
            return "redirect:/job/view-jobs";
        }
        jobService.editJob(job.getId(), job);
        // Update job skills
        jobService.updateJobSkills(job.getId(), selectedSkillIds);
        jobService.updateJobBenefits(job.getId(), selectedBenefitIds);
        redirectAttributes.addFlashAttribute("message", "Job edited successfully.");
        return "redirect:/job/view-jobs";
    }

    @GetMapping("/delete/{id}")
    public String deleteJob(@PathVariable("id") Long id,RedirectAttributes redirectAttributes) {
        jobService.deleteJob(id);
        redirectAttributes.addFlashAttribute("message", "Job deleted successfully.");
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
    @PostMapping("/import")
    public String importJobs(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "File is empty!");
            return "redirect:/job/view-jobs";
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Optional<User> userOptional = userRepository.findByUsername(username);
        User user = userOptional.get();

        try (InputStream inputStream = file.getInputStream()) {
            List<Job> jobs = JobExcelImportUtil.importJobList(inputStream, skillRepository, benefitRepository);
            for (Job job : jobs) {
                job.setPostedBy(user.getId());
                job.setCreatedDate(LocalDate.now());
                job.setLastUpdatedDate(LocalDate.now());
                String errorMsg = job.checkJob();
                if (!errorMsg.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", errorMsg);
                    return "redirect:/job/view-jobs";
                }
                jobService.addJob(job);
            }
            redirectAttributes.addFlashAttribute("message", "Jobs imported successfully.");
            return "redirect:/job/view-jobs";
        } catch (IOException e) {
            e.printStackTrace(); // optional logging
            redirectAttributes.addFlashAttribute("error", "Import failed: " + e.getMessage());
            return "redirect:/job/view-jobs";
        }
    }

}
