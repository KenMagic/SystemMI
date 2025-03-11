package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.service.OfferService;

import java.util.List;

@Controller
@RequestMapping("/offers")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping
    public String getAllOffers(Model model) {
        List<Offer> offers = offerService.getAllOffers();
        model.addAttribute("offers", offers);
        model.addAttribute("offer", new Offer());
        return "offer";
    }

    @GetMapping("/{id}")
    public String getOfferById(@PathVariable Long id, Model model) {
        Offer offer = offerService.getOfferById(id);
        model.addAttribute("offer", offer);
        return "offer-detail";
    }

    @PostMapping
    public String createOffer(@ModelAttribute Offer offer) {
        offerService.createOffer(offer);
        return "redirect:/offers";
    }

    @PostMapping("/{id}")
    public String updateOffer(@PathVariable Long id, @ModelAttribute Offer offer) {
        offerService.updateOffer(id, offer);
        return "redirect:/offers";
    }

    @GetMapping("/delete/{id}")
    public String deleteOffer(@PathVariable Long id) {
        offerService.deleteOffer(id);
        return "redirect:/offers";
    }
}
