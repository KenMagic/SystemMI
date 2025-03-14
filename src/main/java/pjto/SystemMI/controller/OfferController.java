package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.service.OfferService;

import java.util.Arrays;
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
    public ResponseEntity<Offer> getOfferById(@PathVariable Long id) {
        return offerService.viewOffer(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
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
    @GetMapping("/add")
    public String showCreateOfferForm(Model model) {
        model.addAttribute("offer", new Offer());

        model.addAttribute("candidates", Arrays.asList("Nguyễn Văn A", "Trần Thị B", "Lê Quốc C"));
        model.addAttribute("positions", Arrays.asList("Software Engineer", "Data Analyst", "HR Manager"));
        model.addAttribute("approvers", Arrays.asList("Trần Minh B", "Lê Thanh C", "Phạm Văn D"));
        model.addAttribute("contractTypes", Arrays.asList("Full-time", "Part-time", "Contract"));
        model.addAttribute("levels", Arrays.asList("Junior", "Mid", "Senior"));
        model.addAttribute("departments", Arrays.asList("IT", "HR", "Finance", "Marketing"));
        model.addAttribute("recruiters", List.of("Dairy", "Assigned to me"));

        return "offer-add";
    }
}
