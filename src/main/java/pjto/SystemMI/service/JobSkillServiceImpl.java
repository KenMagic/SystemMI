package pjto.SystemMI.service;

import org.springframework.stereotype.Service;
import pjto.SystemMI.repository.JobSkillRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class JobSkillServiceImpl implements JobSkillService {
    private final JobSkillRepository jobSkillRepository;

    // Constructor injection (recommended)
    public JobSkillServiceImpl(JobSkillRepository jobSkillRepository) {
        this.jobSkillRepository = jobSkillRepository;
    }

    @Override
    public Map<String, Integer> countJobsPerSkill() {
        return jobSkillRepository.countJobsPerSkill().stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Long) row[1]).intValue()
                ));
    }

    @Override
    public Map<String, Integer> countJobsPerSkillInAPeriodOfTime(LocalDate startDate, LocalDate endDate) {
        return jobSkillRepository.countJobsPerSkillInAPeriodOfTime(startDate, endDate)
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Long) row[1]).intValue()
                ));
    }


    @Override
    public Long countJobsBySkillSet(List<Long> skillIds, long skillCount) {
        return jobSkillRepository.countJobsBySkillSet(skillIds, skillCount);
    }
}
