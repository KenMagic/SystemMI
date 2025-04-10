package pjto.SystemMI.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.repository.InterviewScheduleRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

@Service
public class InterviewScheduleService {
    private final   InterviewScheduleRepository repository;

    public InterviewScheduleService(InterviewScheduleRepository repository) {
        this.repository = repository;
    }



    // Find schedule
    public Page<InterviewSchedule> searchSchedules(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isEmpty()) {
            return repository.searchSchedules(keyword, keyword, pageable);
        }
        return repository.findAll(pageable);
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

    public InterviewSchedule updateSchedule(Long id, InterviewSchedule updatedSchedule) {
        Optional<InterviewSchedule> existingScheduleOpt = repository.findById(id);

        if (existingScheduleOpt.isPresent()) {
            InterviewSchedule existingSchedule = existingScheduleOpt.get();

            // Cập nhật thông tin lịch trình, không còn sử dụng candidateName nữa
            existingSchedule.setTitle(updatedSchedule.getTitle());
            existingSchedule.setCandidate(updatedSchedule.getCandidate()); // Liên kết với ứng viên
            existingSchedule.setScheduleDate(updatedSchedule.getScheduleDate());
            existingSchedule.setStartTime(updatedSchedule.getStartTime());
            existingSchedule.setEndTime(updatedSchedule.getEndTime());
            existingSchedule.setJob(updatedSchedule.getJob());
            existingSchedule.setInterviewer(updatedSchedule.getInterviewer());
            existingSchedule.setLocation(updatedSchedule.getLocation());
            existingSchedule.setRecruiterOwner(updatedSchedule.getRecruiterOwner());
            existingSchedule.setMeetingID(updatedSchedule.getMeetingID());
            existingSchedule.setResult(updatedSchedule.getResult());

            return repository.save(existingSchedule);
        } else {
            throw new RuntimeException("Lịch phỏng vấn không tồn tại với ID: " + id);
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

            // Nếu có result, đổi trạng thái thành "Interviewed"
            if (result != null && !result.isEmpty()) {
                schedule.setStatus("Interviewed");
            }

            repository.save(schedule);
        } else {
            throw new RuntimeException("Lịch phỏng vấn không tồn tại với ID: " + id);
        }
    }

    public List<InterviewSchedule> findByScheduleDateAndStatus(LocalDate scheduleDate, String status) {
        return repository.findByScheduleDateAndStatus(scheduleDate, status);
    }

    public List<InterviewSchedule> findTodayOpenInterviewSchedules() {
        //TODO: Confirm if status is "open" or "new"
        return repository.findByScheduleDateAndStatus(LocalDate.now(), "New");
    }

    public Map<String, Integer> getInterviewResultsForChart() {
        List<InterviewSchedule> schedules = repository.findAll();  // Lấy tất cả lịch phỏng vấn
        Map<String, Integer> resultMap = new HashMap<>();

        // Duyệt qua danh sách lịch phỏng vấn để tính số lượng theo từng kết quả
        for (InterviewSchedule schedule : schedules) {
            String result = schedule.getResult();
            String status = schedule.getStatus();

            // Nếu chưa có kết quả, kiểm tra trạng thái
            if (result == null || result.isEmpty()) {
                if ("Cancelled".equals(status)) {
                    result = "Cancelled";  // Nếu trạng thái là "Cancelled", hiển thị "Cancelled"
                } else {
                    result = "Waiting";  // Nếu chưa có kết quả và không bị hủy, hiển thị "Waiting"
                }
            }

            resultMap.put(result, resultMap.getOrDefault(result, 0) + 1);
        }

        return resultMap;  // Trả về kết quả cho biểu đồ
    }



    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    public Map<String, Integer> filterGetResult(LocalDate startDate, LocalDate endDate) {
        return repository.filterGetResultRepository(startDate, endDate)
                .stream()
                .collect(Collectors.toMap(
                        row -> row[0] == null ? "waiting" : (String) row[0],
                        row -> ((Long) row[1]).intValue(),
                        Integer::sum
                ));
    }


    public List<InterviewSchedule> getPassedSchedules() {
        return repository.findByResult("Passed");
    }

    public Optional<InterviewSchedule> findByEmailAndResult(String email, String result) {
        return repository.findByInterviewerEmailAndResult(email, result);
    }
}
