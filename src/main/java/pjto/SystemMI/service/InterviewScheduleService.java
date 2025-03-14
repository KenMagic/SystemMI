package pjto.SystemMI.service;

import org.springframework.stereotype.Service;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.repository.InterviewScheduleRepository;

import java.util.List;
import java.util.Optional;

@Service
public class InterviewScheduleService {
    private final InterviewScheduleRepository repository;

    public InterviewScheduleService(InterviewScheduleRepository repository) {
        this.repository = repository;
    }

    public List<InterviewSchedule> searchSchedules(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return repository.findAll();
        }
        return repository.findByKeyword(keyword);
    }


    public InterviewSchedule getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Lịch phỏng vấn không tồn tại"));
    }

    public void save(InterviewSchedule schedule) {
        if (schedule.getStatus() == null || schedule.getStatus().isEmpty()) {
            schedule.setStatus("Open");
        }
        repository.save(schedule);
    }
        // Cập nhật lịch trình
        public InterviewSchedule updateSchedule(Long id, InterviewSchedule updatedSchedule) {
            Optional<InterviewSchedule> existingScheduleOpt = repository.findById(id);

            if (existingScheduleOpt.isPresent()) {
                InterviewSchedule existingSchedule = existingScheduleOpt.get();

                // Cập nhật thông tin lịch trình
                existingSchedule.setTitle(updatedSchedule.getTitle());
                existingSchedule.setCandidateName(updatedSchedule.getCandidateName());
                existingSchedule.setScheduleDate(updatedSchedule.getScheduleDate());
                existingSchedule.setStartTime(updatedSchedule.getStartTime());
                existingSchedule.setEndTime(updatedSchedule.getEndTime());
                existingSchedule.setJob(updatedSchedule.getJob());
                existingSchedule.setInterviewer(updatedSchedule.getInterviewer());
                existingSchedule.setLocation(updatedSchedule.getLocation());
                existingSchedule.setRecruiterOwner(updatedSchedule.getRecruiterOwner());
                existingSchedule.setMeetingID(updatedSchedule.getMeetingID());
                existingSchedule.setResult(updatedSchedule.getResult());

                // Lưu lại lịch trình đã cập nhật
                return repository.save(existingSchedule);
            } else {
                throw new RuntimeException("Schedule not found with ID: " + id);
            }
        }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public void submitResult(Long id, String note, String result) {
        Optional<InterviewSchedule> existingScheduleOpt = repository.findById(id);

        if (existingScheduleOpt.isPresent()) {
            InterviewSchedule schedule = existingScheduleOpt.get();
            schedule.setNote(note);
            schedule.setResult(result);

            // ✅ Nếu có result, đổi trạng thái thành "Interviewed"
            if (result != null && !result.isEmpty()) {
                schedule.setStatus("Interviewed");
            }

            repository.save(schedule);
        } else {
            throw new RuntimeException("Schedule not found with ID: " + id);
        }
    }
}
