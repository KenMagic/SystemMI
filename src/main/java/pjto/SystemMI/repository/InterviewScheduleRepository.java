package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pjto.SystemMI.model.InterviewSchedule;

import java.util.List;

@Repository
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    List<InterviewSchedule> findByTitleContainingIgnoreCaseOrCandidateNameContainingIgnoreCaseOrInterviewerContainingIgnoreCaseOrJobContainingIgnoreCase(
            String title, String candidateName, String interviewer, String job);
}