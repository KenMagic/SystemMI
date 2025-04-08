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
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;
import pjto.SystemMI.service.CandidateService;
import pjto.SystemMI.service.InterviewScheduleService;
import pjto.SystemMI.service.OfferService;
import pjto.SystemMI.util.ExcelUtil;
import pjto.SystemMI.service.UserService;

import java.io.IOException;
import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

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
    public String showCreateOfferForm(Model model) {
        model.addAttribute("offer", new Offer());
        model.addAttribute("candidates", candidateService.getCandidates());
        model.addAttribute("approvers", userService.findByRole(Role.MANAGER));
        model.addAttribute("recruiters", userService.findByRole(Role.RECRUITER));
        model.addAttribute("content", "offer-add");
        model.addAttribute("tittle", "Add Offer");
        return "home-layout";
    }

    @PostMapping
    public String createOffer(@ModelAttribute Offer offer, Model model) {
        try {
            offerService.createOffer(offer);
            return "redirect:/offers";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to create offer: " + e.getMessage());
            model.addAttribute("offer", offer);
            return "home-layout";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditOfferForm(@PathVariable Long id, Model model) {
        Optional<Offer> offer = offerService.viewOffer(id);
        if (offer.isPresent()) {
            Offer existingOffer = offer.get();
            model.addAttribute("offer", existingOffer);
            model.addAttribute("interviewNote", existingOffer.getInterviewSchedule() != null ?
                    existingOffer.getInterviewSchedule().getNote() : "No Note Available");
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
            model.addAttribute("content", "offer-edit");
            model.addAttribute("approvers", userService.findByRole(Role.MANAGER));
            model.addAttribute("recruiters", userService.findByRole(Role.RECRUITER));
            model.addAttribute("contractTypes", offerService.getContractTypes());
            return "home-layout";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to update offer: " + e.getMessage());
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

//TODO: VALIDATE DATE BEFORE DOWNLOADING
//    @PostMapping("/export")
//    private String processExportOfferRequest(@RequestParam("startDate") LocalDate startDate,
//                                             @RequestParam("endDate") LocalDate endDate,
//                                             Model model,
//                                             HttpServletRequest request) {
//        if (startDate.isAfter(endDate)) {
//            model.addAttribute("error", "Start date cannot be after end date !");
//            return "export-offer-test";
//        }
//
//        //Before sending to download, check if there is offer between dates first
//
//        //redirect to actual download
//        request.setAttribute(
//                View.RESPONSE_STATUS_ATTRIBUTE, HttpStatus.TEMPORARY_REDIRECT);
//        return "redirect:/download-offer";
//    }

    //TODO: ADD MULTIPLE EXTENSION SUPPORT: XLSX, XLS, CSV
    @PostMapping("/export")
    private ResponseEntity<Resource> testDownload(@RequestParam("startDate") LocalDate startDate,
                                                  @RequestParam("endDate") LocalDate endDate) throws IOException {
        //Expected format: OfferList-<startDate>_<endDate>
        String fileName = "OfferList-" + startDate + "_" + endDate + ".xlsx";
        List<Offer> offers = offerService.getAllOffers();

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
}
