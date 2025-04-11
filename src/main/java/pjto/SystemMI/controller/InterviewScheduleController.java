package pjto.SystemMI.controller;

import jakarta.mail.MessagingException;
import jakarta.mail.UIDFolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;
import pjto.SystemMI.service.CandidateService;
import pjto.SystemMI.service.EmailService;
import pjto.SystemMI.service.InterviewScheduleService;
import pjto.SystemMI.service.UserService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/interviews")
public class InterviewScheduleController {
    @Autowired
    private InterviewScheduleService service;
    @Autowired
    private CandidateService candidateService;
    @Autowired
    private EmailService emailService;
@Autowired
    private UserService userService;
    public InterviewScheduleController(InterviewScheduleService service) {
        this.service = service;
    }

    @GetMapping
    public String getAllSchedules(@RequestParam(value = "keyword", required = false) String keyword,
                                  @RequestParam(value = "page", defaultValue = "0") int page,
                                  @RequestParam(value = "size", defaultValue = "10") int size,
                                  Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InterviewSchedule> schedules = service.searchSchedules(keyword, pageable);

        model.addAttribute("schedules", schedules);
        model.addAttribute("keyword", keyword);
        model.addAttribute("content", "interview_list");
        model.addAttribute("tittle", "Interview Schedule");
        return "home-layout";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        InterviewSchedule schedule = new InterviewSchedule();

        // Lấy danh sách ứng viên và truyền vào model
        List<User> interviews = userService.findAllByRole(Role.INTERVIEWER);
        List<Candidate> candidates = candidateService.getCandidates();
        model.addAttribute("interviews", interviews);

        model.addAttribute("schedule", schedule);
        model.addAttribute("candidates", candidates);  // Thêm danh sách ứng viên vào model
        model.addAttribute("content", "interview_form");
        return "home-layout";
    }

    @PostMapping("/save")
    public String saveInterviewSchedule(@ModelAttribute @Valid InterviewSchedule schedule,
                                        BindingResult result,
                                        @RequestParam("candidateEmail") String candidateEmail,
                                        Model model) {
        if (schedule.getStartTime().isAfter(schedule.getEndTime())) {
            result.rejectValue("endTime", "error.endTime", "End time must be after start time.");
        }

        // Kiểm tra nếu ngày phỏng vấn là quá khứ
        if (schedule.getScheduleDate().isBefore(LocalDate.now())) {
            result.rejectValue("scheduleDate", "error.scheduleDate", "Schedule date cannot be in the past.");
        }
        if (result.hasErrors()) {
            // Nếu có lỗi validate, quay lại trang add new và hiển thị thông báo lỗi
            model.addAttribute("errorMessage", "Please enter valid day and time!");

            // Lấy danh sách ứng viên để hiển thị lại trong form
            List<Candidate> candidates = candidateService.getCandidates();
            model.addAttribute("candidates", candidates);
            model.addAttribute("schedule", schedule);
            model.addAttribute("content", "interview_form"); // Trả lại trang thêm lịch phỏng vấn
            return "home-layout";
        }
        // Tìm Candidate theo email
        Candidate candidate = candidateService.findByEmail(candidateEmail);
        if (candidate != null) {
            schedule.setCandidate(candidate);
        } else {
            // Email không tồn tại → có thể xử lý lỗi hoặc redirect
            return "redirect:/interviews?error=invalid_candidate";
        }

        schedule.setStatus("New");
        service.save(schedule);
        return "redirect:/interviews";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        InterviewSchedule schedule = service.getById(id);
        if (schedule == null) {
            return "redirect:/interviews"; // Nếu không tìm thấy, quay lại danh sách
        }

        List<User> interviews = userService.findAllByRole(Role.INTERVIEWER);

        // Lấy danh sách ứng viên và truyền vào model
        List<Candidate> candidates = candidateService.getCandidates();
        model.addAttribute("schedule", schedule);
        model.addAttribute("interviews", interviews);
        model.addAttribute("candidates", candidates);  // Thêm danh sách ứng viên vào model
        model.addAttribute("content", "interview_form");
        return "home-layout";
    }


    @GetMapping("/view/{id}")
    public String viewSchedule(@PathVariable Long id, Model model) {
        model.addAttribute("schedule", service.getById(id));
        model.addAttribute("content", "interview_view");
        model.addAttribute("tittle", "Interview Schedule View");
        return "home-layout";
    }

    @GetMapping("/delete/{id}")
    public String deleteSchedule(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/interviews";
    }

    @GetMapping("/search")
    public String searchSchedules(@RequestParam("keyword") String keyword,
                                  @RequestParam(value = "page", defaultValue = "0") int page,
                                  @RequestParam(value = "size", defaultValue = "10") int size,
                                  Model model) {
        Pageable pageable = PageRequest.of(page, size); // Tạo Pageable với số trang và kích thước trang
        Page<InterviewSchedule> schedules = service.searchSchedules(keyword, pageable); // Tìm kiếm phân trang

        model.addAttribute("schedules", schedules); // Truyền đối tượng Page vào model
        model.addAttribute("keyword", keyword); // Truyền từ khóa tìm kiếm vào model
        model.addAttribute("content", "interview_list");
        model.addAttribute("tittle", "Interview Schedule");
        return "home-layout";
    }

