package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pjto.SystemMI.model.Benefit;
import pjto.SystemMI.model.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    @Query("SELECT s FROM Skill s WHERE s.name = :name")
    Skill findByName(@Param("name") String name);
}
