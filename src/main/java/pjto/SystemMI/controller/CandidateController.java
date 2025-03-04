package pjto.SystemMI.controller;



import jakarta.annotation.PostConstruct;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.service.CandidateService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/admin")
@MultipartConfig
public class CandidateController {
    private CandidateService candidateService;
    List<String> status;
    @Autowired
    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }
    @PostConstruct
    public void initData()
    {
        //add status
        status = new ArrayList<>();
        status.add("Open");
        status.add("Waiting for interview");
        status.add("Interviewed");
        status.add("Offered");
        status.add("Failed");
        status.add("Offer rejected");
        status.add("Banned");

    }

    @GetMapping("/candidate-list")
    public String candidateList(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String statusFilter,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {

        // Fetch filtered and paginated candidates
        List<Candidate> candidates = candidateService.getCandidates(page, size, search, statusFilter);

        // Get total pages count
        int totalCandidates = candidateService.countCandidate(search, statusFilter);
        int totalPages = (int) Math.ceil((double) totalCandidates / size);

        // Add attributes for Thymeleaf
        model.addAttribute("candidates", candidates);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("statuses", status);  // List of status options for the dropdown
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", statusFilter);

        return "candidate-list"; // Load candidate-list.html
    }


    @GetMapping("/candidates/{id}")
    public String viewCandidate(@PathVariable("id") int id, Model model) {
        Candidate candidate = candidateService.getCandidate(id);
        model.addAttribute("candidate", candidate);
        System.out.println(candidate.getFullName());
        return "candidate"; // This refers to "candidate.html" Thymeleaf template
    }

    @GetMapping("/ban/{id}")
    public String ban(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
        Candidate candidate = candidateService.getCandidate(id);
        if (candidate != null && !candidate.getStatus().equals("Banned")) {
            candidate.setStatus("Banned");
            redirectAttributes.addFlashAttribute("successMessage", "Candidate has been banned successfully.");
        }
        else if (candidate == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Candidate has not been banned.");
        }
        else {
            redirectAttributes.addFlashAttribute("errorMessage", "Candidate has already been banned.");
        }
        candidateService.updateCandidate(candidate);
        return "redirect:/admin/candidate-list";
    }

    @GetMapping("/candidate-list/new")
    public String addNewCandidate(Model model) {
        model.addAttribute("candidate", new Candidate());
        return "candidate-add";
    }
    @PostMapping("/candidate-list/new")
    public String addNewCandidate(@Valid @ModelAttribute("candidate") Candidate candidate,
                                  BindingResult result,
                                  @RequestParam("resumeFile") MultipartFile resume,
                                  RedirectAttributes redirectAttribute,
                                  Model model
            ) {
        if (result.hasErrors()) {
            return "candidate-add"; // Return form with validation errors
        }

        String fileName = saveResumeFile(resume);
        if (fileName!=null) {
            candidate.setResume(fileName);
        }
        candidate.setTimeCreated(new Date());
        try {
            candidateService.saveCandidate(candidate);
            redirectAttribute.addFlashAttribute("successMessage", "Added successfully");
        } catch (Exception e) {
            redirectAttribute.addFlashAttribute("errorMessage", "Failed to add candidate. Error: " + e.getMessage());
        }
        return "redirect:/admin/candidate-list";
    }

    private String saveResumeFile(MultipartFile resume) {
        if (resume.isEmpty()) {
            return null; // No file uploaded
        }

        try {
            // 1. Define the upload directory
            String uploadDir = "uploads/resumes/";
            File uploadPath = new File(uploadDir);
            if (!uploadPath.exists()) {
                uploadPath.mkdirs(); // Create directory if not exists
            }

            // 2. Clean file name to avoid security risks
            String fileName = StringUtils.cleanPath(resume.getOriginalFilename());

            // 3. Save file to the directory
            Path filePath = Paths.get(uploadDir + fileName);
            resume.transferTo(filePath);

            return fileName; // Return saved file name

        } catch (IOException e) {
            e.printStackTrace();
            return null; // Return null if saving fails
        }
    }
}
