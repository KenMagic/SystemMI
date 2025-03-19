package pjto.SystemMI.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.InterviewSchedule;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    @Query("SELECT is FROM InterviewSchedule is LEFT JOIN is.candidate c WHERE is.title LIKE %:title% OR c.fullName LIKE %:candidateName%")
    Page<InterviewSchedule> searchSchedules(String title, String candidateName, Pageable pageable);

    List<InterviewSchedule> findByScheduleDateAndStatus(LocalDate scheduleDate, String status);

}
