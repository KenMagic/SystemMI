package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.Offer;

import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    List<Offer> findByCandidateNameContainingIgnoreCase(String candidateName);
    List<Offer> findByStatus(String status);
    List<Offer> findByCandidateNameContainingIgnoreCaseAndStatus(String candidateName, String status);

    @Query("SELECT DISTINCT o.status FROM Offer o")
    List<String> findDistinctStatuses();
}
