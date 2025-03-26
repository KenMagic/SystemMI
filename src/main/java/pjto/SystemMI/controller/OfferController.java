package pjto.SystemMI.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.service.CandidateService;
import pjto.SystemMI.service.InterviewScheduleService;
import pjto.SystemMI.service.OfferService;
import pjto.SystemMI.service.UserService;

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
                             Model model) {
        List<Offer> offers = offerService.searchOffers(search, status);
        List<String> statuses = offerService.getAllStatuses(); // Lấy danh sách trạng thái để hiển thị

        model.addAttribute("offers", offers);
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
            model.addAttribute("candidates", candidateService.getCandidates());
            model.addAttribute("approvers", userService.findByRole(Role.MANAGER));
            model.addAttribute("recruiters", userService.findByRole(Role.RECRUITER));
            model.addAttribute("contractTypes", offerService.getContractTypes());
            model.addAttribute("recruiters", offerService.getRecruiters());
            model.addAttribute("content", "offer-edit");
            model.addAttribute("tittle", "Edit Offer");
            return "home-layout";
        } else {
            model.addAttribute("error", "Offer not found!");
            return "redirect:/offers";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateOffer(@PathVariable Long id, @ModelAttribute Offer offer, Model model) {
        try {
            offerService.updateOffer(id, offer);
            return "redirect:/offers";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to update offer: " + e.getMessage());
            model.addAttribute("offer", offer);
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
}
