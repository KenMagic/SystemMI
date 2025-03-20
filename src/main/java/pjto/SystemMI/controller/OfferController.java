package pjto.SystemMI.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.service.InterviewScheduleService;
import pjto.SystemMI.service.OfferService;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/offers")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }
    @GetMapping
    public String listOffers(Model model) {
        List<Offer> offers = offerService.getAllOffers();
        model.addAttribute("offers", offers);
        return "offer";
    }
    @GetMapping("/{id}")
    public String viewOfferDetail(@PathVariable Long id, Model model) {
        Optional<Offer> offer = offerService.viewOffer(id);
        if (offer.isPresent()) {
            model.addAttribute("offer", offer.get());
            model.addAttribute("interviewNote", offer.get().getInterviewSchedule() != null ?
                    offer.get().getInterviewSchedule().getNote() : "No Note Available");
            return "offer-detail";
        } else {
            return "redirect:/offers?error=OfferNotFound";
        }
    }

    @GetMapping("/add")
    public String showCreateOfferForm(Model model) {
        model.addAttribute("offer", new Offer());
        return "offer-add";
    }

    @PostMapping
    public String createOffer(@ModelAttribute Offer offer) {
        offerService.createOffer(offer);
        return "redirect:/offers";
    }
}

