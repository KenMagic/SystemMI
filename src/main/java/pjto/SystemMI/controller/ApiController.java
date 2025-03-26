package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.JobSkillRepository;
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

    @Autowired
    public ApiController(JobSkillRepository jobSkillRepository, JobSkillService jobSkillService) {
        this.jobSkillRepository = jobSkillRepository;
        this.jobSkillService = jobSkillService;
    }

    // Tạo endpoint REST API chung

    @GetMapping("/chart-data")
    public Map<String, Integer> getChartData() {
        return Map.of(
                "Pass", 39,
                "Fail", 22,
                "Waiting", 17

        );
    }

    @GetMapping("/number-of-jobs-of-skills")
    public Map<String, Integer> getNumberofJobsOfSkills() {
        return jobSkillService.countJobsPerSkill();
    }

    //Truyen vao LocalDate startdate va enddate vi Job khong dung LocalDateTime, chi dung LocalDate
    @GetMapping("/number-of-jobs-of-skills-in-a-period-of-time")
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
                "Acceptable", 25,
                "Unacceptable", 14

        );
    }

}