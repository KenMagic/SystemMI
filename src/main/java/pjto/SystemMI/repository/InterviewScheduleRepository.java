package pjto.SystemMI.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.InterviewSchedule;

import java.awt.image.ImageProducer;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    @Query("SELECT is FROM InterviewSchedule is LEFT JOIN is.candidate c WHERE is.title LIKE %:title% OR c.fullName LIKE %:candidateName%")
    Page<InterviewSchedule> searchSchedules(String title, String candidateName, Pageable pageable);

    @Query("select i from InterviewSchedule i left join fetch i.candidate c where i.scheduleDate = ?1 and i.status = ?2 ")
    List<InterviewSchedule> findByScheduleDateAndStatus(LocalDate scheduleDate, String status);

    @Query("SELECT is.result, COUNT(is) " +
            "FROM InterviewSchedule is " +
            "WHERE is.scheduleDate BETWEEN :startDate AND :endDate " +
            "AND is.status <> 'Cancelled' " +
            "GROUP BY is.result")
    List<Object[]> filterGetResultRepository(@Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);


    boolean existsById(Long id);
    List<InterviewSchedule> findByResult(String result);

    Optional<InterviewSchedule> findByInterviewerEmailAndResult(String email, String result);
}
