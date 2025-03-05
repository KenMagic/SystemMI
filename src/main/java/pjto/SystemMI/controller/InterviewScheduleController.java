package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.service.InterviewScheduleService;
import java.util.List;


@Controller
@RequestMapping("/interviews")
public class InterviewScheduleController {
    @Autowired
    private InterviewScheduleService service;

    @GetMapping
    public String getAllSchedules(@RequestParam(required = false) String keyword, Model model) {
        List<InterviewSchedule> schedules;
        if (keyword != null && !keyword.isEmpty()) {
            schedules = service.searchSchedules(keyword);
        } else {
            schedules = service.getAllSchedules();
        }
        model.addAttribute("schedules", schedules);
        model.addAttribute("keyword", keyword); // Để giữ từ khóa trên UI
        return "interview_list";
    }


    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("schedule", new InterviewSchedule());
        return "interview_form"; // Trả về trang form thêm mới
    }

    // Xử lý dữ liệu form gửi lên
    @PostMapping("/add")
    public String saveSchedule(@ModelAttribute InterviewSchedule schedule) {
        service.saveSchedule(schedule);
        return "redirect:/interviews"; // Chuyển hướng về danh sách sau khi thêm
    }

    @GetMapping("/delete/{id}")
    public String deleteSchedule(@PathVariable Long id) {
        service.deleteSchedule(id);
        return "redirect:/interviews"; // Quay lại danh sách sau khi xóa
    }

    @GetMapping("/update/{id}")
    public String showUpdateForm(@PathVariable Long id, Model model) {
        InterviewSchedule schedule = service.getScheduleById(id);
        model.addAttribute("schedule", schedule);
        return "interview_form"; // Dùng lại form thêm nhưng có dữ liệu cũ
    }

    @PostMapping("/update/{id}")
    public String updateSchedule(@PathVariable Long id, @ModelAttribute InterviewSchedule updatedSchedule) {
        service.updateSchedule(id, updatedSchedule);
        return "redirect:/interviews"; // Quay lại danh sách sau khi cập nhật
    }

    @GetMapping("/view/{id}")
    public String viewSchedule(@PathVariable Long id, Model model) {
        InterviewSchedule schedule = service.getScheduleById(id);
        model.addAttribute("schedule", schedule);
        return "interview_view"; // Trả về trang xem chi tiết
    }
}
