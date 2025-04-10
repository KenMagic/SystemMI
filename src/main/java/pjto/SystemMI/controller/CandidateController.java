package pjto.SystemMI.controller;



import jakarta.annotation.PostConstruct;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pjto.SystemMI.model.*;
import pjto.SystemMI.service.CandidateService;
import pjto.SystemMI.service.CandidateSkillService;
import pjto.SystemMI.service.SkillService;
import pjto.SystemMI.service.UserService;
import pjto.SystemMI.util.CandidateExcelUtil;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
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
    private final String home = "home-layout";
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
    public void initData() {
        status = new ArrayList<>();
        status.add("Waiting for interview");
        status.add("Waiting for approval");
        status.add("Waiting for response");
        status.add("Open");
        status.add("Passed Interview");
        status.add("Approved Offer");
        status.add("Rejected Offer");
        status.add("Accepted offer");
        status.add("Declined offer");
        status.add("Cancelled offer");
        status.add("Failed interview");
        status.add("Cancelled interview");
        status.add("Banned");
    }


    @GetMapping("/candidate-list")
    public String candidateList(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String statusFilter,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        // Fetch filtered and paginated candidates
        List<Candidate> candidates = candidateService.getCandidates(page, size, search, statusFilter, (UserDetails)principal);

        // Get total pages count
        int totalCandidates = candidateService.countCandidate(search, statusFilter, (UserDetails)principal);
        int totalPages = (int) Math.ceil((double) totalCandidates / size);

        // Add attributes for Thymeleaf
        model.addAttribute("candidates", candidates);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("statuses", status);  // List of status options for the dropdown
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", statusFilter);
        loadLayout(model, "Candidate List", "candidate-list");

        return home; // Load candidate-list.html
    }


    @GetMapping("/{id}")
    public String viewCandidate(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttribute) {
        if (candidateService.getCandidate(id)== null)
        {
            redirectAttribute.addFlashAttribute("errorMessage", "Candidate not found");
            return "redirect:/candidate/candidate-list";
        }
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (((UserDetails)principal).getAuthorities().stream().anyMatch(role -> role.getAuthority().equalsIgnoreCase("ROLE_INTERVIEWER"))) {
            boolean found = false;
            List<InterviewSchedule> schedule = candidateService.getCandidate(id).getInterviewSchedules();
            for(InterviewSchedule i : schedule)
            {
                if (i.getInterviewer().equals(((UserDetails) principal).getUsername()))
                {
                    found = true;
                }
            }
            if (!found)
            {
                redirectAttribute.addFlashAttribute("errorMessage", "You are not assigned to this candidate");
                return "redirect:/candidate/candidate-list";
            }
        }
        Candidate candidate = candidateService.getCandidate(id);
        model.addAttribute("candidate", candidate);
        List<Skill> skills = candidateSkillService.findSkillsByCandidateId(Long.valueOf(id));
        model.addAttribute("skill", skills);
        System.out.println(candidate.getFullName());
        loadLayout(model, "Candidate List > Candidate", "candidate");
        return home; //return home layout
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN', 'MANAGER')")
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
        List<Skill> skills = skillService.findAll();
        model.addAttribute("skills", skills);

        loadLayout(model, "Candidate List > Add new candidate", "candidate-add");
        return home;
    }
    @PostMapping("/new")
    public String addNewCandidate(@Valid @ModelAttribute("candidate") Candidate candidate,
                                  BindingResult result,
                                  @RequestParam("resumeFile") MultipartFile resume,
                                  @RequestParam(value = "selectedSkill", required = false) List<Integer> selectedSkill,
                                  @RequestParam("ownerHrId") Long ownerHrId,
                                  RedirectAttributes redirectAttribute,
                                  Model model
            ) {
        if (result.hasErrors()) {
            result.getAllErrors().forEach(error -> System.out.println(error.getDefaultMessage()));
            loadCandidateData(model, candidate, null, "candidate-add", "Candidate List > Add a candidate");
            return home; // Return form with validation errors
        }
        if(selectedSkill == null || selectedSkill.isEmpty())
        {
            loadCandidateData(model, candidate, "Select at least 1 skill.", "candidate-add", "Candidate List > Add a candidate");
            return home;
        }

        String fileName = saveResumeFile(resume);
        if (fileName!=null) {
            candidate.setResume(fileName);
        }
        candidate.setTimeCreated(new Date());

        try {
            candidate.setOwnerHr(userService.findById(ownerHrId));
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
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN', 'MANAGER')")
    @GetMapping("/edit/{id}")
    public String editCandidate(@PathVariable("id") long id, Model model) {
        Candidate candidate = candidateService.getCandidate(id);
        model.addAttribute("candidate", candidate);
        loadCandidateData(model, candidate, null, "candidate-edit", "Candidate List > Edit a candidate");
        return home;
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @PostMapping("/edit")
    public String updateCandidate(@Valid @ModelAttribute("candidate") Candidate candidate,
                                  BindingResult result,
                                  @RequestParam(value = "resumeFile", required = false) MultipartFile resume,
                                  @RequestParam(value = "selectedSkill", required = false) List<Integer> selectedSkill,
                                  @RequestParam("ownerHrId") Long ownerHrId,
                                  RedirectAttributes redirectAttribute,
                                  Model model) {
        Candidate existingCandidate = candidateService.getCandidate(candidate.getCandidatesID());
        if (result.hasErrors()) {
            List<FieldError> filteredErrors = new ArrayList<>();

            for (FieldError error : result.getFieldErrors()) {
                boolean isEmailError = "email".equals(error.getField());
                boolean isPhoneError = "phoneNumber".equals(error.getField());
                if (!(isEmailError && candidate.getEmail().equals(existingCandidate.getEmail())) &&
                        !(isPhoneError && candidate.getPhoneNumber().equals(existingCandidate.getPhoneNumber()))) {
                    filteredErrors.add(error);
                }
            }
            result = new BeanPropertyBindingResult(candidate, "candidate");
            for (FieldError error : filteredErrors) {
                result.addError(error);
            }
            if (!filteredErrors.isEmpty()) {
                model.addAttribute("existCandidate", existingCandidate);
                loadCandidateData(model, candidate, null, "candidate-edit", "Candidate List > Edit a candidate");
                return home;
            }// Return form with validation errors
        }
        if(selectedSkill == null || selectedSkill.isEmpty())
        {
            model.addAttribute("existCandidate", existingCandidate);
            loadCandidateData(model, candidate, "Select at least 1 skill.", "candidate-edit", "Candidate List > Edit a candidate");
            return home;
        }

        if (existingCandidate == null) {
            redirectAttribute.addFlashAttribute("errorMessage", "Candidate not found");
            return "redirect:/candidate/candidate-list";
        }
        // Handle CV file update
        if (resume != null && !resume.isEmpty()) {
            String fileName = saveResumeFile(resume);
            if (fileName != null) {
                candidate.setResume(fileName);
            }
        }
        else {
            candidate.setResume(existingCandidate.getResume());
        }

        try {
            if(candidate.getOwnerHr().getId().equals(ownerHrId))
            {
                candidate.setOwnerHr(userService.findById(ownerHrId));
            }
            candidateSkillService.updateSkill(candidate,selectedSkill);
            candidateService.updateCandidate(candidate);

            System.out.println(candidate);
            redirectAttribute.addFlashAttribute("successMessage", "Updated successfully");
        } catch (Exception e) {
            redirectAttribute.addFlashAttribute("errorMessage", "Failed to update candidate. Error: " + e.getMessage());
        }

        return "redirect:/candidate/candidate-list";
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN', 'MANAGER')")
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

    @GetMapping("/uploads/resumes/{filename}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) throws IOException {
        System.out.println("Filename received: " + filename);
        Path filePath = Paths.get(System.getProperty("user.dir"), "uploads/resumes", filename).normalize();
        System.out.println("Resolved file path: " + filePath.toAbsolutePath());
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() || resource.isReadable()) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } else {
            throw new RuntimeException("File not found: " + filename);
        }
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN', 'MANAGER')")
    @GetMapping("/reset/{id}")
    public String reset(@PathVariable long id, RedirectAttributes redirectAttributes)
    {
        Candidate curr = candidateService.getCandidate(id);
        if (curr.getStatus().equals("Open")
                || curr.getStatus().equals("Waiting for interview")
                || curr.getStatus().equals("Waiting for response"))
        {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot reset candidate " + curr.getFullName());
            return "redirect:/candidate/candidate-list";
        }
        curr.setStatus("Open");
        candidateService.updateCandidate(curr);
        redirectAttributes.addFlashAttribute("successMessage", "Reset Successful "+curr.getFullName());
        return "redirect:/candidate/candidate-list";
    }
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN', 'MANAGER')")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCandidatesToExcel() {
        try {
            List<Candidate> candidateList = candidateService.getCandidates(); // Fetch all candidates
            ByteArrayInputStream inStream = CandidateExcelUtil.exportCandidateList(candidateList);

            byte[] excelData = inStream.readAllBytes();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=candidate_list.xlsx");
            headers.add("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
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
    private void loadCandidateData(Model model, Candidate candidate, String errorMessage, String content, String tittle) {
        List<User> users = userService.findAll();
        List<User> recruiters = users.stream()
                .filter(user -> user.getRole() == Role.RECRUITER)
                .collect(Collectors.toList());
        List<Skill> existSkill = candidateSkillService.findSkillsByCandidateId(candidate.getCandidatesID());

        model.addAttribute("existSkill", existSkill);
        model.addAttribute("recruiters", recruiters);
        model.addAttribute("skills", skillService.findAll());

        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
        }
        loadLayout(model, tittle, content);
    }
    private void loadLayout(Model model, String tittle, String content)
    {
        model.addAttribute("content", content);
        model.addAttribute("tittle", tittle);
    }


    @GetMapping("/phone/{phoneNumber}")
    public ResponseEntity<Candidate> getCandidateByPhone(@PathVariable String phoneNumber) {
        Candidate candidate = candidateService.getCandidateByPhoneNumber(phoneNumber);
        if (candidate != null) {
            return ResponseEntity.ok(candidate);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
