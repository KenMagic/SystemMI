package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pjto.SystemMI.model.JobSkill;
import java.util.List;
@Repository
public interface JobSkillRepository extends JpaRepository<JobSkill, Long> {

    @Query("SELECT js FROM JobSkill js WHERE js.job.id = :jobId")
    List<JobSkill> findByJobId(@Param("jobId") Long jobId);

    @Modifying
    @Transactional
    @Query("delete FROM JobSkill js WHERE js.job.id = :jobId")
    void deleteByJobId(@Param("jobId") Long jobId);
}
