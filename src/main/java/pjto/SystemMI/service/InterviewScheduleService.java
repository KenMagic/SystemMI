package pjto.SystemMI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.repository.InterviewScheduleRepository;

import java.util.List;
import java.util.Optional;

@Service
public class InterviewScheduleService {
    @Autowired
    private InterviewScheduleRepository repository;

    public List<InterviewSchedule> getAllSchedules() {
        return repository.findAll();
    }

    public InterviewSchedule getScheduleById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    public void saveSchedule(InterviewSchedule schedule) {
        repository.save(schedule);
    }

    public void updateSchedule(Long id, InterviewSchedule updatedSchedule) {
        InterviewSchedule existingSchedule = getScheduleById(id);
        existingSchedule.setTitle(updatedSchedule.getTitle());
        existingSchedule.setCandidateName(updatedSchedule.getCandidateName());
        existingSchedule.setInterviewer(updatedSchedule.getInterviewer());
        existingSchedule.setSchedule(updatedSchedule.getSchedule());
        existingSchedule.setResult(updatedSchedule.getResult());
        existingSchedule.setStatus(updatedSchedule.getStatus());
        existingSchedule.setJob(updatedSchedule.getJob());
        repository.save(existingSchedule);
    }

    public void deleteSchedule(Long id) {
        repository.deleteById(id);
    }
    public List<InterviewSchedule> searchSchedules(String keyword) {
        return repository.findByTitleContainingIgnoreCaseOrCandidateNameContainingIgnoreCaseOrInterviewerContainingIgnoreCaseOrJobContainingIgnoreCase(
                keyword, keyword, keyword, keyword);
    }

}