package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.service.CandidateService;
import pjto.SystemMI.service.InterviewScheduleService;
import java.util.List;

@Controller
@RequestMapping("/interviews")
public class InterviewScheduleController {

    @Autowired
    private InterviewScheduleService service;
    @Autowired
    private CandidateService candidateService;
    @GetMapping
    public String getAllSchedules(@RequestParam(value = "keyword", required = false) String keyword,
                                  @RequestParam(value = "page", defaultValue = "0") int page,
                                  @RequestParam(value = "size", defaultValue = "10") int size,
                                  Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InterviewSchedule> schedules = service.searchSchedules(keyword, pageable);

        model.addAttribute("schedules", schedules);
        model.addAttribute("keyword", keyword);
        return "interview_list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        InterviewSchedule schedule = new InterviewSchedule();
        // Get candidate list
        List<Candidate> candidates = candidateService.getCandidates();
        model.addAttribute("schedule", schedule);
        model.addAttribute("candidates", candidates);  // Add candidate list into model
        return "interview_form";
    }
    @PostMapping("/save")
    public String saveInterviewSchedule(@ModelAttribute InterviewSchedule schedule) {
        schedule.setStatus("New");
        service.save(schedule);
        return "redirect:/interviews";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        InterviewSchedule schedule = service.getById(id);
        if (schedule == null) {
            return "redirect:/interviews"; // return to list if not found
        }
        model.addAttribute("schedule", schedule);
        return "interview_form";
    }

    @GetMapping("/view/{id}")
    public String viewSchedule(@PathVariable Long id, Model model) {
        model.addAttribute("schedule", service.getById(id));
        return "interview_view";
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
        Pageable pageable = PageRequest.of(page, size);
        Page<InterviewSchedule> schedules = service.searchSchedules(keyword, pageable);

        model.addAttribute("schedules", schedules);
        model.addAttribute("keyword", keyword);
        return "interview_list";
    }

    @PostMapping("/update")
    public String updateSchedule(@ModelAttribute("schedule") InterviewSchedule schedule) {
        service.updateSchedule(schedule.getId(), schedule);
        return "redirect:/interviews";
    }

    @GetMapping("/submit/{id}")
    public String showSubmitForm(@PathVariable("id") Long id, Model model) {
        InterviewSchedule schedule = service.getById(id);
        if (schedule == null) {
            return "redirect:/interviews"; // return to list if not found
        }
        model.addAttribute("schedule", schedule);
        return "interview_submit"; // change note and result only
    }

    @PostMapping("/submit")
    public String submitInterviewResult(@RequestParam Long id,
                                        @RequestParam String note,
                                        @RequestParam String result) {
        InterviewSchedule existingSchedule = service.getById(id);
        if (existingSchedule != null) {
            existingSchedule.setNote(note);
            existingSchedule.setResult(result);

            // If result is not null, status change into "Interviewed"
            if (result != null && !result.isEmpty()) {
                existingSchedule.setStatus("Interviewed");
            }

            service.save(existingSchedule);
        }
        return "redirect:/interviews";
    }

    @PostMapping("/cancel")
    public String cancelInterview(@RequestParam Long id) {
        InterviewSchedule existingSchedule = service.getById(id);
        if (existingSchedule != null) {
            existingSchedule.setStatus("Cancelled"); // status change into "Cancelled"
            service.save(existingSchedule); // save new status
        }
        return "redirect:/interviews"; // return to list
    }
}
