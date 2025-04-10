package pjto.SystemMI.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pjto.SystemMI.model.Offer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OfferService {
    List<Offer> getAllOffers();
    Offer createOffer(Offer offer);
    Offer updateOffer(Long id, Offer offer);
    void deleteOffer(Long id);
    Optional<Offer> viewOffer(Long id);
    List<Offer> getPendingOffers();

    List<String> getApprovers();
    List<String> getContractTypes();
    List<String> getRecruiters();

    List<Offer> searchOffers(String search, String status);
    List<String> getAllStatuses();
    List<Offer> findOffersByDueDateAndStatus(LocalDate dueDate, String status);
    List<Offer> findOffersByDueDateBetween(LocalDate startDate, LocalDate endDate);
    Page<Offer> searchOffers(String search, String status, Pageable pageable);

    boolean isEmailEligibleForNewOffer(String email);

    void updateStatus(Long id, String status);
}