package pjto.SystemMI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.repository.OfferRepository;
import pjto.SystemMI.service.OfferService;

import java.util.List;
import java.util.Optional;

@Service
public class OfferServiceImpl implements OfferService {

    @Autowired
    private OfferRepository offerRepository;

    @Override
    public List<Offer> getAllOffers() {
        return offerRepository.findAll();
    }

    @Override
    public Offer getOfferById(Long id) {
        return offerRepository.findById(id).orElse(null);
    }

    @Override
    public Offer createOffer(Offer offer) {
        return offerRepository.save(offer);
    }

    @Override
    public Offer updateOffer(Long id, Offer offer) {
        Optional<Offer> existingOffer = offerRepository.findById(id);
        if (existingOffer.isPresent()) {
            Offer updatedOffer = existingOffer.get();
            updatedOffer.setCandidateName(offer.getCandidateName());
            updatedOffer.setEmail(offer.getEmail());
            updatedOffer.setApprover(offer.getApprover());
            updatedOffer.setDepartment(offer.getDepartment());
            updatedOffer.setNotes(offer.getNotes());
            updatedOffer.setStatus(offer.getStatus());
            return offerRepository.save(updatedOffer);
        }
        return null;
    }

    @Override
    public void deleteOffer(Long id) {
        offerRepository.deleteById(id);
    }
}
