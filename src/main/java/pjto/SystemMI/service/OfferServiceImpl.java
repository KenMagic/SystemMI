package pjto.SystemMI.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.Offer;
import pjto.SystemMI.repository.CandidateRepository;
import pjto.SystemMI.repository.OfferRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class OfferServiceImpl implements OfferService {

    private final OfferRepository offerRepository;
    private final CandidateRepository candidateRepository;

    public OfferServiceImpl(OfferRepository offerRepository, CandidateRepository candidateRepository) {
        this.offerRepository = offerRepository;
        this.candidateRepository = candidateRepository;
    }

    @Override
    public List<Offer> getAllOffers() {
        return offerRepository.findAll();
    }

    @Override
    @Transactional
    public Offer createOffer(Offer offer) {
        offer.setStatus("Waiting for approval");
        Candidate candidate = offer.getCandidate();
        candidateRepository.updateCandidate(candidate);
        return offerRepository.save(offer);
    }

    @Override
    public Offer updateOffer(Long id, Offer offer) {
        return offerRepository.findById(id).map(existingOffer -> {
            existingOffer.setCandidateName(offer.getCandidateName());
            existingOffer.setEmail(offer.getEmail());
            existingOffer.setApprover(offer.getApprover());
            existingOffer.setDepartment(offer.getDepartment());
            existingOffer.setNotes(offer.getNotes());
            existingOffer.setStatus(offer.getStatus());
            existingOffer.setPosition(offer.getPosition());
            existingOffer.setContractType(offer.getContractType());
            existingOffer.setBasicSalary(offer.getBasicSalary());
            existingOffer.setLevel(offer.getLevel());
            existingOffer.setRecruiterOwner(offer.getRecruiterOwner());
            existingOffer.setInterviewInfo(offer.getInterviewInfo());
            existingOffer.setContractStart(offer.getContractStart());
            existingOffer.setContractEnd(offer.getContractEnd());
            existingOffer.setDueDate(offer.getDueDate());

            return offerRepository.save(existingOffer);
        }).orElse(null);
    }


    @Override
    public List<String> getApprovers() {
        return List.of("Manager", "Director", "HR Head");
    }

    @Override
    public List<String> getContractTypes() {
        return List.of("Permanent", "Contract", "Internship");
    }

    @Override
    public List<String> getRecruiters() {
        return List.of("John Doe", "Jane Smith", "Emily Johnson");
    }

    @Override
    public void deleteOffer(Long id) {
        offerRepository.deleteById(id);
    }

    @Override
    public Optional<Offer> viewOffer(Long id) {
        return offerRepository.findById(id);
    }

    @Override
    public List<Offer> getPendingOffers() {
        return offerRepository.findByStatus("Waiting for approval");
    }

    public List<Offer> searchOffers(String search, String status) {
        if ((search == null || search.isBlank()) && (status == null || status.isBlank())) {
            return offerRepository.findAll();
        } else if (search == null || search.isBlank()) {
            return offerRepository.findByStatus(status);
        } else if (status == null || status.isBlank()) {
            return offerRepository.findByCandidateNameContainingIgnoreCase(search);
        }
        return offerRepository.findByCandidateNameContainingIgnoreCaseAndStatus(search, status);
    }

    public List<String> getAllStatuses() {
        return offerRepository.findDistinctStatuses();
    }

    @Override
    public List<Offer> findOffersByDueDateAndStatus(LocalDate dueDate, String status) {
        return offerRepository.findOffersByDueDateAndStatus(dueDate, status);
    }

    @Override
    public List<Offer> findOffersByDueDateBetween(LocalDate startDate, LocalDate endDate) {
        return offerRepository.findOffersByDueDateBetween(startDate, endDate);
    }

    @Override
    public Page<Offer> searchOffers(String search, String status, Pageable pageable) {
        if ((search == null || search.isBlank()) && (status == null || status.isBlank())) {
            return offerRepository.findAll(pageable);
        } else if (search == null || search.isBlank()) {
            return offerRepository.findByStatus(status, pageable);
        } else if (status == null || status.isBlank()) {
            return offerRepository.findByCandidateNameContainingIgnoreCase(search, pageable);
        }
        return offerRepository.findByCandidateNameContainingIgnoreCaseAndStatus(search, status, pageable);
    }

    public boolean isEmailEligibleForNewOffer(String email) {
        List<String> allowedStatuses = List.of("Rejected", "Declined Offer", "Cancelled");
        return offerRepository.existsByEmailAndStatusIn(email, allowedStatuses);
    }

    @Override
    public void updateStatus(Long id, String status) {
        Optional<Offer> optionalOffer = offerRepository.findById(id);
        if (optionalOffer.isPresent()) {
            Offer offer = optionalOffer.get();
            offer.setStatus(status);

            // Cập nhật status cho Candidate (nếu có)
            Candidate candidate = offer.getCandidate();
            if (candidate != null) {
                switch (status) {
                    case "Approved":
                        candidate.setStatus("Approved Offer");
                        break;
                    case "Rejected":
                        candidate.setStatus("Rejected Offer");
                        break;
                    case "Cancelled":
                        candidate.setStatus("Cancelled Offer");
                        break;
                    case "Waiting for Response":
                        candidate.setStatus("Waiting for Response");
                        break;
                    case "Accepted Offer":
                        candidate.setStatus("Accepted Offer");
                        break;
                    case "Declined Offer":
                        candidate.setStatus("Declined Offer");
                        break;
                    default:
                        candidate.setStatus("Updated");
                        break;
                }
                candidateRepository.updateCandidate(candidate);
            }

            offerRepository.save(offer);
        } else {
            throw new RuntimeException("Offer not found with id: " + id);
        }
    }

}