    @PostMapping("/add")
    public String addInterviewSchedule(@ModelAttribute InterviewSchedule schedule) {
        schedule.setStatus("New"); // Đặt mặc định là "New"
        service.save(schedule);
        return "redirect:/interviews";
    }

    @PostMapping("/update")
    public String updateSchedule(@ModelAttribute @Valid InterviewSchedule schedule,
                                 BindingResult result,
                                 @RequestParam("candidateEmail") String candidateEmail,
                                 Model model) {

        // Kiểm tra xem start time có trước end time hay không
        if (schedule.getStartTime().isAfter(schedule.getEndTime())) {
            result.rejectValue("endTime", "error.endTime", "End time must be after start time.");
        }

        // Kiểm tra nếu ngày phỏng vấn là quá khứ
        if (schedule.getScheduleDate().isBefore(LocalDate.now())) {
            result.rejectValue("scheduleDate", "error.scheduleDate", "Schedule date cannot be in the past.");
        }

        if (result.hasErrors()) {
            // Nếu có lỗi, quay lại trang add new và hiển thị thông báo lỗi
            model.addAttribute("errorMessage", "Please enter valid day and time!");

            // Lấy danh sách ứng viên để hiển thị lại trong form
            List<Candidate> candidates = candidateService.getCandidates();
            model.addAttribute("candidates", candidates);

            model.addAttribute("schedule", schedule);
            model.addAttribute("content", "interview_form"); // Trả lại trang thêm lịch phỏng vấn
            return "home-layout";
        }

        // Tìm Candidate theo email
        Candidate candidate = candidateService.findByEmail(candidateEmail);
        if (candidate != null) {
            schedule.setCandidate(candidate);
        } else {
            // Nếu không tìm thấy ứng viên
            model.addAttribute("errorMessage", "Ứng viên không tồn tại.");
            return "home-layout"; // Quay lại trang add new với thông báo lỗi
        }

        schedule.setStatus("Updated");
        service.updateSchedule(schedule.getId(), schedule); // Cập nhật lịch phỏng vấn
        return "redirect:/interviews"; // Thành công, chuyển đến danh sách phỏng vấn
    }


    @GetMapping("/submit/{id}")
    public String showSubmitForm(@PathVariable("id") Long id, Model model) {
        InterviewSchedule schedule = service.getById(id);
        if (schedule == null) {
            return "redirect:/interviews"; // Nếu không tìm thấy, quay lại danh sách
        }
        model.addAttribute("schedule", schedule); // Đảm bảo schedule được truyền vào view
        model.addAttribute("content", "interview_submit");
        model.addAttribute("tittle", "Submit Schedule");
        return "home-layout";
    }

    @PostMapping("/submit")
    public String submitInterviewResult(@RequestParam Long id,
                                        @RequestParam String note,
                                        @RequestParam String result) {
        InterviewSchedule existingSchedule = service.getById(id);
        if (existingSchedule != null) {
            existingSchedule.setNote(note);
            existingSchedule.setResult(result);

            // ✅ Nếu có result, đổi trạng thái thành "Interviewed"
            if (result != null && !result.isEmpty()) {
                existingSchedule.setStatus("Interviewed");

                // Cập nhật trạng thái của Candidate liên quan
                Candidate candidate = existingSchedule.getCandidate(); // Giả sử mỗi InterviewSchedule liên kết với một Candidate
                if (candidate != null) {
                    candidate.setStatus("Interviewed");
                    candidateService.saveCandidate(candidate); // Lưu lại Candidate sau khi cập nhật trạng thái
                }
            }

            service.save(existingSchedule); // Lưu lại InterviewSchedule
        }
        return "redirect:/interviews";
    }


    @PostMapping("/cancel")
    public String cancelInterview(@RequestParam Long id) {
        InterviewSchedule existingSchedule = service.getById(id);
        if (existingSchedule != null) {
            existingSchedule.setStatus("Cancelled"); // ✅ Đổi trạng thái thành "Cancelled"
            service.save(existingSchedule);
        }
        return "redirect:/interviews";
    }

    @PostMapping("/send-reminder/{id}")
    public ResponseEntity<String> sendReminder(@PathVariable Long id, Model model) {
        //Check if interview exists
        if (service.existsById(id)) {
            //Get the interview by id
            InterviewSchedule is = service.getById(id);

            //Send email
            try {
                emailService.sendInterviewScheduleReminderEmail(is);
            } catch (MessagingException e) {
                e.printStackTrace();
                return ResponseEntity.status(500).body("System has failed to send email, please try again later. If this problem persists, please contact the administrator.");
            }
        } else {
            return ResponseEntity.status(404).body("Interview schedule with id not found.");
        }

        return ResponseEntity.ok("Reminder email sent successfully.");
    }

    @GetMapping("/add")
    public String addInterview(@RequestParam("candidateId") Long candidateId, Model model) {
        InterviewSchedule schedule = new InterviewSchedule();

        // Gán Candidate
        Candidate candidate = candidateService.getCandidate(candidateId);
        schedule.setCandidate(candidate);

        // Gán thêm email vào model
        model.addAttribute("candidateEmail", candidate.getEmail());

        model.addAttribute("schedule", schedule);
        model.addAttribute("candidates", candidateService.getCandidates());
        model.addAttribute("content", "interview_form");
        return "home-layout";
    }
}
