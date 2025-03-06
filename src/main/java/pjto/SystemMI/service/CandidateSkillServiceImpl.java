package pjto.SystemMI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Candidate;
import pjto.SystemMI.model.CandidateSkill;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.CandidateRepository;
import pjto.SystemMI.repository.CandidateSkillRepository;
import pjto.SystemMI.repository.SkillRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CandidateSkillServiceImpl implements CandidateSkillService {
    CandidateSkillRepository candidateSkillRepository;

    CandidateRepository candidateRepository;

    SkillRepository skillRepository;

    @Autowired
    public CandidateSkillServiceImpl(CandidateSkillRepository candidateSkillRepository,
                                     CandidateRepository candidateRepository, SkillRepository skillRepository) {
        this.candidateSkillRepository = candidateSkillRepository;
        this.candidateRepository = candidateRepository;
        this.skillRepository = skillRepository;
    }
    @Override
    public List<Skill> findSkillsByCandidateId(Long candidateId) {
        return candidateSkillRepository.findSkillsByCandidateId(candidateId);
    }

    @Override
    public void updateSkill(Candidate candidate, List<Integer> skill) {
        long candidateId = candidate.getCandidatesID();
        // Step 1: Delete old skills
        if(!candidateSkillRepository.findSkillsByCandidateId(candidateId).isEmpty()) {
            candidateSkillRepository.deleteByCandidateId(candidateId);
            // Check if deletion was successful
            if (candidateSkillRepository.findSkillsByCandidateId(candidateId).isEmpty()) {
                System.out.println("Deletion successful.");
            } else {
                System.out.println("Deletion failed.");
            }
        }

        // Step 2: Insert new skills
        for (int skillId : skill) {
            CandidateSkill newSkill = new CandidateSkill();
            newSkill.setCandidate(candidateRepository.getCandidate(candidateId)); // Set candidate
            Optional<Skill> skillOpt = skillRepository.findById(Long.valueOf(skillId));
            skillOpt.ifPresent(newSkill::setSkill);
            // Set skill
            candidateSkillRepository.save(newSkill); // Save new relation
        }
    }
}
