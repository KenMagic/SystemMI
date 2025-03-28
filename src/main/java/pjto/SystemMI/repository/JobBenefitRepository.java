package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pjto.SystemMI.model.JobBenefit;
import pjto.SystemMI.model.JobSkill;

import java.util.List;
@Repository
public interface JobBenefitRepository extends JpaRepository<JobBenefit, Long> {

    @Query("SELECT jb FROM JobBenefit jb WHERE jb.job.id = :jobId")
    List<JobBenefit> findByJobId(@Param("jobId") Long jobId);

    @Modifying
    @Transactional
    @Query("delete FROM JobBenefit jb WHERE jb.job.id = :jobId")
    void deleteByJobId(@Param("jobId") Long jobId);
}
