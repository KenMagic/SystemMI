package pjto.SystemMI.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.*;
import pjto.SystemMI.service.CandidateService;
import pjto.SystemMI.service.InterviewScheduleService;
import pjto.SystemMI.service.OfferService;
import pjto.SystemMI.util.ExcelUtil;
import pjto.SystemMI.service.UserService;

import java.io.IOException;
import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/offers")
public class OfferController {

    private final OfferService offerService;
    private final InterviewScheduleService interviewScheduleService;
    private final CandidateService candidateService;
    private final UserService userService;

    public OfferController(OfferService offerService, InterviewScheduleService interviewScheduleService, CandidateService candidateService, UserService userService) {
        this.offerService = offerService;
        this.interviewScheduleService = interviewScheduleService;
        this.candidateService = candidateService;
        this.userService = userService;
    }

    @GetMapping
    public String listOffers(@RequestParam(required = false) String search,
                             @RequestParam(required = false) String status,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "7") int size,
                             Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Offer> offerPage = offerService.searchOffers(search, status, pageable);
        List<String> statuses = offerService.getAllStatuses();

        model.addAttribute("offers", offerPage); // <== Page object
        model.addAttribute("search", search);
        model.addAttribute("status", status);
        model.addAttribute("statuses", statuses);
        model.addAttribute("content", "offer");
        model.addAttribute("tittle", "Offer");
        return "home-layout";
    }

    @GetMapping("/{id}")
    public String viewOfferDetail(@PathVariable Long id, Model model) {
        Optional<Offer> offer = offerService.viewOffer(id);
        if (offer.isPresent()) {
            model.addAttribute("offer", offer.get());
            model.addAttribute("interviewNote", offer.get().getInterviewSchedule() != null ?
                    offer.get().getInterviewSchedule().getNote() : "No Note Available");
            model.addAttribute("content", "offer-detail");
            model.addAttribute("tittle", "View Offer Detail");
            return "home-layout";
        } else {
            model.addAttribute("error", "Offer not found!");
            return "redirect:/offers";
        }
    }

    @GetMapping("/add")
    public String showAddOfferForm(Model model) {
        Offer newOffer = new Offer();
        model.addAttribute("offer", newOffer);

        model.addAttribute("candidates", candidateService.getCandidates());
        model.addAttribute("passedSchedules", interviewScheduleService.getPassedSchedules());
        model.addAttribute("approvers", userService.findByRole(Role.MANAGER));
        model.addAttribute("recruiters", userService.findByRole(Role.RECRUITER));
        model.addAttribute("contractTypes", offerService.getContractTypes());

        model.addAttribute("content", "offer-add");
        model.addAttribute("tittle", "Add New Offer");
        return "home-layout";
    }

    @PostMapping("/add")
    public String addOffer(@ModelAttribute Offer offer, Model model) {
        try {
            System.out.println(offer);
            offerService.createOffer(offer);
            return "redirect:/offers";
        } catch (Exception e) {
            System.out.println(e.getMessage());

            model.addAttribute("error", "Failed to add offer: " + e.getMessage());
            model.addAttribute("offer", offer);
            model.addAttribute("candidates", candidateService.getCandidates());
            model.addAttribute("passedSchedules", interviewScheduleService.getPassedSchedules());
            model.addAttribute("approvers", userService.findByRole(Role.MANAGER));
            model.addAttribute("recruiters", userService.findByRole(Role.RECRUITER));
            model.addAttribute("contractTypes", offerService.getContractTypes());
            model.addAttribute("content", "offer-add");
            model.addAttribute("tittle", "Add New Offer");
            return "home-layout";
        }
    }




    @GetMapping("/edit/{id}")
    public String showEditOfferForm(@PathVariable Long id, Model model) {
        Optional<Offer> offer = offerService.viewOffer(id);
        if (offer.isPresent()) {
            Offer existingOffer = offer.get();
            model.addAttribute("offer", existingOffer);

            model.addAttribute("passedSchedules", interviewScheduleService.getPassedSchedules());
            model.addAttribute("approvers", userService.findByRole(Role.MANAGER));
            model.addAttribute("recruiters", userService.findByRole(Role.RECRUITER));
            model.addAttribute("contractTypes", offerService.getContractTypes());
            model.addAttribute("content", "offer-edit");
            model.addAttribute("tittle", "Edit Offer");
            List<User> l = userService.findByRole(Role.MANAGER);
            System.out.println(l);
            System.out.println(userService.findByRole(Role.RECRUITER));
            return "home-layout";

        } else {
            model.addAttribute("error", "Offer not found!");
            return "redirect:/offers";
        }
    }

    @PostMapping ("/edit-offer")
    public String updateOffer( @ModelAttribute Offer offerEdit, Model model) {
        try {
            offerService.updateOffer(offerEdit.getId(), offerEdit);
            model.addAttribute("offer", offerService.viewOffer(offerEdit.getId()).get());
            model.addAttribute("passedSchedules", interviewScheduleService.getPassedSchedules());
            model.addAttribute("approvers", userService.findByRole(Role.MANAGER));
            model.addAttribute("recruiters", userService.findByRole(Role.RECRUITER));
            model.addAttribute("contractTypes", offerService.getContractTypes());
            model.addAttribute("content", "offer-edit");
            model.addAttribute("tittle", "Edit Offer");
            return "home-layout";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to update offer: " + e.getMessage());
            model.addAttribute("content", "offer-edit");
            model.addAttribute("offer", offerEdit);
            return "home-layout";
        }
    }
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        binder.registerCustomEditor(LocalDate.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) throws IllegalArgumentException {
                setValue(LocalDate.parse(text, dateFormatter));
            }
        });
    }

    @GetMapping("/export")
    private String showExportOfferForm(Model model) {
        model.addAttribute("content", "export-offer");
        model.addAttribute("tittle", "Export Offer");
        return "home-layout";
    }

    //TODO: VALIDATE DATE BEFORE DOWNLOADING IF NEEDED
    @PostMapping("/export")
    private ResponseEntity<Resource> exportOffersList(@RequestParam("startDate") LocalDate startDate,
                                                      @RequestParam("endDate") LocalDate endDate) throws IOException {
        //Expected format: OfferList-<startDate>_<endDate>
        String fileName = "OfferList-" + startDate + "_" + endDate + ".xlsx";
        List<Offer> offers = offerService.findOffersByDueDateBetween(startDate, endDate);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType
                .parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") //.xlsx
        );
        headers.setContentDisposition(ContentDisposition
                .attachment()
                .filename(fileName)
                .build()
        );

        ByteArrayResource resource = new ByteArrayResource(
                ExcelUtil.exportOfferList(offers).readAllBytes()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    @GetMapping("/fetch-info")
    @ResponseBody
    public ResponseEntity<?> fetchInfoByEmail(@RequestParam("email") String email) {
        Optional<InterviewSchedule> interview = interviewScheduleService.findByEmailAndResult(email, "Passed");
        if (interview.isPresent()) {
            InterviewSchedule i = interview.get();
            Candidate c = i.getCandidate();

            Map<String, Object> response = new HashMap<>();
            response.put("candidateName", c.getFullName());
            response.put("recruiterOwner", i.getRecruiterOwner());
            response.put("interviewTitle", i.getTitle());
            response.put("note", i.getNote());

            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No data found");
        }
    }

    @PostMapping("/approve/{id}")
    public String approveOffer(@PathVariable Long id, Model model) {
        offerService.updateStatus(id, "Approved");
        return "redirect:/offers/" + id;
    }

    @PostMapping("/reject/{id}")
    public String rejectOffer(@PathVariable Long id, Model model) {
        offerService.updateStatus(id, "Rejected");
        return "redirect:/offers/" + id;
    }

    @PostMapping("/cancel/{id}")
    public String cancelOffer(@PathVariable Long id, Model model) {
        offerService.updateStatus(id, "Cancelled");
        return "redirect:/offers/" + id;
    }

    @PostMapping("/send-to-candidate/{id}")
    public String markAsSentToCandidate(@PathVariable Long id) {
        offerService.updateStatus(id, "Waiting for Response");
        return "redirect:/offers/" + id;
    }

    @PostMapping("/accept-offer/{id}")
    public String acceptOffer(@PathVariable Long id) {
        offerService.updateStatus(id, "Accepted Offer");
        return "redirect:/offers/" + id;
    }

    @PostMapping("/decline-offer/{id}")
    public String declineOffer(@PathVariable Long id) {
        offerService.updateStatus(id, "Declined Offer");
        return "redirect:/offers/" + id;
    }

}
