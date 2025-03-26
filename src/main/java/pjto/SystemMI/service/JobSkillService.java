package pjto.SystemMI.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
public interface JobSkillService {
    Map<String, Integer> countJobsPerSkill();

    Map<String, Integer> countJobsPerSkillInAPeriodOfTime(LocalDate startDate, LocalDate endDate);

    Long countJobsBySkillSet (List<Long> skillIds,long skillCount);
}
