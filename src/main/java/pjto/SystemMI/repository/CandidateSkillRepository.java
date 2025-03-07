package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import pjto.SystemMI.model.CandidateSkill;
import pjto.SystemMI.model.Skill;

import java.util.List;

public interface CandidateSkillRepository extends JpaRepository<CandidateSkill, Long> {
    @Query("SELECT cs.skill FROM CandidateSkill cs WHERE cs.candidate.candidatesID = :candidateId")
    List<Skill> findSkillsByCandidateId(@Param("candidateId") Long candidateId);
    @Modifying
    @Transactional
    @Query("DELETE FROM CandidateSkill cs WHERE cs.candidate.candidatesID = :candidateId")
    void deleteByCandidateId(@Param("candidateId") Long candidateId);
}
