package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pjto.SystemMI.model.Candidate;

public interface CandidateDetailRepository extends JpaRepository<Candidate, Long> {}
