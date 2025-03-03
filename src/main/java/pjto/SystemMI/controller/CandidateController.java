package pjto.SystemMI.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.service.CandidateService;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class CandidateController {
    private CandidateService candidateService;

    @Autowired
    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("candidate-list")
    public String candidateList(Model model) {
        List<Candidate> candidates = candidateService.getCandidates(); // Fetch candidates
        model.addAttribute("candidates", candidates); // Send to Thymeleaf
        return "candidate-list"; // Load candidate-list.html
    }
}
