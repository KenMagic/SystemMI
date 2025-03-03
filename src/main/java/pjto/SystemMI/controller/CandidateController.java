package pjto.SystemMI.controller;



import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.service.CandidateService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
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

}
