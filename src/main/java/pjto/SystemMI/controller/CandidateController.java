package pjto.SystemMI.controller;



import jakarta.annotation.PostConstruct;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.model.User;
import pjto.SystemMI.service.CandidateService;
import pjto.SystemMI.service.CandidateSkillService;
import pjto.SystemMI.service.SkillService;
import pjto.SystemMI.service.UserService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
/*
* TODO
*  Change request mapping
*  Limit candidate list of intervewer

 */
@Controller
@RequestMapping("/candidate")
@MultipartConfig
public class CandidateController {
    private final CandidateService candidateService;
    private final SkillService skillService;
    private final UserService userService;
    private final CandidateSkillService candidateSkillService;
    List<String> status;
    @Autowired
    public CandidateController(CandidateService candidateService,
                               SkillService skillService,
                               UserService userService,
                               CandidateSkillService candidateSkillService) {
        this.candidateService = candidateService;
        this.skillService = skillService;
        this.userService = userService;
        this.candidateSkillService = candidateSkillService;
    }
    @InitBinder
    public void initBinder(WebDataBinder webDataBinder)
    {
        StringTrimmerEditor stringTrimmerEditor = new StringTrimmerEditor(true);
        webDataBinder.registerCustomEditor(String.class, stringTrimmerEditor);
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


    @GetMapping("/{id}")
    public String viewCandidate(@PathVariable("id") long id, Model model) {
        Candidate candidate = candidateService.getCandidate(id);
        model.addAttribute("candidate", candidate);
        List<Skill> skills = candidateSkillService.findSkillsByCandidateId(Long.valueOf(id));
        model.addAttribute("skill", skills);
        System.out.println(candidate.getFullName());
        return "candidate"; // This refers to "candidate.html" Thymeleaf template
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @GetMapping("/ban/{id}")
    public String ban(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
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
        return "redirect:/candidate/candidate-list";
    }

    @GetMapping("/new")
    public String addNewCandidate(Model model) {
        Candidate candidate = new Candidate();
        candidate.setStatus("Open");
        List<User> users= userService.findAll();
        List<User> recruiters = users.stream()
                .filter(user -> user.getRole() == Role.RECRUITER)
                .collect(Collectors.toList());
        model.addAttribute("recruiters", recruiters);
        model.addAttribute("candidate", candidate);
        model.addAttribute("skills", skillService.findAll());
        return "candidate-add";
    }
    @PostMapping("/new")
    public String addNewCandidate(@Valid @ModelAttribute("candidate") Candidate candidate,
                                  BindingResult result,
                                  @RequestParam("resumeFile") MultipartFile resume,
                                  @RequestParam(value = "selectedSkill", required = false) List<Integer> selectedSkill,
                                  RedirectAttributes redirectAttribute,
                                  Model model
            ) {
        if (result.hasErrors()) {
            result.getAllErrors().forEach(error -> System.out.println(error.getDefaultMessage()));
            List<User> users = userService.findAll();
            List<User> recruiters = users.stream()
                    .filter(user -> user.getRole() == Role.RECRUITER)
                    .collect(Collectors.toList());

            model.addAttribute("recruiters", recruiters);
            model.addAttribute("skills", skillService.findAll());
            return "candidate-add"; // Return form with validation errors
        }
        if(candidateService.existEmail(candidate.getEmail()))
        {
            List<User> users = userService.findAll();
            List<User> recruiters = users.stream()
                    .filter(user -> user.getRole() == Role.RECRUITER)
                    .collect(Collectors.toList());
            model.addAttribute("errorMessage", "Email already in use.");
            model.addAttribute("recruiters", recruiters);
            model.addAttribute("skills", skillService.findAll());
            return "candidate-add";
        }
        if(selectedSkill == null || selectedSkill.isEmpty())
        {
            List<User> users = userService.findAll();
            List<User> recruiters = users.stream()
                    .filter(user -> user.getRole() == Role.RECRUITER)
                    .collect(Collectors.toList());
            model.addAttribute("errorMessage", "Select at least 1 skill.");
            model.addAttribute("recruiters", recruiters);
            model.addAttribute("skills", skillService.findAll());
            return "candidate-add";
        }

        String fileName = saveResumeFile(resume);
        if (fileName!=null) {
            candidate.setResume(fileName);
        }
        candidate.setTimeCreated(new Date());

        try {
            candidateService.saveCandidate(candidate);
            candidateSkillService.updateSkill(candidate, selectedSkill);
            redirectAttribute.addFlashAttribute("successMessage", "Added successfully");
        } catch (Exception e) {
            System.out.println(e.getMessage());
            redirectAttribute.addFlashAttribute("errorMessage", "Failed to add candidate. Error: " + e.getMessage());
        }
        return "redirect:/candidate/candidate-list";
    }

    //edit
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @GetMapping("/edit/{id}")
    public String editCandidate(@PathVariable("id") long id, Model model) {
        List<User> users = userService.findAll();
        List<User> recruiters = users.stream()
                .filter(user -> user.getRole() == Role.RECRUITER)
                .collect(Collectors.toList());
        Candidate candidate = candidateService.getCandidate(id);
        List<Skill> existSkill = candidateSkillService.findSkillsByCandidateId(id);
        model.addAttribute("recruiters",recruiters);
        model.addAttribute("existSkill", existSkill);
        model.addAttribute("candidate", candidate);
        model.addAttribute("skills", skillService.findAll());
        return "candidate-edit";
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @PostMapping("/edit")
    public String updateCandidate(@Valid @ModelAttribute("candidate") Candidate candidate,
                                  BindingResult result,
                                  @RequestParam(value = "resumeFile", required = false) MultipartFile resume,
                                  @RequestParam(value = "selectedSkill", required = false) List<Integer> selectedSkill,
                                  RedirectAttributes redirectAttribute,
                                  Model model) {
        if (result.hasErrors()) {
            result.getAllErrors().forEach(error -> System.out.println(error.getDefaultMessage()));
            List<User> users = userService.findAll();
            List<User> recruiters = users.stream()
                    .filter(user -> user.getRole() == Role.RECRUITER)
                    .collect(Collectors.toList());
            List<Skill> existSkill = candidateSkillService.findSkillsByCandidateId(candidate.getCandidatesID());
            model.addAttribute("existSkill", existSkill);
            model.addAttribute("recruiters", recruiters);
            model.addAttribute("skills", skillService.findAll());
            return "candidate-edit"; // Return form with validation errors
        }
        Candidate existingCandidate = candidateService.getCandidate(candidate.getCandidatesID());
        if(!existingCandidate.getEmail().equals(candidate.getEmail()) && candidateService.existEmail(candidate.getEmail()))
        {
            List<User> users = userService.findAll();
            List<User> recruiters = users.stream()
                    .filter(user -> user.getRole() == Role.RECRUITER)
                    .collect(Collectors.toList());
            List<Skill> existSkill = candidateSkillService.findSkillsByCandidateId(candidate.getCandidatesID());
            model.addAttribute("existSkill", existSkill);
            model.addAttribute("errorMessage", "Email already in use.");
            model.addAttribute("recruiters", recruiters);
            model.addAttribute("skills", skillService.findAll());
            return "candidate-edit";
        }
        if(selectedSkill == null || selectedSkill.isEmpty())
        {
            List<User> users = userService.findAll();
            List<User> recruiters = users.stream()
                    .filter(user -> user.getRole() == Role.RECRUITER)
                    .collect(Collectors.toList());
            List<Skill> existSkill = candidateSkillService.findSkillsByCandidateId(candidate.getCandidatesID());
            model.addAttribute("existSkill", existSkill);
            model.addAttribute("errorMessage", "Select at least 1 skill.");
            model.addAttribute("recruiters", recruiters);
            model.addAttribute("skills", skillService.findAll());
            return "candidate-edit";
        }

        if (existingCandidate == null) {
            redirectAttribute.addFlashAttribute("errorMessage", "Candidate not found");
            return "redirect:/candidate/candidate-list";
        }

        // Update fields except for fixed status
        existingCandidate.setFullName(candidate.getFullName());
        existingCandidate.setDateOfBirth(candidate.getDateOfBirth());
        existingCandidate.setPhoneNumber(candidate.getPhoneNumber());
        existingCandidate.setEmail(candidate.getEmail());
        existingCandidate.setAddress(candidate.getAddress());
        existingCandidate.setGender(candidate.getGender());
        existingCandidate.setPosition(candidate.getPosition());
        existingCandidate.setOwnerHr(candidate.getOwnerHr());
        existingCandidate.setYearOfExperience(candidate.getYearOfExperience());
        existingCandidate.setHighestLevel(candidate.getHighestLevel());
        existingCandidate.setNote(candidate.getNote());
        existingCandidate.setStatus(candidate.getStatus());

        // Handle CV file update
        if (resume != null && !resume.isEmpty()) {
            String fileName = saveResumeFile(resume);
            if (fileName != null) {
                existingCandidate.setResume(fileName);
            }
        }

        try {
            candidateSkillService.updateSkill(existingCandidate,selectedSkill);
            candidateService.updateCandidate(existingCandidate);
            System.out.println(existingCandidate);
            redirectAttribute.addFlashAttribute("successMessage", "Updated successfully");
        } catch (Exception e) {
            redirectAttribute.addFlashAttribute("errorMessage", "Failed to update candidate. Error: " + e.getMessage());
        }

        return "redirect:/candidate/candidate-list";
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @GetMapping("/delete/{id}")
    public String deleteCandidate(@PathVariable("id") long id,
                                  RedirectAttributes redirectAttributes)
    {
        Candidate c = candidateService.getCandidate(id);
        if(c==null)
        {
            redirectAttributes.addFlashAttribute("errorMessage", "An error occur");
            return "redirect:/candidate/candidate-list";
        }
        if (!c.getStatus().equals("Open"))
        {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid action ඞ");
            return "redirect:/candidate/candidate-list";
        }
        candidateService.deleteCandidate(id);
        redirectAttributes.addFlashAttribute("successMessage", "Deleted Successful");

        return "redirect:/candidate/candidate-list";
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
