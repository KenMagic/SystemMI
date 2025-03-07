package pjto.SystemMI.service;


import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.Skill;

import java.util.List;

public interface CandidateSkillService {
    List<Skill> findSkillsByCandidateId(Long candidateId);
    public void updateSkill(Candidate candidate, List<Integer> skill);
}
