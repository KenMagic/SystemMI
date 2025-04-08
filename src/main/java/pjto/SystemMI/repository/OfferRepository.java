package pjto.SystemMI.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.Offer;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    List<Offer> findByCandidateNameContainingIgnoreCase(String candidateName);
    List<Offer> findByStatus(String status);
    List<Offer> findByCandidateNameContainingIgnoreCaseAndStatus(String candidateName, String status);

    @Query("SELECT DISTINCT o.status FROM Offer o")
    List<String> findDistinctStatuses();

    @Query("SELECT o FROM Offer o WHERE o.contractStart >= :startDate AND o.contractEnd <= :endDate")
    List<Offer> findOffersBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("select o from Offer o where o.dueDate = ?1")
    List<Offer> findOffersByDueDate(LocalDate dueDate);
    Page<Offer> findByCandidateNameContainingIgnoreCase(String candidateName, Pageable pageable);
    Page<Offer> findByStatus(String status, Pageable pageable);
    Page<Offer> findByCandidateNameContainingIgnoreCaseAndStatus(String candidateName, String status, Pageable pageable);
    Page<Offer> findAll(Pageable pageable);
}
