package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pjto.SystemMI.model.JobSkill;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public interface JobSkillRepository extends JpaRepository<JobSkill, Long> {

    @Query("SELECT js FROM JobSkill js WHERE js.job.id = :jobId")
    List<JobSkill> findByJobId(@Param("jobId") Long jobId);

    @Modifying
    @Transactional
    @Query("delete FROM JobSkill js WHERE js.job.id = :jobId")
    void deleteByJobId(@Param("jobId") Long jobId);

    @Query("SELECT js.skill.name, COUNT(js) FROM JobSkill js GROUP BY js.skill.name")
    List<Object[]> countJobsPerSkill();


    @Query("SELECT js.skill.name, COUNT(js) " +
            "FROM JobSkill js " +
            "WHERE js.job.endDate BETWEEN :startDate AND :endDate " +
            "GROUP BY js.skill.name")
    List<Object[]> countJobsPerSkillInAPeriodOfTime(@Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);

    @Query(value = "SELECT COUNT(*) \n" +
            "FROM ( \n" +
            "    SELECT js.job_id \n" +
            "    FROM job_skill js \n" +
            "    WHERE js.skill_id IN :skillIds \n" +
            "    GROUP BY js.job_id \n" +
            "    HAVING COUNT(DISTINCT js.skill_id) = :skillCount \n" +
            ") AS subquery",
            nativeQuery = true)
    Long countJobsBySkillSet(@Param("skillIds") List<Long> skillIds,
                             @Param("skillCount") long skillCount);


}
