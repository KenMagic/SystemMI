package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.JobSkillRepository;
import pjto.SystemMI.repository.OfferRepository;
import pjto.SystemMI.service.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarOutputStream;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final JobSkillRepository jobSkillRepository;
    private final JobSkillService jobSkillService;
    private final ChartDescriptionService chartDescriptionService;
    private final InterviewScheduleService interviewScheduleService;
    private final ChartComparisonService chartComparisonService;
    private final ChartSingleService chartSingleService;
private   OfferRepository offerRepository;
    @Autowired
    public ApiController(JobSkillRepository jobSkillRepository,
                         JobSkillService jobSkillService,
                         ChartDescriptionService chartDescriptionService, InterviewScheduleService interviewScheduleService) {
        this.jobSkillRepository = jobSkillRepository;
        this.jobSkillService = jobSkillService;
        this.chartDescriptionService = chartDescriptionService;
        this.interviewScheduleService = interviewScheduleService;
        this.chartComparisonService = new ChartComparisonService();
        this.chartSingleService = new ChartSingleService();
    }

    @PostMapping("/describe")
    public ResponseEntity<String> getChartDescription(@RequestBody Map<String, Object> requestData) {
        System.out.println("📥 Request Data: " + requestData);

        String description = chartDescriptionService.getChartDescription(requestData);

        return ResponseEntity.ok(description);
    }


    // Tạo endpoint REST API chung
    @GetMapping("/get/filter/from-to/circle")
    public Map<String, Integer> getNumberof(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {

        System.out.println( startDate + " " + endDate);
        System.out.println("đang vào api controller");

        Map<String, Integer> a = interviewScheduleService.filterGetResult(startDate, endDate);
        System.out.println("đây là ");
        System.out.println(a);

        return a;

    }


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

    @GetMapping("/chart-data-offer")
    public Map<String, Integer> getChartDataOffer() {
        return Map.of(
                "Accepted", 25,
                "Rejected", 14

        );
    }
    @PostMapping("/compare")
    public ResponseEntity<String> getChartComparison(@RequestBody Map<String, Object> requestData) {
        System.out.println("📥 Request Data: " + requestData);

        Map<String, Object> requestData1 = (Map<String, Object>) requestData.get("chartData1");
        Map<String, Object> requestData2 = (Map<String, Object>) requestData.get("chartData2");

        String description = chartComparisonService.compareCharts(requestData1, requestData2);

        return ResponseEntity.ok(description);
    }
    @PostMapping("/single")
    public ResponseEntity<String> getChartSingle(@RequestBody Map<String, Object> requestData) {
        System.out.println("📥 Request Data: " + requestData);

        Map<String, Object> requestData1 = (Map<String, Object>) requestData.get("chartData");

        String description = chartSingleService.describeChart(requestData1);

        return ResponseEntity.ok(description);
    }
}