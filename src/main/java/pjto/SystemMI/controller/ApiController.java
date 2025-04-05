package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.JobSkillRepository;
import pjto.SystemMI.service.ChartDescriptionService;
import pjto.SystemMI.service.InterviewScheduleService;
import pjto.SystemMI.service.JobSkillService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final JobSkillRepository jobSkillRepository;
    private final JobSkillService jobSkillService;
    private final ChartDescriptionService chartDescriptionService;


    @Autowired
    public ApiController(JobSkillRepository jobSkillRepository,
                         JobSkillService jobSkillService,
                         ChartDescriptionService chartDescriptionService) {
        this.jobSkillRepository = jobSkillRepository;
        this.jobSkillService = jobSkillService;
        this.chartDescriptionService = chartDescriptionService;
    }

    @PostMapping("/describe")
    public ResponseEntity<String> getChartDescription(@RequestBody Map<String, Object> requestData) {
        System.out.println("📥 Request Data: " + requestData);

        String description = chartDescriptionService.getChartDescription(requestData);

        return ResponseEntity.ok(description);
    }


    private final JobSkillRepository jobSkillRepository;
    private final JobSkillService jobSkillService;
    private final ChartDescriptionService chartDescriptionService;
    private final InterviewScheduleService interviewScheduleService;


    @Autowired
    public ApiController(JobSkillRepository jobSkillRepository,
                         JobSkillService jobSkillService,
                         ChartDescriptionService chartDescriptionService, InterviewScheduleService interviewScheduleService) {
        this.jobSkillRepository = jobSkillRepository;
        this.jobSkillService = jobSkillService;
        this.chartDescriptionService = chartDescriptionService;
        this.interviewScheduleService = interviewScheduleService;
    }

    @PostMapping("/describe")
    public ResponseEntity<String> getChartDescription(@RequestBody Map<String, Object> requestData) {
        System.out.println("📥 Request Data: " + requestData);

        String description = chartDescriptionService.getChartDescription(requestData);

        return ResponseEntity.ok(description);
    }


    // Tạo endpoint REST API chung

    @GetMapping("/chart-data")
    public Map<String, Integer> getChartData() {
        return interviewScheduleService.getInterviewResultsForChart();
    }

    @GetMapping("/number-of-jobs-of-skills")
    public Map<String, Integer> getNumberofJobsOfSkills() {
        return jobSkillService.countJobsPerSkill();
    }

    //Truyen vao LocalDate startdate va enddate vi Job khong dung LocalDateTime, chi dung LocalDate
    @GetMapping("/get/list-job/from-to")
    public Map<String, Integer> getNumberofJobsOfSkillsInPeriodOfTime(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return jobSkillService.countJobsPerSkillInAPeriodOfTime(startDate, endDate);
    }

    //Truyen vao List<long> skillId
    @GetMapping("/count-jobs-matching-skills")
    public Long getCountOfJobsMatchingSkills(@RequestParam List<Long> skillIds) {
        return jobSkillService.countJobsBySkillSet(skillIds,skillIds.size());
    }

    @GetMapping("/number-of-jobs-of-skills")
    public Map<String, Integer> getNumberofJobsOfSkills() {
        return jobSkillService.countJobsPerSkill();
    }

    //Truyen vao LocalDate startdate va enddate vi Job khong dung LocalDateTime, chi dung LocalDate
    @GetMapping("/get/list-job/from-to")
    public Map<String, Integer> getNumberofJobsOfSkillsInPeriodOfTime(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return jobSkillService.countJobsPerSkillInAPeriodOfTime(startDate, endDate);
    }

    //Truyen vao List<long> skillId
    @GetMapping("/count-jobs-matching-skills")
    public Long getCountOfJobsMatchingSkills(@RequestParam List<Long> skillIds) {
        return jobSkillService.countJobsBySkillSet(skillIds,skillIds.size());
    }

    @GetMapping("/chart-data-offer")
    public Map<String, Integer> getChartDataOffer() {
        return Map.of(
                "Accepted", 25,
                "Rejected", 14

        );
    }

}