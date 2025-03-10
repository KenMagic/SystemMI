package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.InterviewSchedule;

import java.util.List;

@Repository
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    @Query("SELECT s FROM InterviewSchedule s WHERE " +
            "LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(s.candidateName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(s.interviewer) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<InterviewSchedule> findByKeyword(@Param("keyword") String keyword);

}
