package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pjto.SystemMI.model.Benefit;
import pjto.SystemMI.model.JobBenefit;

import java.util.List;

public interface BenefitRepository extends JpaRepository<Benefit, Long> {
    @Query("SELECT b FROM Benefit b WHERE b.name = :name")
    Benefit findByName(@Param("name") String name);
}
